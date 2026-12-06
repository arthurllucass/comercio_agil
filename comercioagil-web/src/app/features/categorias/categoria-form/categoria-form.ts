import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Status } from '../../../core/models/api.model';
import { Categoria, CategoryType, TIPOS_CATEGORIA } from '../../../core/models/categoria.model';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ToastService } from '../../../core/services/toast.service';
import { errosDeCampo, mensagemDeErro } from '../../../core/utils/erro-api';
import { Botao } from '../../../shared/components/botao/botao';
import { Campo } from '../../../shared/components/campo/campo';
import { Modal } from '../../../shared/components/modal/modal';

type CampoCategoria = 'nome' | 'tipo' | 'descricao';

@Component({
  imports: [Botao, Campo, Modal, ReactiveFormsModule],
  selector: 'app-categoria-form',
  styleUrl: './categoria-form.scss',
  templateUrl: './categoria-form.html',
})
export class CategoriaForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoriaService = inject(CategoriaService);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly categoria = input<Categoria | null>(null);
  readonly salvo = output<Categoria>();
  readonly fechar = output<void>();

  protected readonly tipos = Object.entries(TIPOS_CATEGORIA) as [CategoryType, string][];
  protected readonly edicao = computed(() => this.categoria() !== null);

  protected readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(100)]],
    tipo: this.fb.control<CategoryType | null>(null, Validators.required),
    status: this.fb.nonNullable.control<Status>('ATIVO'),
    descricao: ['', Validators.maxLength(255)],
  });

  protected readonly enviado = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroGeral = signal<string | null>(null);
  private readonly errosServidor = signal<Record<string, string>>({});

  ngOnInit(): void {
    const categoria = this.categoria();
    if (categoria) {
      this.form.setValue({
        nome: categoria.nome,
        tipo: categoria.tipo,
        status: categoria.status,
        descricao: categoria.descricao ?? '',
      });
    }
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.errosServidor.set({});
      this.erroGeral.set(null);
    });
  }

  protected erro(campo: CampoCategoria): string | null {
    const controle = this.form.controls[campo];
    if (this.enviado() && controle.hasError('required')) {
      return 'Campo obrigatório.';
    }
    if (this.enviado() && controle.hasError('maxlength')) {
      return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
    }
    return this.errosServidor()[campo] ?? null;
  }

  protected salvar(): void {
    this.enviado.set(true);
    if (this.form.invalid || this.salvando()) {
      return;
    }

    const valores = this.form.getRawValue();
    const dados = {
      nome: valores.nome.trim(),
      descricao: valores.descricao.trim() || null,
      tipo: valores.tipo as CategoryType,
    };
    const categoria = this.categoria();
    const requisicao = categoria
      ? this.categoriaService.atualizar(categoria.id, { ...dados, status: valores.status })
      : this.categoriaService.criar(dados);

    this.salvando.set(true);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (salva) => {
        this.toast.mostrar(categoria ? 'Categoria atualizada com sucesso.' : 'Categoria cadastrada com sucesso.');
        this.salvo.emit(salva);
      },
      error: (erro: HttpErrorResponse) => {
        const campos = errosDeCampo(erro);
        this.errosServidor.set(campos);
        this.erroGeral.set(Object.keys(campos).length > 0 ? null : mensagemDeErro(erro));
      },
    });
  }
}
