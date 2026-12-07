import { Directive, ElementRef, forwardRef, inject, input } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { TipoMascara, formatar, limpar } from '../utils/mascara';

@Directive({
  selector: 'input[appMascara]',
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => MascaraDirective), multi: true }],
  host: {
    '(input)': 'digitar()',
    '(blur)': 'aoTocar()',
  },
})
export class MascaraDirective implements ControlValueAccessor {
  readonly appMascara = input.required<TipoMascara>();

  private readonly campo = inject<ElementRef<HTMLInputElement>>(ElementRef).nativeElement;
  private aoMudar: (valor: string) => void = () => {};
  protected aoTocar: () => void = () => {};

  writeValue(valor: string | null): void {
    this.campo.value = formatar(valor, this.appMascara());
  }

  registerOnChange(funcao: (valor: string) => void): void {
    this.aoMudar = funcao;
  }

  registerOnTouched(funcao: () => void): void {
    this.aoTocar = funcao;
  }

  setDisabledState(desabilitado: boolean): void {
    this.campo.disabled = desabilitado;
  }

  protected digitar(): void {
    const tipo = this.appMascara();
    this.campo.value = formatar(this.campo.value, tipo);
    this.aoMudar(limpar(this.campo.value, tipo));
  }
}
