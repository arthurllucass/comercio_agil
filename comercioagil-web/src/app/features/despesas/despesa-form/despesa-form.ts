import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Categoria } from '../../../core/models/categoria.model';
import { Despesa } from '../../../core/models/despesa.model';
import { PaymentStatus } from '../../../core/models/venda.model';
import { AuthService } from '../../../core/services/auth.service';
import { DespesaService } from '../../../core/services/despesa.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { CampoMoeda } from '../../../shared/components/campo-moeda/campo-moeda';
import { Modal } from '../../../shared/components/modal/modal';

type CampoDespesa =
  'descricao' | 'categoriaId' | 'valor' | 'dataDespesa' | 'statusPagamento' | 'dataPagamento';

function hoje(): string {
  const agora = new Date();
  const mes = String(agora.getMonth() + 1).padStart(2, '0');
  const dia = String(agora.getDate()).padStart(2, '0');
  return `${agora.getFullYear()}-${mes}-${dia}`;
}

@Component({
  imports: [Botao, Campo, CampoMoeda, DatePipe, Modal, ReactiveFormsModule],
  selector: 'app-despesa-form',
  styleUrl: './despesa-form.scss',
  templateUrl: './despesa-form.html',
})
export class DespesaForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly despesaService = inject(DespesaService);
  private readonly authService = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly despesa = input<Despesa | null>(null);
  readonly categorias = input.required<Categoria[]>();
  readonly salvo = output<Despesa>();
  readonly fechar = output<void>();

  protected readonly dataHoje = hoje();
  protected readonly edicao = computed(() => this.despesa() !== null);
  protected readonly responsavel = computed(
    () =>
      this.despesa()?.usuarioNome ??
      this.authService.perfil()?.nome ??
      this.authService.usuario()?.sub ??
      '',
  );

  protected readonly opcoesCategoria = computed(() => {
    const ativas = this.categorias()
      .filter((categoria) => categoria.status === 'ATIVO')
      .map((categoria) => ({ id: categoria.id, rotulo: categoria.nome }));
    const atual = this.despesa();
    if (atual && !ativas.some((opcao) => opcao.id === atual.categoriaId)) {
      return [{ id: atual.categoriaId, rotulo: `${atual.categoriaNome} (inativa)` }, ...ativas];
    }
    return ativas;
  });

  protected readonly form = this.fb.group({
    descricao: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(1000)]),
    categoriaId: this.fb.control<number | null>(null, Validators.required),
    valor: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.01)]),
    dataDespesa: this.fb.nonNullable.control(hoje(), Validators.required),
    statusPagamento: this.fb.nonNullable.control<PaymentStatus>('PENDENTE', Validators.required),
    dataPagamento: this.fb.nonNullable.control({ value: '', disabled: true }, Validators.required),
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    const despesa = this.despesa();
    if (despesa) {
      this.form.setValue({
        descricao: despesa.descricao,
        categoriaId: despesa.categoriaId,
        valor: despesa.valor,
        dataDespesa: despesa.dataDespesa,
        statusPagamento: despesa.statusPagamento,
        dataPagamento: despesa.dataPagamento ?? '',
      });
    }
    this.ajustarDataPagamento(this.form.controls.statusPagamento.value);
    this.form.controls.statusPagamento.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((status) => this.ajustarDataPagamento(status));
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: CampoDespesa): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado() && controle.hasError('required')) {
      return campo === 'dataPagamento'
        ? 'Informe a data de pagamento da despesa paga.'
        : 'Campo obrigatório.';
    }
    if (this.enviado() && campo === 'dataPagamento' && this.erroDataPagamento()) {
      return this.erroDataPagamento();
    }
    if (this.enviado() && controle.hasError('min')) {
      return 'O valor deve ser maior que zero.';
    }
    if (this.enviado() && controle.hasError('maxlength')) {
      return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected salvar(): void {
    this.enviado.set(true);
    if (this.form.invalid || this.erroDataPagamento() || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const pago = valores.statusPagamento === 'PAGO';
    const dados = {
      descricao: valores.descricao.trim(),
      valor: valores.valor as number,
      dataDespesa: valores.dataDespesa,
      dataPagamento: pago ? valores.dataPagamento : null,
      statusPagamento: valores.statusPagamento,
      categoriaId: valores.categoriaId as number,
    };
    const despesa = this.despesa();
    const requisicao = despesa
      ? this.despesaService.atualizar(despesa.id, dados)
      : this.despesaService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salva) => {
        this.toast.mostrar(
          despesa ? 'Despesa atualizada com sucesso.' : 'Despesa registrada com sucesso.',
        );
        this.salvo.emit(salva);
      },
      error: (erro: HttpErrorResponse) => {
        const campos = errosDeCampo(erro);
        this.errosServidor.set(campos);
        this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
      },
    });
  }

  private erroDataPagamento(): string | null {
    const controle = this.form.controls.dataPagamento;
    const dataDespesa = this.form.controls.dataDespesa.value;
    if (controle.disabled || !controle.value) {
      return null;
    }
    if (dataDespesa && controle.value < dataDespesa) {
      return 'A data de pagamento não pode ser anterior à data da despesa.';
    }
    if (controle.value > hoje()) {
      return 'A data de pagamento não pode ser posterior à data de hoje.';
    }
    return null;
  }

  private ajustarDataPagamento(status: PaymentStatus): void {
    const controle = this.form.controls.dataPagamento;
    if (status === 'PAGO') {
      controle.enable({ emitEvent: false });
      if (!controle.value) {
        controle.setValue(hoje(), { emitEvent: false });
      }
    } else {
      controle.setValue('', { emitEvent: false });
      controle.disable({ emitEvent: false });
    }
  }
}
