import { Component, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

export interface OpcaoSegmentado<T> {
  rotulo: string;
  valor: T;
  icone?: string;
}

@Component({
  imports: [],
  selector: 'app-segmentado',
  styleUrl: './segmentado.scss',
  templateUrl: './segmentado.html',
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => Segmentado), multi: true }],
})
export class Segmentado<T> implements ControlValueAccessor {
  readonly opcoes = input.required<OpcaoSegmentado<T>[]>();
  readonly rotulo = input.required<string>();
  readonly tema = input<'claro' | 'escuro'>('claro');

  protected readonly valor = signal<T | null>(null);
  protected readonly desabilitado = signal(false);

  private aoMudar: (valor: T) => void = () => {};
  protected aoTocar: () => void = () => {};

  writeValue(valor: T | null): void {
    this.valor.set(valor);
  }

  registerOnChange(funcao: (valor: T) => void): void {
    this.aoMudar = funcao;
  }

  registerOnTouched(funcao: () => void): void {
    this.aoTocar = funcao;
  }

  setDisabledState(desabilitado: boolean): void {
    this.desabilitado.set(desabilitado);
  }

  protected escolher(valor: T): void {
    if (valor === this.valor()) {
      return;
    }
    this.valor.set(valor);
    this.aoMudar(valor);
    this.aoTocar();
  }
}