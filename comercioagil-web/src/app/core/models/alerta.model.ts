import { Status } from './api.model';

export interface Alerta {
  id: number;
  tipo: string;
  titulo: string;
  descricao: string;
  dataGeracao: string;
  visualizado: boolean;
  status: Status;
  produtoId: number | null;
  produtoNome: string | null;
  produtoQuantidadeEstoque: number | null;
  produtoEstoqueMinimo: number | null;
}

export interface AlertaFiltro {
  status?: Status;
  visualizado?: boolean;
}
