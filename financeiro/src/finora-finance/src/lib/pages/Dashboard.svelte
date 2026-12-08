<script lang="ts">
  import { ArrowDownLeft, ArrowUpRight, ArrowUpRight as TrendUp, Wallet, CalendarDays, ChevronDown, Download, Plus, MoreHorizontal, ArrowRight, Sparkles, AlertCircle, CheckCircle2 } from '@lucide/svelte';
  import type { Category, FinanceUser, MonthlyStat, Transaction, YearlyStat } from '../types';
  import { brl, dateBR, isoDate, firstDayOfMonth, lastDayOfMonth } from '../format';
  let { user, transactions, categories, monthlyStats, yearlyStats, loading, startDate, endDate, onRange, onYear, onAdd, onNavigate, onCardSelect, onMonthSelect }: {
    user: FinanceUser | null; transactions: Transaction[]; categories: Category[]; monthlyStats: MonthlyStat[]; yearlyStats: YearlyStat[]; loading: boolean;
    startDate: string; endDate: string;
    onRange: (start: string, end: string) => void; onYear: (year: number) => void; onAdd: () => void; onNavigate: (page: string) => void;
    onCardSelect: (titulo: string, subtitulo: string, itens: Transaction[]) => void; onMonthSelect: (ano: number, mes: number) => void;
  } = $props();
  let period = $state('Este mês');
  let view = $state<'mensal' | 'anual'>('mensal');
  let thisMonth = $derived(new Date().getMonth());
  let thisYear = $state(new Date().getFullYear());
  let visibleTransactions = $derived(transactions.filter(t => t.status !== 'CANCELADO').slice().sort((a, b) => b.dataVencimento.localeCompare(a.dataVencimento)).slice(0, 5));
  let periodTx = $derived(transactions.filter(t => t.status !== 'CANCELADO' && t.dataVencimento >= startDate && t.dataVencimento <= endDate));
  let incomeTx = $derived(periodTx.filter(t => t.tipo === 'RECEITA' && t.status === 'PAGO'));
  let expenseTx = $derived(periodTx.filter(t => t.tipo === 'DESPESA' && t.status === 'PAGO'));
  let pendingIncomeTx = $derived(periodTx.filter(t => t.tipo === 'RECEITA' && t.status === 'PENDENTE'));
  let pendingExpensesTx = $derived(periodTx.filter(t => t.tipo === 'DESPESA' && t.status === 'PENDENTE'));
  let income = $derived(incomeTx.reduce((a, t) => a + Number(t.valor), 0));
  let expenses = $derived(expenseTx.reduce((a, t) => a + Number(t.valor), 0));
  let pendingIncome = $derived(pendingIncomeTx.reduce((a, t) => a + Number(t.valor), 0));
  let pendingExpenses = $derived(pendingExpensesTx.reduce((a, t) => a + Number(t.valor), 0));
  let maxMonth = $derived(Math.max(1, ...monthlyStats.flatMap(m => [Number(m.receitas) || 0, Number(m.despesas) || 0])));
  let monthNames = ['Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun', 'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez'];
  function categoryName(id: number) { return categories.find(c => c.id === id)?.nome ?? 'Sem categoria'; }
  function pickPeriod(value: string) {
    period = value;
    const now = new Date();
    const end = new Date(now.getFullYear(), now.getMonth() + 1, 0);
    const start = value === 'Últimos 3 meses' ? new Date(now.getFullYear(), now.getMonth() - 2, 1) : value === 'Últimos 6 meses' ? new Date(now.getFullYear(), now.getMonth() - 5, 1) : new Date(now.getFullYear(), now.getMonth(), 1);
    onRange(start.toISOString().slice(0, 10), end.toISOString().slice(0, 10));
  }
  function barHeight(value: number, max: number) { return `${Math.max(value ? 7 : 2, value / max * 100)}%`; }
</script>

