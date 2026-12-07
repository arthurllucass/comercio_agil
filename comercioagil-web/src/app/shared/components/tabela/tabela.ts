import { NgTemplateOutlet } from '@angular/common';
import { Component, ResourceRef, TemplateRef, computed, contentChild, input, output } from '@angular/core';
import { Pagina } from '../../../core/models/api.model';
import { Paginacao } from '../paginacao/paginacao';
import { LinhaTabela } from './linha-tabela';

export interface ColunaTabela {
  rotulo: string;
  largura?: string;
  centralizada?: boolean;
  direita?: boolean;
}

@Component({
  imports: [NgTemplateOutlet, Paginacao],
  selector: 'app-tabela',
  styleUrl: './tabela.scss',
  templateUrl: './tabela.html',
})
export class Tabela<T> {
  readonly colunas = input.required<ColunaTabela[]>();
  readonly recurso = input.required<ResourceRef<Pagina<T> | undefined>>();
  readonly larguraMinima = input(820);
  readonly comAcoes = input(false);
  readonly carregando = input(false);
  readonly mensagemErro = input('Não foi possível carregar os registros. Tente novamente em instantes.');
  readonly mudarPagina = output<number>();
  readonly mudarTamanho = output<number>();

  protected readonly linha = contentChild.required<LinhaTabela<T>, TemplateRef<{ $implicit: T }>>(LinhaTabela, {
    read: TemplateRef,
  });
  protected readonly itens = computed(() => this.recurso().value()?.content ?? []);
  protected readonly totalColunas = computed(() => this.colunas().length + (this.comAcoes() ? 1 : 0));
}
