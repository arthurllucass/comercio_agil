export interface TipoAlerta {
  rotulo: string;
  descricao: string;
  icone: string;
}

export const TIPOS_ALERTA: Record<string, TipoAlerta> = {
  REPOSICAO: {
    rotulo: 'Reposição',
    descricao: 'Estoque no mínimo ou abaixo',
    icone: 'bi-box-arrow-in-down',
  },
};

export function tipoDoAlerta(tipo: string): TipoAlerta {
  return TIPOS_ALERTA[tipo] ?? { rotulo: tipo, descricao: '', icone: 'bi-stars' };
}
