<script lang="ts">
  import { ArrowDownLeft, ArrowUpRight, CalendarDays, Download, Wallet } from '@lucide/svelte';
  import type { CashflowDay, FinanceUser } from '../types';
  import { brl, dateBR } from '../format';
  let { user, days, loading, startDate, endDate, onFilter }: {user: FinanceUser | null; days: CashflowDay[]; loading: boolean; startDate: string; endDate: string; onFilter: (start: string, end: string) => void} = $props();
  let start = $state(''); let end = $state('');
  $effect(() => {start = startDate; end = endDate});
  let income = $derived(days.reduce((total, day) => total + Number(day.entradas), 0));
  let expenses = $derived(days.reduce((total, day) => total + Number(day.saidas), 0));
  function exportCsv() {
    const num = (valor: number | string) => Number(valor ?? 0).toFixed(2).replace('.', ',');
    const dia = (valor: string) => { const partes = (valor ?? '').slice(0, 10).split('-'); return partes.length === 3 ? `${partes[2]}/${partes[1]}/${partes[0]}` : valor; };
    const linhas = [
      ['Data', 'Entradas (R$)', 'Saidas (R$)', 'Saldo do dia (R$)', 'Saldo acumulado (R$)'],
      ...days.map(d => [dia(d.data), num(d.entradas), num(d.saidas), num(d.saldoLiquido), num(d.saldoAcumulado)])
    ].map(linha => linha.join(';')).join('\r\n');
    const blob = new Blob(['\ufeff' + linhas], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url; link.download = `fluxo-de-caixa_${startDate}_a_${endDate}.csv`;
    document.body.appendChild(link); link.click(); link.remove();
    URL.revokeObjectURL(url);
  }
</script>
<section class="content-page">
  <div class="page-heading-row"><div><p class="eyebrow">PLANEJAMENTO</p><h1>Fluxo de caixa</h1><p class="page-subtitle">Visualize o saldo dia a dia, incluindo lançamentos previstos.</p></div><span class="active-user-context"><span class="user-context-dot"></span>{user?.nome ?? 'Nenhum perfil selecionado'}</span></div>
  <article class="panel cashflow-filter"><div class="cash-filter-heading"><CalendarDays size={17}/><div><strong>Personalize seu período</strong><span>Escolha as datas para projetar seu caixa.</span></div></div><div class="cash-filter-fields"><label>Data inicial<input type="date" bind:value={start}/></label><label>Data final<input type="date" bind:value={end}/></label><button class="button button-primary" onclick={() => onFilter(start, end)}>Aplicar filtros</button></div></article>
  <div class="cashflow-summary-grid"><article class="cash-summary"><span><ArrowDownLeft size={16}/> Entradas previstas</span><strong class="positive-value">{brl(income)}</strong></article><article class="cash-summary"><span><ArrowUpRight size={16}/> Saídas previstas</span><strong class="negative-value">{brl(expenses)}</strong></article><article class="cash-summary"><span><Wallet size={16}/> Saldo final projetado</span><strong>{brl(days[days.length - 1]?.saldoAcumulado ?? 0)}</strong></article></div>
  <article class="panel cashflow-table-panel"><div class="panel-heading"><div><h2>Movimentações diárias</h2><p>Entradas, saídas e evolução do saldo acumulado</p></div><button class="button button-outline small-button" onclick={exportCsv}><Download size={14}/> Exportar</button></div>
    {#if loading}<div class="list-skeleton table-skeleton">{#each [1,2,3,4] as item}<div class="skeleton-row"><i></i><span></span><span></span></div>{/each}</div>
    {:else if days.length}<div class="table-wrap"><table class="data-table cash-table"><thead><tr><th>DATA</th><th>ENTRADAS</th><th>SAÍDAS</th><th>SALDO DO DIA</th><th class="align-right">SALDO ACUMULADO</th></tr></thead><tbody>{#each days as day}<tr class:negative-day={day.saldoAcumulado < 0}><td><strong>{dateBR(day.data)}</strong></td><td class="cash-positive">{brl(day.entradas)}</td><td class="cash-negative">{brl(day.saidas)}</td><td class:cash-negative={day.saldoLiquido < 0} class:cash-positive={day.saldoLiquido >= 0}>{brl(day.saldoLiquido)}</td><td class:cash-negative={day.saldoAcumulado < 0} class:cash-positive={day.saldoAcumulado >= 0} class="align-right"><strong>{brl(day.saldoAcumulado)}</strong>{#if day.saldoAcumulado < 0}<span class="negative-badge">Saldo negativo</span>{/if}</td></tr>{/each}</tbody></table></div>
    {:else}<div class="page-empty"><span class="empty-illustration"><Wallet size={22}/></span><strong>Nenhuma movimentação neste período</strong><span>Experimente selecionar outras datas ou criar lançamentos.</span></div>{/if}
    <p class="cashflow-disclaimer">Projeção considera lançamentos pagos e pendentes. Lançamentos cancelados são excluídos.</p>
  </article>
</section>
