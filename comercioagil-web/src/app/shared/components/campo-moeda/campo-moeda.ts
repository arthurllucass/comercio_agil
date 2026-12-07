import { Component, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

const FORMATO = new Intl.NumberFormat('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const MAXIMO_DE_DIGITOS = 12;

@Component({
  imports: [],
  selector: 'app-campo-moeda',
  styleUrl: './campo-moeda.scss',
  templateUrl: './campo-moeda.html',
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => CampoMoeda), multi: true }],
})
export class CampoMoeda implements ControlValueAccessor {
  readonly placeholder = input('0,00');

  protected readonly texto = signal('');
  protected readonly desabilitado = signal(false);

  private aoMudar: (valor: number | null) => void = () => {};
  protected aoTocar: () => void = () => {};

  writeValue(valor: number | null): void {
    this.texto.set(valor === null || valor === undefined ? '' : FORMATO.format(valor));
  }

  registerOnChange(funcao: (valor: number | null) => void): void {
    this.aoMudar = funcao;
  }

  registerOnTouched(funcao: () => void): void {
    this.aoTocar = funcao;
  }

  setDisabledState(desabilitado: boolean): void {
    this.desabilitado.set(desabilitado);
  }

  protected digitar(campo: HTMLInputElement): void {
    const digitos = campo.value.replace(/\D/g, '').replace(/^0+/, '').slice(0, MAXIMO_DE_DIGITOS);
    const valor = digitos === '' ? null : Number(digitos) / 100;
    const texto = valor === null ? '' : FORMATO.format(valor);
    this.texto.set(texto);
    campo.value = texto;
    this.aoMudar(valor);
  }
}
