import { Status } from './api.model';
import { UserRole } from './auth.model';

export interface Usuario {
  id: number;
  nome: string;
  cpf: string;
  email: string;
  role: UserRole;
  status: Status;
  dataCriacao: string;
}

export interface CreateUsuario {
  nome: string;
  cpf: string;
  email: string;
  senha: string;
  role: UserRole;
}

export interface UpdateUsuario {
  nome: string;
  cpf: string;
  email: string;
  role: UserRole;
  status: Status;
}

export interface UsuarioFiltro {
  busca?: string;
  role?: UserRole;
  status?: Status;
}
