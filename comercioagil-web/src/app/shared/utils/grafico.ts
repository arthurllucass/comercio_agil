import { ChartConfiguration } from 'chart.js';

const MOEDA = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const MOEDA_COMPACTA = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
  notation: 'compact',
  maximumFractionDigits: 1,
});

export interface TemaGrafico {
  fonte: string;
  texto: string;
  grade: string;
  fundoDica: string;
}

export function corDoTema(variavel: string): string {
  return getComputedStyle(document.documentElement).getPropertyValue(variavel).trim();
}

export function formatarMoeda(valor: number): string {
  return MOEDA.format(valor);
}

export function formatarMoedaCompacta(valor: number): string {
  return MOEDA_COMPACTA.format(valor);
}

export function temaGrafico(): TemaGrafico {
  return {
    fonte: corDoTema('--font-sans') || 'system-ui, sans-serif',
    texto: corDoTema('--text-muted'),
    grade: corDoTema('--border-row'),
    fundoDica: corDoTema('--ink-900'),
  };
}

export function eixoCategorias(tema: TemaGrafico) {
  return {
    grid: { display: false },
    border: { display: false },
    ticks: { color: tema.texto, font: { family: tema.fonte, size: 11 } },
  };
}

export function eixoValores(tema: TemaGrafico, formatar: (valor: number) => string) {
  return {
    beginAtZero: true,
    grid: { color: tema.grade },
    border: { display: false },
    ticks: {
      color: tema.texto,
      font: { family: tema.fonte, size: 11 },
      callback: (valor: number | string) => formatar(Number(valor)),
    },
  };
}

export function dicaDoGrafico(tema: TemaGrafico) {
  return {
    backgroundColor: tema.fundoDica,
    padding: 10,
    cornerRadius: 8,
    titleFont: { family: tema.fonte, size: 12, weight: 600 as const },
    bodyFont: { family: tema.fonte, size: 12 },
  };
}

export interface DadosBarras {
  rotulos: string[];
  valores: number[];
  cores: string | string[];
  formatarValor: (valor: number) => string;
  formatarEixo: (valor: number) => string;
  horizontal?: boolean;
}

export function graficoDeBarras(dados: DadosBarras): ChartConfiguration<'bar'> {
  const tema = temaGrafico();
  const eixoDeValor = dados.horizontal ? 'x' : 'y';
  const eixoDeCategoria = dados.horizontal ? 'y' : 'x';
  return {
    type: 'bar',
    data: {
      labels: dados.rotulos,
      datasets: [{ data: dados.valores, backgroundColor: dados.cores, borderRadius: 6, maxBarThickness: 36 }],
    },
    options: {
      indexAxis: dados.horizontal ? 'y' : 'x',
      animation: { duration: 300 },
      plugins: {
        legend: { display: false },
        tooltip: { ...dicaDoGrafico(tema), callbacks: { label: (item) => dados.formatarValor(Number(item.raw)) } },
      },
      scales: {
        [eixoDeCategoria]: eixoCategorias(tema),
        [eixoDeValor]: eixoValores(tema, dados.formatarEixo),
      },
    },
  };
}
