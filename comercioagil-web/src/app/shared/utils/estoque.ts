import { TomBadge } from '../components/badge/badge';

export interface SituacaoEstoque {
  rotulo: string;
  tom: TomBadge;
}

export function situacaoEstoque(quantidade: number, minimo: number): SituacaoEstoque {
  if (quantidade === 0) {
    return { rotulo: 'Sem estoque', tom: 'danger' };
  }
  if (quantidade <= minimo) {
    return { rotulo: 'Estoque baixo', tom: 'warning' };
  }
  return { rotulo: 'Normal', tom: 'success' };
}

export function identificadorCurto(uuid: string): string {
  return uuid.slice(0, 8).toUpperCase();
}
