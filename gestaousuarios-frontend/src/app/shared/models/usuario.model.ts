
export type PerfilUsuario = 'ADMIN' | 'USER';

export interface UsuarioRequest {
  nome: string;
  email: string;
  senha: string;
}

export interface UsuarioAtualizacao {
  nome: string;
  email: string;
  senha?: string | null;
  perfil?: PerfilUsuario;
}

export interface MeuPerfilAtualizacao {
  nome: string;
  email: string;
  senha?: string | null;
}

export interface UsuarioResponse {
  id: string;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
  dataCriacao: string;
}

export interface PaginaResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
