export type Status = 'ATIVO' | 'INATIVO';

export interface Pagina<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

export interface ErroApi {
  status: number;
  error: string;
  message: string;
  path: string;
  errors?: { field: string; message: string }[];
}
