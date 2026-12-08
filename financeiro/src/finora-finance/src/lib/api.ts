import type { CategoriaTotal, CashflowDay, Category, ChatMessage, EntryType, FinanceUser, MonthSummary, MonthlyStat, Notificacao, Transaction, YearlyStat } from './types';

/** Base da API. Vazio usa o proxy do Vite (/api -> http://localhost:8080). */
export const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

const TOKEN_KEY = 'finora.token';

export class ApiError extends Error {
  status?: number;
  detail?: string;
  constructor(message: string, status?: number, detail?: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.detail = detail;
  }
}

let unauthorizedHandler: (() => void) | null = null;

function authHeaders(): Record<string, string> {
  const token = localStorage.getItem(TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = { ...(init.headers as Record<string, string> | undefined) };
  // FormData define seu próprio Content-Type (multipart com boundary); não sobrescrever.
  if (init.body !== undefined && !(init.body instanceof FormData)) headers['Content-Type'] = 'application/json';
  Object.assign(headers, authHeaders());

  let response: Response;
  try {
    response = await fetch(`${API_BASE}${path}`, { ...init, headers });
  } catch {
    throw new ApiError('Não foi possível conectar ao servidor financeiro.');
  }

  if (response.status === 401) {
    localStorage.removeItem(TOKEN_KEY);
    unauthorizedHandler?.();
    throw new ApiError('Sua sessão expirou. Faça login novamente.', 401);
  }

  if (!response.ok) {
    let payload: Record<string, unknown> = {};
    try { payload = await response.json(); } catch { /* resposta sem corpo JSON */ }
    const message = String(payload.mensagem ?? payload.message ?? payload.error ?? `Não foi possível concluir a solicitação (HTTP ${response.status}).`);
    const detail = payload.detalhe ?? payload.detail;
    throw new ApiError(message, response.status, detail ? String(detail) : undefined);
  }

  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

/* ---------- Mapeadores: formato do backend Spring -> tipos do frontend ---------- */

interface BackendUser {
  id: number;
  tipoPessoa: 'PF' | 'PJ';
  nomeOuRazao: string;
  documento: string;
  dataNascimento?: string | null;
  email: string;
  rendaOuFaturamento?: number | string | null;
  cep?: string | null;
  ativo: boolean;
}

export interface UserPayload {
  tipoPessoa: 'PF' | 'PJ';
  nomeOuRazao: string;
  documento: string;
  email: string;
  senha?: string;
  dataNascimento?: string | null;
  rendaOuFaturamento?: number;
  cep?: string;
  ativo?: boolean;
}

interface BackendResumo {
  totalReceitas: number;
  totalDespesas: number;
  saldo: number;
  receitasRealizadas: number;
  despesasRealizadas: number;
  saldoRealizado: number;
  receitasPendentes: number;
  despesasPendentes: number;
  saldoPrevisto: number;
}

interface BackendCategoriaTotal { categoriaId: number; categoria: string; tipo: EntryType; total: number; }
interface BackendResumoMensal { ano: number; mes: number; resumo: BackendResumo; porCategoria?: BackendCategoriaTotal[]; }
interface BackendResumoAnual { ano: number; total: BackendResumo; meses: BackendResumoMensal[]; }

interface BackendFluxoDia { data: string; entradas: number; saidas: number; saldoDia: number; saldoAcumulado: number; }
interface BackendFluxo {
  inicio: string;
  fim: string;
  saldoInicial: number;
  totalEntradas: number;
  totalSaidas: number;
  saldoAtual: number;
  previsaoSaldo: number;
  dias: BackendFluxoDia[];
}

interface BackendMensagem {
  id: number;
  sessaoId: string;
  remetente: 'USUARIO' | 'BOT';
  conteudo: string;
  fonteResposta?: ChatMessage['origem'];
  criadoEm?: string;
}

function toUser(u: BackendUser): FinanceUser {
  return {
    id: u.id,
    nome: u.nomeOuRazao,
    tipo: u.tipoPessoa,
    documento: u.documento,
    email: u.email,
    rendaMensal: Number(u.rendaOuFaturamento ?? 0),
    cep: u.cep ?? '',
    ativo: u.ativo,
    dataNascimento: u.dataNascimento ?? undefined
  };
}

function toMensagem(m: BackendMensagem): ChatMessage {
  return { id: m.id, papel: m.remetente, conteudo: m.conteudo, origem: m.fonteResposta, criadoEm: m.criadoEm };
}

export const api = {
  /* ---------- sessão ---------- */
  hasToken: () => Boolean(localStorage.getItem(TOKEN_KEY)),
  onUnauthorized(handler: () => void) { unauthorizedHandler = handler; },
  logout() { localStorage.removeItem(TOKEN_KEY); },

  /* ---------- autenticação ---------- */
  async login(email: string, senha: string) {
    const res = await request<{ token: string }>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, senha })
    });
    if (res?.token) localStorage.setItem(TOKEN_KEY, res.token);
    return res;
  },

  /* ---------- usuário autenticado ---------- */
  async me() { return toUser(await request<BackendUser>('/api/users/me')); },
  async register(data: UserPayload) {
    return toUser(await request<BackendUser>('/api/users', { method: 'POST', body: JSON.stringify(data) }));
  },
  async updateMe(data: UserPayload) {
    return toUser(await request<BackendUser>('/api/users/me', { method: 'PUT', body: JSON.stringify(data) }));
  },

  /* ---------- lançamentos ---------- */
  async transactions() { return request<Transaction[]>('/api/lancamentos'); },
  async createTransaction(data: Omit<Transaction, 'id'>) {
    return request<Transaction>('/api/lancamentos', { method: 'POST', body: JSON.stringify(data) });
  },
  async updateTransaction(id: number, data: Partial<Transaction>) {
    return request<Transaction>(`/api/lancamentos/${id}`, { method: 'PUT', body: JSON.stringify(data) });
  },
  async deleteTransaction(id: number) {
    return request<void>(`/api/lancamentos/${id}`, { method: 'DELETE' });
  },

  /* ---------- categorias ---------- */
  async categories() { return request<Category[]>('/api/categorias'); },
  async createCategory(data: Omit<Category, 'id'>) {
    return request<Category>('/api/categorias', { method: 'POST', body: JSON.stringify(data) });
  },
  async updateCategory(id: number, data: Partial<Category>) {
    return request<Category>(`/api/categorias/${id}`, { method: 'PUT', body: JSON.stringify(data) });
  },

  /* ---------- dashboard ---------- */
  async monthlyStats(year: number): Promise<MonthlyStat[]> {
    const res = await request<BackendResumoAnual>(`/api/dashboard/resumo-anual?ano=${year}`);
    return (res.meses ?? []).map(m => ({
      mes: String(m.mes),
      receitas: Number(m.resumo?.totalReceitas ?? 0),
      despesas: Number(m.resumo?.totalDespesas ?? 0),
      saldo: Number(m.resumo?.saldo ?? 0)
    }));
  },
  async yearlyStats(years?: number[]): Promise<YearlyStat[]> {
    const current = new Date().getFullYear();
    const list = years ?? [current - 4, current - 3, current - 2, current - 1, current];
    const results = await Promise.all(list.map(y => request<BackendResumoAnual>(`/api/dashboard/resumo-anual?ano=${y}`)));
    return results.map(r => ({
      ano: r.ano,
      receitas: Number(r.total?.totalReceitas ?? 0),
      despesas: Number(r.total?.totalDespesas ?? 0)
    }));
  },
  async resumoMensal(ano: number, mes: number): Promise<MonthSummary> {
    const res = await request<BackendResumoMensal>(`/api/dashboard/resumo-mensal?ano=${ano}&mes=${mes}`);
    const r = res.resumo ?? ({} as BackendResumo);
    const categorias: CategoriaTotal[] = (res.porCategoria ?? []).map(c => ({
      categoriaId: c.categoriaId,
      nome: c.categoria ?? 'Sem categoria',
      tipo: c.tipo,
      total: Number(c.total ?? 0)
    }));
    return {
      ano: res.ano,
      mes: res.mes,
      receitas: Number(r.totalReceitas ?? 0),
      despesas: Number(r.totalDespesas ?? 0),
      saldo: Number(r.saldo ?? 0),
      receitasRealizadas: Number(r.receitasRealizadas ?? 0),
      despesasRealizadas: Number(r.despesasRealizadas ?? 0),
      receitasPendentes: Number(r.receitasPendentes ?? 0),
      despesasPendentes: Number(r.despesasPendentes ?? 0),
      saldoPrevisto: Number(r.saldoPrevisto ?? 0),
      categorias
    };
  },
  async cashflow(start: string, end: string): Promise<CashflowDay[]> {
    const res = await request<BackendFluxo>(
      `/api/dashboard/fluxo-caixa?inicio=${encodeURIComponent(start)}&fim=${encodeURIComponent(end)}`
    );
    return (res.dias ?? []).map(d => ({
      data: d.data,
      entradas: Number(d.entradas ?? 0),
      saidas: Number(d.saidas ?? 0),
      saldoLiquido: Number(d.saldoDia ?? 0),
      saldoAcumulado: Number(d.saldoAcumulado ?? 0)
    }));
  },

  /* ---------- chat ---------- */
  async chatHistory(sessionId: string) {
    const res = await request<BackendMensagem[]>(`/api/chat/sessao/${encodeURIComponent(sessionId)}`);
    return res.map(toMensagem);
  },
  async streamChat(sessionId: string, message: string, file: File | null, onChunk: (texto: string) => void): Promise<string> {
    const headers: Record<string, string> = { ...authHeaders() };
    let body: BodyInit;
    if (file) {
      const form = new FormData();
      form.append('sessaoId', sessionId);
      form.append('conteudo', message);
      form.append('arquivo', file);
      body = form;
    } else {
      headers['Content-Type'] = 'application/json';
      body = JSON.stringify({ sessaoId: sessionId, conteudo: message });
    }

    let response: Response;
    try {
      response = await fetch(`${API_BASE}/api/chat/mensagens`, { method: 'POST', headers, body });
    } catch {
      throw new ApiError('Não foi possível conectar ao servidor financeiro.');
    }

    if (response.status === 401) {
      localStorage.removeItem(TOKEN_KEY);
      unauthorizedHandler?.();
      throw new ApiError('Sua sessão expirou. Faça login novamente.', 401);
    }

    if (!response.ok || !response.body) {
      let payload: Record<string, unknown> = {};
      try { payload = await response.json(); } catch { /* resposta sem corpo JSON */ }
      const message2 = String(payload.mensagem ?? payload.message ?? payload.error ?? `Não foi possível concluir a solicitação (HTTP ${response.status}).`);
      throw new ApiError(message2, response.status);
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let completo = '';
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      completo += decoder.decode(value, { stream: true });
      onChunk(completo);
    }
    return completo;
  },

  /* ---------- notificações ---------- */
  async notifications(): Promise<Notificacao[]> {
    return request<Notificacao[]>('/api/notificacoes');
  }
};
