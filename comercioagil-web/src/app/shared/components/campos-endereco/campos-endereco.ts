import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { EMPTY, catchError, distinctUntilChanged, filter, finalize, switchMap, tap } from 'rxjs';
import { Endereco } from '../../../core/models/endereco.model';
import { EnderecoService } from '../../../core/services/endereco.service';
import { MascaraDirective } from '../../directives/mascara.directive';
import { UFS } from '../../utils/uf';
import { validadorObrigatorio } from '../../validators/obrigatorio.validator';
import { Campo } from '../campo/campo';

export type CampoEndereco = 'cep' | 'logradouro' | 'numero' | 'complemento' | 'bairro' | 'cidade' | 'uf';

export function grupoEndereco(fb: FormBuilder) {
  return fb.nonNullable.group({
    cep: ['', [Validators.required, Validators.minLength(8)]],
    logradouro: ['', [validadorObrigatorio, Validators.maxLength(150)]],
    numero: ['', [validadorObrigatorio, Validators.maxLength(20)]],
    complemento: ['', Validators.maxLength(100)],
    bairro: ['', [validadorObrigatorio, Validators.maxLength(100)]],
    cidade: ['', [validadorObrigatorio, Validators.maxLength(100)]],
    uf: ['', Validators.required],
  });
}

export type GrupoEndereco = ReturnType<typeof grupoEndereco>;

export function dadosEndereco(grupo: GrupoEndereco) {
  const valores = grupo.getRawValue();
  return {
    cep: valores.cep,
    logradouro: valores.logradouro.trim(),
    numero: valores.numero.trim(),
    complemento: valores.complemento.trim() || null,
    bairro: valores.bairro.trim(),
    cidade: valores.cidade.trim(),
    uf: valores.uf,
  };
}

const DICA_CEP = 'O endereço é preenchido automaticamente pelo CEP.';

@Component({
  imports: [Campo, MascaraDirective, ReactiveFormsModule],
  selector: 'app-campos-endereco',
  styleUrl: './campos-endereco.scss',
  templateUrl: './campos-endereco.html',
})
export class CamposEndereco implements OnInit {
  private readonly enderecoService = inject(EnderecoService);
  private readonly destroyRef = inject(DestroyRef);

  readonly grupo = input.required<GrupoEndereco>();
  readonly enviado = input(false);
  readonly errosServidor = input<Record<string, string>>({});

  protected readonly ufs = UFS;
  protected readonly consultando = signal(false);
  protected readonly dica = signal(DICA_CEP);

  ngOnInit(): void {
    this.grupo()
      .controls.cep.valueChanges.pipe(
        distinctUntilChanged(),
        tap(() => this.dica.set(DICA_CEP)),
        filter((cep) => cep.length === 8),
        tap(() => this.consultando.set(true)),
        switchMap((cep) =>
          this.enderecoService.buscarPorCep(cep).pipe(
            catchError((erro: HttpErrorResponse) => {
              this.dica.set(
                erro.status === 404
                  ? 'CEP não encontrado na consulta. Preencha o endereço manualmente.'
                  : 'Não foi possível consultar o CEP agora. Preencha o endereço manualmente.',
              );
              return EMPTY;
            }),
            finalize(() => this.consultando.set(false)),
          ),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((endereco) => this.preencher(endereco));
  }

  protected erro(campo: CampoEndereco): string | null {
    const controle = this.grupo().controls[campo];
    if (this.enviado()) {
      if (controle.hasError('required')) {
        return 'Campo obrigatório.';
      }
      if (controle.hasError('minlength')) {
        return 'Informe os 8 dígitos do CEP.';
      }
      if (controle.hasError('maxlength')) {
        return `Use no máximo ${controle.getError('maxlength').requiredLength} caracteres.`;
      }
    }
    return this.errosServidor()[campo] ?? null;
  }

  private preencher(endereco: Endereco): void {
    const atual = this.grupo().getRawValue();
    this.grupo().patchValue({
      logradouro: endereco.logradouro ?? atual.logradouro,
      bairro: endereco.bairro ?? atual.bairro,
      cidade: endereco.cidade ?? atual.cidade,
      uf: endereco.uf ?? atual.uf,
    });
    this.dica.set('Endereço preenchido pelo CEP. Confira e informe o número.');
  }
}
