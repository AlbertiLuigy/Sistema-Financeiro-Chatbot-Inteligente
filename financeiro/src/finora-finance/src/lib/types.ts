export type PersonType = 'PF' | 'PJ';
export type EntryType = 'RECEITA' | 'DESPESA';
export type EntryStatus = 'PENDENTE' | 'PAGO' | 'CANCELADO';
export type ChatOrigin = 'MANUAL' | 'DADOS' | 'REGRA' | 'MISTO' | 'NENHUMA';

export interface FinanceUser {
  id: number;
  nome: string;
  tipo: PersonType;
  documento: string;
  email: string;
  rendaMensal: number;
  cep: string;
  ativo: boolean;
  dataNascimento?: string;
}

export interface Category {
  id: number;
  nome: string;
  tipo: EntryType;
}

export interface Transaction {
  id: number;
  descricao: string;
  valor: number;
  tipo: EntryType;
  status: EntryStatus;
  categoriaId: number;
  dataVencimento: string;
  dataPagamento?: string | null;
  recorrente: boolean;
}

export interface ChatMessage {
  id: string | number;
  papel: 'USUARIO' | 'BOT';
  conteudo: string;
  origem?: ChatOrigin;
  criadoEm?: string;
}

export interface CashflowDay {
  data: string;
  entradas: number;
  saidas: number;
  saldoLiquido: number;
  saldoAcumulado: number;
}

export interface MonthlyStat {
  mes: string;
  receitas: number;
  despesas: number;
  saldo?: number;
}

export interface YearlyStat {
  ano: number;
  receitas: number;
  despesas: number;
}

export interface Notificacao {
  id: number;
  descricao: string;
  categoriaNome: string;
  tipo: EntryType;
  valor: number;
  dataVencimento: string;
  diasRestantes: number;
  atrasado: boolean;
}

export interface CategoriaTotal {
  categoriaId: number;
  nome: string;
  tipo: EntryType;
  total: number;
}

export interface MonthSummary {
  ano: number;
  mes: number;
  receitas: number;
  despesas: number;
  saldo: number;
  receitasRealizadas: number;
  despesasRealizadas: number;
  receitasPendentes: number;
  despesasPendentes: number;
  saldoPrevisto: number;
  categorias: CategoriaTotal[];
}
