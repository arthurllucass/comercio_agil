import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Alerta, AlertaFiltro } from '../../../core/models/alerta.model';
import { AlertaService } from '../../../core/services/alerta.service';
import { ToastService } from '../../../core/services/toast.service';
import { mensagemDeErro } from '../../../core/utils/erro-api';
import { AlertaCard } from '../../../shared/components/alerta-card/alerta-card';
import { Botao } from '../../../shared/components/botao/botao';
import { Paginacao } from '../../../shared/components/paginacao/paginacao';
import { TIPOS_ALERTA, tipoDoAlerta } from '../alerta-tipos';

interface CategoriaAlerta {
  valor: string | null;
  rotulo: string;
  descricao: string;
  icone: string;
}

@Component({
  imports: [AlertaCard, Botao, Paginacao],
  selector: 'app-alerta-lista',
  styleUrl: './alerta-lista.scss',
  templateUrl: './alerta-lista.html',
})
export class AlertaLista {
  private readonly alertaService = inject(AlertaService);
  private readonly toast = inject(ToastService);

  protected readonly tipoDoAlerta = tipoDoAlerta;

  protected readonly categorias: CategoriaAlerta[] = [
    { valor: null, rotulo: 'Todos', descricao: 'Todos os alertas ativos', icone: 'bi-stars' },
    ...Object.entries(TIPOS_ALERTA).map(([valor, tipo]) => ({ valor, ...tipo })),
  ];

  protected readonly categoria = signal<CategoriaAlerta>(this.categorias[0]);
  protected readonly somenteNaoLidos = signal(false);
  protected readonly tamanho = signal(10);
  protected readonly naoLidos = this.alertaService.naoLidos;

  private readonly filtro = computed<AlertaFiltro>(() => ({
    status: 'ATIVO',
    visualizado: this.somenteNaoLidos() ? false : undefined,
  }));

  protected readonly pagina = linkedSignal({
    source: () => ({ filtro: this.filtro(), tamanho: this.tamanho(), categoria: this.categoria() }),
    computation: () => 0,
  });

  protected readonly alertas = rxResource({
    params: () => ({ filtro: this.filtro(), pagina: this.pagina(), tamanho: this.tamanho() }),
    stream: ({ params }) => this.alertaService.listar(params.filtro, params.pagina, params.tamanho),
  });

  protected readonly totalAtivos = rxResource({
    stream: () => this.alertaService.listar({ status: 'ATIVO' }, 0, 1),
  });

  protected readonly marcandoId = signal<number | null>(null);
  protected readonly marcandoTodos = signal(false);

  protected alternarSomenteNaoLidos(): void {
    this.somenteNaoLidos.update((valor) => !valor);
  }

  protected marcarComoLido(alerta: Alerta): void {
    this.marcandoId.set(alerta.id);
    this.alertaService.marcarComoVisualizado(alerta.id).subscribe({
      next: () => {
        this.marcandoId.set(null);
        this.recarregar();
      },
      error: (erro: HttpErrorResponse) => {
        this.marcandoId.set(null);
        this.toast.mostrar(mensagemDeErro(erro));
        this.recarregar();
      },
    });
  }

  protected marcarTodosComoLidos(): void {
    this.marcandoTodos.set(true);
    this.alertaService.marcarTodosComoVisualizados().subscribe({
      next: () => {
        this.marcandoTodos.set(false);
        this.toast.mostrar('Todos os alertas foram marcados como lidos.');
        this.recarregar();
      },
      error: (erro: HttpErrorResponse) => {
        this.marcandoTodos.set(false);
        this.toast.mostrar(mensagemDeErro(erro));
        this.recarregar();
      },
    });
  }

  private recarregar(): void {
    if (this.pagina() > 0) {
      this.pagina.set(0);
    } else {
      this.alertas.reload();
    }
  }
}
