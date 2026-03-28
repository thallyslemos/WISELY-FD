// Enums
export type UserRole = 'ADMIN' | 'LIBRARIAN' | 'STUDENT';
export type LoanStatus = 'ATIVO' | 'DEVOLVIDO' | 'ATRASADO' | 'RENOVADO';
export type FineStatus = 'PENDENTE' | 'PAGO' | 'PERDOADO';
export type ReservationStatus = 'ATIVA' | 'ATENDIDA' | 'CANCELADA' | 'EXPIRADA';
export type CopyStatus = 'DISPONIVEL' | 'EMPRESTADO' | 'RESERVADO' | 'MANUTENCAO' | 'PERDIDO';
export type StudentStatus = 'ATIVO' | 'INATIVO' | 'SUSPENSO';

// User
export interface User {
  id: string;
  username: string;
  email: string;
  active: boolean;
  emailVerified: boolean;
  lastLogin?: string;
  createdAt: string;
  roles: UserRole[];
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  email: string;
  roles: UserRole[];
}

// Student
export interface Student {
  matricula: string;
  nome: string;
  cpf: string;
  email: string;
  telefone?: string;
  dataNascimento?: string;
  endereco?: string;
  curso?: string;
  status: StudentStatus;
  createdAt: string;
  emprestimosAtivos?: number;
}

// Category
export interface Category {
  id: string;
  nome: string;
  descricao?: string;
  cor: string;
}

// Book
export interface Book {
  isbn: string;
  titulo: string;
  subtitulo?: string;
  autor: string;
  coAutores?: string;
  editora?: string;
  anoPublicacao?: number;
  edicao?: string;
  genero?: string;
  idioma: string;
  totalExemplares: number;
  exemplaresDisponiveis: number;
  sinopse?: string;
  palavrasChave?: string;
  capaUrl?: string;
  localizacao?: string;
  categoria?: Category;
  createdAt: string;
}

// Loan
export interface Loan {
  id: string;
  alunoMatricula: string;
  alunoNome: string;
  livroIsbn: string;
  livroTitulo: string;
  copyId: string;
  codigoBarras: string;
  dataEmprestimo: string;
  dataDevolucaoPrevista: string;
  dataDevolucaoEfetiva?: string;
  status: LoanStatus;
  valorMulta: number;
  statusMulta?: FineStatus;
  renovacoes: number;
  observacoes?: string;
  diasAtraso?: number;
}

// Reservation
export interface Reservation {
  id: string;
  alunoMatricula: string;
  alunoNome: string;
  livroIsbn: string;
  livroTitulo: string;
  posicaoFila: number;
  status: ReservationStatus;
  dataReserva: string;
  dataExpiracao: string;
  notificadoEm?: string;
}

// Activity
export interface Activity {
  id: string;
  tipo: 'EMPRESTIMO' | 'DEVOLUCAO' | 'RESERVA' | 'CADASTRO';
  descricao: string;
  data: string;
}

// Dashboard
export interface DashboardStats {
  totalLivros: number;
  totalAlunos: number;
  emprestimosAtivos: number;
  emprestimosAtrasados: number;
  multasPendentes: number;
  emprestimosAtrasadosLista: Loan[];
  livrosMaisEmprestados: { livro: Book; count: number }[];
  atividadeRecente: Activity[];
}

// Pagination
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