<section class="dashboard-page">
  <div class="welcome-row">
    <div><p class="eyebrow">{new Intl.DateTimeFormat('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' }).format(new Date())}</p><h1>Olá, {user?.nome?.split(' ')[0] ?? 'bem-vindo'} <span>✳</span></h1><p class="page-subtitle">Aqui está um resumo das suas finanças.</p></div>
    <button class="button button-primary" onclick={onAdd}><Plus size={17} strokeWidth={2.4} /> Novo lançamento</button>
  </div>

  <div class="toolbar dashboard-toolbar">
    <div class="tabs tabs-filter"><button class:active={period === 'Este mês'} onclick={() => pickPeriod('Este mês')}>Este mês</button><button class:active={period === 'Últimos 3 meses'} onclick={() => pickPeriod('Últimos 3 meses')}>3 meses</button><button class:active={period === 'Últimos 6 meses'} onclick={() => pickPeriod('Últimos 6 meses')}>6 meses</button></div>
    <label class="year-select"><CalendarDays size={15}/><span>Visão {thisYear}</span><ChevronDown size={14}/><select aria-label="Ano" bind:value={thisYear} onchange={() => {onRange(`${thisYear}-01-01`, `${thisYear}-12-31`);onYear(thisYear)}}><option value={thisYear}>{thisYear}</option><option value={thisYear - 1}>{thisYear - 1}</option><option value={thisYear - 2}>{thisYear - 2}</option></select></label>
    <button class="button button-quiet export-button" onclick={() => onNavigate('fluxo')}><Download size={15}/> Fluxo de caixa</button>
  </div>

  <div class="stats-grid">
    <button type="button" class="stat-card clickable" onclick={() => onCardSelect('Entradas recebidas', `${period} · receitas pagas`, incomeTx)}><div class="stat-top"><span class="stat-icon icon-green"><ArrowDownLeft size={18}/></span><span class="stat-caption">ENTRADAS RECEBIDAS</span><MoreHorizontal size={18} class="muted-icon"/></div><strong class="stat-value">{loading ? '••••••' : brl(income)}</strong><div class="stat-foot"><span class="stat-detail"><span class="dot dot-green"></span>Receitas pagas</span><span class="stat-trend trend-up"><TrendUp size={13}/> recebido</span></div></button>
    <button type="button" class="stat-card clickable" onclick={() => onCardSelect('Saídas pagas', `${period} · despesas pagas`, expenseTx)}><div class="stat-top"><span class="stat-icon icon-red"><ArrowUpRight size={18}/></span><span class="stat-caption">SAÍDAS PAGAS</span><MoreHorizontal size={18} class="muted-icon"/></div><strong class="stat-value">{loading ? '••••••' : brl(expenses)}</strong><div class="stat-foot"><span class="stat-detail"><span class="dot dot-red"></span>Despesas pagas</span><span class="stat-trend trend-neutral">neste período</span></div></button>
    <button type="button" class="stat-card clickable" onclick={() => onCardSelect('A receber', `${period} · receitas pendentes`, pendingIncomeTx)}><div class="stat-top"><span class="stat-icon icon-amber"><CalendarDays size={17}/></span><span class="stat-caption">A RECEBER</span><MoreHorizontal size={18} class="muted-icon"/></div><strong class="stat-value">{loading ? '••••••' : brl(pendingIncome)}</strong><div class="stat-foot"><span class="stat-detail">Receitas pendentes</span><span class="stat-trend trend-amber">{pendingIncomeTx.length} lançamentos</span></div></button>
    <button type="button" class="stat-card clickable" onclick={() => onCardSelect('Saldo previsto', `${period} · todas as movimentações`, periodTx)}><div class="stat-top"><span class="stat-icon icon-blue"><Wallet size={17}/></span><span class="stat-caption">SALDO PREVISTO</span><MoreHorizontal size={18} class="muted-icon"/></div><strong class="stat-value">{loading ? '••••••' : brl(income - expenses + pendingIncome - pendingExpenses)}</strong><div class="stat-foot"><span class="stat-detail">Após pendências</span><span class="stat-trend trend-blue">{pendingExpenses ? `${brl(pendingExpenses)} a pagar` : 'Tudo em dia'}</span></div></button>
  </div>

  <div class="dashboard-panels">
    <article class="panel chart-panel">
      <div class="panel-heading"><div><h2>Visão geral</h2><p>Acompanhe entradas e saídas ao longo do tempo</p></div><div class="tabs compact-tabs"><button class:active={view === 'mensal'} onclick={() => view = 'mensal'}>Mensal</button><button class:active={view === 'anual'} onclick={() => view = 'anual'}>Anual</button></div></div>
      <div class="chart-legend"><span><i class="legend-dot legend-income"></i>Entradas</span><span><i class="legend-dot legend-expense"></i>Saídas</span><span class="legend-balance"><i class="legend-dash"></i>Saldo líquido</span></div>
      {#if loading}<div class="chart-skeleton"><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div>
      {:else if (view === 'mensal' ? monthlyStats.length : yearlyStats.length)}
        <div class="bar-chart" aria-label="Gráfico de receitas e despesas">
          {#if view === 'mensal'}
            {#each monthNames as month, index}<div class="chart-column clickable" role="button" tabindex="0" title={`Ver resumo de ${month} de ${thisYear}`} onclick={() => onMonthSelect(thisYear, index + 1)} onkeydown={(e) => {if(e.key === 'Enter' || e.key === ' '){e.preventDefault(); onMonthSelect(thisYear, index + 1);}}}><div class="bar-pair"><div class="bar bar-income" style={`height:${barHeight(Number(monthlyStats[index]?.receitas) || 0, maxMonth)}`}></div><div class="bar bar-expense" style={`height:${barHeight(Number(monthlyStats[index]?.despesas) || 0, maxMonth)}`}></div></div><span class:current-month={index === thisMonth}>{month}</span></div>{/each}
          {:else}
            {#each yearlyStats.slice(-8) as stat}<div class="chart-column"><div class="bar-pair"><div class="bar bar-income" style={`height:${barHeight(Number(stat.receitas) || 0, Math.max(1, ...yearlyStats.map(y => Number(y.receitas) || 0), ...yearlyStats.map(y => Number(y.despesas) || 0)))}`}></div><div class="bar bar-expense" style={`height:${barHeight(Number(stat.despesas) || 0, Math.max(1, ...yearlyStats.map(y => Number(y.receitas) || 0), ...yearlyStats.map(y => Number(y.despesas) || 0)))}`}></div></div><span>{stat.ano}</span></div>{/each}
          {/if}
        </div>
        <div class="chart-axis"><span>R$ 0</span><span>Valores em R$</span></div>
      {:else}<div class="chart-empty"><span class="empty-illustration"><Wallet size={22}/></span><strong>Seu gráfico começa aqui</strong><span>Adicione lançamentos para visualizar sua evolução financeira.</span><button class="text-action" onclick={onAdd}>Adicionar lançamento <ArrowRight size={14}/></button></div>{/if}
    </article>

    <article class="panel insights-panel"><div class="panel-heading"><div class="insights-title"><span class="sparkle-icon"><Sparkles size={17}/></span><div><h2>Resumo inteligente</h2><p>Um olhar sobre suas finanças</p></div></div><span class="ai-chip">IA</span></div>
      <div class="insights-content">
        <div class="insight-highlight"><span class="insight-label"><span class="dot dot-green"></span> RESULTADO DO PERÍODO</span><strong>{brl(income - expenses)}</strong><span>Receitas recebidas menos despesas pagas</span></div>
        {#if pendingExpenses > 0}<div class="insight-note"><span class="note-icon note-warn"><AlertCircle size={17}/></span><p>Você tem <strong>{brl(pendingExpenses)}</strong> em despesas pendentes para organizar.</p></div>{:else}<div class="insight-note"><span class="note-icon note-ok"><CheckCircle2 size={17}/></span><p>Você não tem despesas pendentes. <strong>Continue assim!</strong></p></div>{/if}
        <button class="insight-link" onclick={() => onNavigate('chat')}>Conversar com a Finora <ArrowRight size={15}/></button>
      </div>
      <div class="insight-footer"><Sparkles size={13}/> Insights personalizados com IA</div>
    </article>
  </div>

  <article class="panel transactions-panel"><div class="panel-heading"><div><h2>Lançamentos recentes</h2><p>Suas últimas movimentações financeiras</p></div><button class="text-action" onclick={() => onNavigate('lancamentos')}>Ver todos <ArrowRight size={15}/></button></div>
    {#if loading}<div class="list-skeleton">{#each [1,2,3] as row}<div class="skeleton-row"><i></i><span></span><span></span></div>{/each}</div>
    {:else if visibleTransactions.length}<div class="transaction-list">{#each visibleTransactions as transaction}<div class="transaction-row"><span class:tx-green={transaction.tipo === 'RECEITA'} class:tx-red={transaction.tipo === 'DESPESA'} class="transaction-icon">{#if transaction.tipo === 'RECEITA'}<ArrowDownLeft size={17}/>{:else}<ArrowUpRight size={17}/>{/if}</span><div class="transaction-main"><strong>{transaction.descricao}</strong><span>{categoryName(transaction.categoriaId)} · {dateBR(transaction.dataVencimento)}</span></div><span class:amount-positive={transaction.tipo === 'RECEITA'} class="transaction-amount">{transaction.tipo === 'RECEITA' ? '+' : '−'} {brl(transaction.valor)}</span><span class:status-paid={transaction.status === 'PAGO'} class:status-pending={transaction.status === 'PENDENTE'} class="status-pill">{transaction.status === 'PAGO' ? 'Pago' : 'Pendente'}</span></div>{/each}</div>
    {:else}<div class="empty-inline"><span class="empty-illustration small"><Wallet size={19}/></span><span><strong>Nenhum lançamento por aqui</strong><br/>Seus lançamentos aparecerão nesta lista.</span><button class="button button-outline" onclick={onAdd}><Plus size={15}/> Adicionar</button></div>{/if}
  </article>
  <p class="cancel-note">Lançamentos cancelados não entram nos cálculos do resumo financeiro.</p>
</section>
