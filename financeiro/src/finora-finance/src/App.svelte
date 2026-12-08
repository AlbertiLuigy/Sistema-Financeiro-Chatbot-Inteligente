<script lang="ts">
  import { onMount } from 'svelte';
  import { Activity, ArrowDownLeft, ArrowRight, ArrowUpRight, Bell, BriefcaseBusiness, Check, ChevronDown, CircleHelp, CreditCard, LayoutDashboard, LogOut, Menu, MoreHorizontal, Search, Sparkles, Tags, UserRound, X } from '@lucide/svelte';
  import Dashboard from './lib/pages/Dashboard.svelte';
  import Transactions from './lib/pages/Transactions.svelte';
  import Categories from './lib/pages/Categories.svelte';
  import Profile from './lib/pages/Users.svelte';
  import Cashflow from './lib/pages/Cashflow.svelte';
  import Chat from './lib/pages/Chat.svelte';
  import Login from './lib/pages/Login.svelte';
  import { api, ApiError, type UserPayload } from './lib/api';
  import { isoToday, brl, dateBR, firstDayOfMonth, lastDayOfMonth } from './lib/format';
  import type { CashflowDay, Category, ChatMessage, FinanceUser, MonthSummary, MonthlyStat, Notificacao, Transaction, YearlyStat } from './lib/types';

  let user = $state<FinanceUser | null>(null); let booting = $state(true);
  let activePage = $state('dashboard');
  let transactions = $state<Transaction[]>([]); let categories = $state<Category[]>([]);
  let monthlyStats = $state<MonthlyStat[]>([]); let yearlyStats = $state<YearlyStat[]>([]); let cashflowDays = $state<CashflowDay[]>([]);
  let messages = $state<ChatMessage[]>([]); let sessionId = $state('sessao-01');
  let loadingData = $state(false); let loadingCashflow = $state(false); let loadingChat = $state(false); let sendingChat = $state(false);
  let startDate = $state(firstDayOfMonth()); let endDate = $state(lastDayOfMonth());
  let sidebarOpen = $state(false); let accountMenuOpen = $state(false); let modal = $state<'transaction'|'category'|'profile'|null>(null); let editing = $state<Record<string, unknown> | null>(null);
  let notifications = $state<Notificacao[]>([]); let notificationsOpen = $state(false);
  let listaDetalhe = $state<{titulo: string; subtitulo: string; itens: Transaction[]} | null>(null);
  let mesResumo = $state<MonthSummary | null>(null); let mesResumoLoading = $state(false);
  const mesNome = ['Janeiro','Fevereiro','Março','Abril','Maio','Junho','Julho','Agosto','Setembro','Outubro','Novembro','Dezembro'];
  let errorMessage = $state(''); let errorTechnical = $state(''); let successMessage = $state(''); let saving = $state(false);
  let transactionForm = $state({descricao:'', valor:'', tipo:'DESPESA', status:'PENDENTE', categoriaId:'', dataVencimento:isoToday(), dataPagamento:'', recorrente:false});
  let categoryForm = $state({nome:'', tipo:'DESPESA'});
  let profileForm = $state({tipoPessoa:'PF', nomeOuRazao:'', documento:'', email:'', senha:'', rendaOuFaturamento:'', cep:'', ativo:true, dataNascimento:''});
  const navGroups = [
    {title:'VISÃO GERAL', items:[{id:'dashboard', label:'Dashboard', icon:LayoutDashboard},{id:'fluxo',label:'Fluxo de caixa',icon:Activity}]},
    {title:'ORGANIZAÇÃO', items:[{id:'lancamentos',label:'Lançamentos',icon:CreditCard},{id:'categorias',label:'Categorias',icon:Tags}]},
    {title:'CONTA', items:[{id:'perfil',label:'Perfil',icon:UserRound},{id:'chat',label:'Assistente IA',icon:Sparkles}]}
  ];
  const titles: Record<string,string> = {dashboard:'Dashboard',fluxo:'Fluxo de caixa',lancamentos:'Lançamentos',categorias:'Categorias',perfil:'Perfil',chat:'Assistente IA'};

  onMount(() => {
    api.onUnauthorized(() => { user = null; accountMenuOpen = false; });
    if (!api.hasToken()) { booting = false; return; }
    void (async () => {
      try { user = await api.me(); await loadData(); }
      catch { api.logout(); user = null; }
      finally { booting = false; }
    })();
  });

  async function handleAuthenticated(authenticated: FinanceUser) {
    user = authenticated; activePage = 'dashboard'; errorMessage = ''; errorTechnical = '';
    await loadData();
  }
  function logout() {
    api.logout(); user = null; accountMenuOpen = false;
    transactions = []; categories = []; monthlyStats = []; yearlyStats = []; cashflowDays = []; messages = []; notifications = []; notificationsOpen = false;
  }
  async function loadData() {
    loadingData = true;
    try {
      const [tx, cats, monthly, yearly, notifs] = await Promise.all([api.transactions(), api.categories(), api.monthlyStats(new Date().getFullYear()), api.yearlyStats(), api.notifications()]);
      transactions = tx; categories = cats; monthlyStats = monthly; yearlyStats = yearly; notifications = notifs;
    } catch (error) { showError(error); }
    finally { loadingData = false; }
    if (activePage === 'fluxo') void loadCashflow();
  }
  async function loadCashflow() {
    loadingCashflow = true;
    try { cashflowDays = await api.cashflow(startDate, endDate); }
    catch (error) { showError(error); }
    finally { loadingCashflow = false; }
  }
  async function loadChat(id = sessionId) {
    loadingChat = true;
    try { messages = await api.chatHistory(id); } catch (error) { showError(error); } finally { loadingChat = false; }
  }
  async function sendChat(content: string, file?: File | null) {
    const texto = content.trim();
    const userText = texto || (file ? `Arquivo: ${file.name}` : '');
    const botId = `bot-${Date.now()}`;
    messages = [...messages, { id: `local-${Date.now()}`, papel: 'USUARIO', conteudo: userText }, { id: botId, papel: 'BOT', conteudo: '' }];
    sendingChat = true;
    const aplicar = (bruto: string) => {
      const match = bruto.match(/\[FONTE:\s*(DADOS|MANUAL|MISTO|REGRA)\]/i);
      const origem = match ? (match[1].toUpperCase() as ChatMessage['origem']) : undefined;
      const conteudo = bruto.replace(/\[FONTE:\s*(DADOS|MANUAL|MISTO|REGRA)\]/gi, '').trim();
      messages = messages.map(m => m.id === botId ? { ...m, conteudo, origem } : m);
    };
    try {
      await api.streamChat(sessionId, texto, file ?? null, aplicar);
    } catch (error) {
      showError(error);
      messages = messages.map(m => m.id === botId ? { id: botId, papel: 'BOT', conteudo: 'Não consegui consultar o assistente agora. Verifique a conexão com o servidor e tente novamente.' } : m);
    } finally { sendingChat = false; }
  }
  function nomeCategoria(id: number) { return categories.find(c => c.id === id)?.nome ?? 'Sem categoria'; }
  function openListaDetalhe(titulo: string, subtitulo: string, itens: Transaction[]) {
    notificationsOpen = false; accountMenuOpen = false; mesResumo = null; listaDetalhe = { titulo, subtitulo, itens };
  }
  async function openMesResumo(ano: number, mes: number) {
    notificationsOpen = false; accountMenuOpen = false; listaDetalhe = null;
    mesResumoLoading = true;
    mesResumo = { ano, mes, receitas: 0, despesas: 0, saldo: 0, receitasRealizadas: 0, despesasRealizadas: 0, receitasPendentes: 0, despesasPendentes: 0, saldoPrevisto: 0, categorias: [] };
    try { mesResumo = await api.resumoMensal(ano, mes); }
    catch (error) { showError(error); mesResumo = null; }
    finally { mesResumoLoading = false; }
  }
  function fecharDetalhe() { listaDetalhe = null; mesResumo = null; }
  function showError(error: unknown) {
    errorMessage = error instanceof Error ? error.message : 'Ocorreu um erro inesperado.';
    errorTechnical = error instanceof ApiError ? [error.status ? `HTTP ${error.status}` : '', error.detail].filter(Boolean).join(' · ') : '';
    window.setTimeout(() => { errorMessage = ''; errorTechnical = ''; }, 6500);
  }
  function notify(message: string) { successMessage = message; window.setTimeout(() => successMessage = '', 2600); }
  function navigate(id: string) { activePage = id; sidebarOpen = false; accountMenuOpen = false; errorMessage = ''; if (id === 'fluxo') void loadCashflow(); if (id === 'chat' && !messages.length) void loadChat(); }
  function editTransaction(item?: Transaction) {
    editing = item ? { ...item } : null;
    transactionForm = item
      ? { descricao: item.descricao, valor: String(item.valor), tipo: item.tipo, status: item.status, categoriaId: String(item.categoriaId), dataVencimento: item.dataVencimento, dataPagamento: item.dataPagamento ?? '', recorrente: item.recorrente }
      : { descricao: '', valor: '', tipo: 'DESPESA', status: 'PENDENTE', categoriaId: '', dataVencimento: isoToday(), dataPagamento: '', recorrente: false };
    modal = 'transaction';
  }
  function editCategory(item?: Category) { editing = item ? { ...item } : null; categoryForm = item ? { nome: item.nome, tipo: item.tipo } : { nome: '', tipo: 'DESPESA' }; modal = 'category'; }
  function editProfile() {
    if (!user) return;
    accountMenuOpen = false; editing = { ...user };
    profileForm = { tipoPessoa: user.tipo, nomeOuRazao: user.nome, documento: user.documento, email: user.email, senha: '', rendaOuFaturamento: user.rendaMensal ? String(user.rendaMensal) : '', cep: user.cep, ativo: user.ativo, dataNascimento: user.dataNascimento ?? '' };
    modal = 'profile';
  }
  async function saveModal(event: SubmitEvent) {
    event.preventDefault(); saving = true;
    try {
      if (modal === 'transaction') {
        const data = { descricao: transactionForm.descricao, valor: Number(transactionForm.valor), tipo: transactionForm.tipo as 'RECEITA'|'DESPESA', status: transactionForm.status as 'PENDENTE'|'PAGO'|'CANCELADO', categoriaId: Number(transactionForm.categoriaId), dataVencimento: transactionForm.dataVencimento, dataPagamento: transactionForm.dataPagamento || null, recorrente: transactionForm.recorrente };
        if (editing) await api.updateTransaction(Number(editing.id), data); else await api.createTransaction(data);
        notify(editing ? 'Lançamento atualizado.' : 'Lançamento criado.'); modal = null; await loadData();
      } else if (modal === 'category') {
        const data = { nome: categoryForm.nome, tipo: categoryForm.tipo as 'RECEITA'|'DESPESA' };
        if (editing) await api.updateCategory(Number(editing.id), data); else await api.createCategory(data);
        notify(editing ? 'Categoria atualizada.' : 'Categoria criada.'); modal = null; await loadData();
      } else if (modal === 'profile') {
        const payload: UserPayload = {
          tipoPessoa: profileForm.tipoPessoa as 'PF'|'PJ', nomeOuRazao: profileForm.nomeOuRazao.trim(), documento: profileForm.documento.trim(), email: profileForm.email.trim(), ativo: profileForm.ativo,
          rendaOuFaturamento: profileForm.rendaOuFaturamento ? Number(profileForm.rendaOuFaturamento) : undefined,
          cep: profileForm.cep.trim() || undefined,
          dataNascimento: profileForm.tipoPessoa === 'PF' && profileForm.dataNascimento ? profileForm.dataNascimento : null,
          ...(profileForm.senha ? { senha: profileForm.senha } : {})
        };
        user = await api.updateMe(payload);
        notify('Perfil atualizado.'); modal = null;
      }
    } catch (error) { showError(error); } finally { saving = false; }
  }
  async function updateTransaction(item: Transaction, patch: Partial<Transaction>, message: string) {
    try { await api.updateTransaction(item.id, patch); notify(message); await loadData(); } catch (error) { showError(error); }
  }
  async function deleteTransaction(item: Transaction) {
    if (!window.confirm(`Excluir o lançamento “${item.descricao}”?`)) return;
    try { await api.deleteTransaction(item.id); notify('Lançamento excluído.'); await loadData(); } catch (error) { showError(error); }
  }
  function monthRange(start: string, end: string) { startDate = start; endDate = end; if (activePage === 'fluxo') void loadCashflow(); }
  async function changeYear(year: number) { try { monthlyStats = await api.monthlyStats(year); } catch (error) { showError(error); } }
  function onPersonType(value: string) { profileForm.tipoPessoa = value; if (value === 'PJ') profileForm.dataNascimento = ''; }
</script>

<svelte:head><title>{user ? titles[activePage] : 'Entrar'} — Finora</title></svelte:head>

{#if booting}
  <div class="auth-shell"><div class="auth-card panel"><p class="auth-subtitle">Carregando sua sessão...</p></div></div>
{:else if !user}
  <Login onAuthenticated={handleAuthenticated}/>
{:else}
<div class="app-shell">
  {#if sidebarOpen}<button class="mobile-backdrop" aria-label="Fechar menu" onclick={() => sidebarOpen=false}></button>{/if}
  <aside class:sidebar-open={sidebarOpen} class="sidebar">
    <a href="#dashboard" class="brand" onclick={(e)=>{e.preventDefault();navigate('dashboard')}}><span class="brand-mark"><span></span><span></span><span></span><span></span></span><span class="brand-name">finora<span>.</span></span></a>
    <button class="workspace-switch" onclick={() => navigate('perfil')}><span class="workspace-icon"><BriefcaseBusiness size={16}/></span><span class="workspace-copy"><strong>Minha conta</strong><small>{user.tipo === 'PJ' ? 'Pessoa jurídica' : 'Pessoa física'}</small></span><ChevronDown size={15}/></button>
    <div class="nav-groups">{#each navGroups as group}<div class="nav-group"><p>{group.title}</p>{#each group.items as item}<button class:nav-active={activePage===item.id} class="nav-link" onclick={() => navigate(item.id)}><item.icon size={17} strokeWidth={1.8}/><span>{item.label}</span>{#if item.id==='chat'}<span class="new-label">NOVO</span>{/if}</button>{/each}</div>{/each}</div>
    <div class="sidebar-bottom"><div class="sidebar-tip"><span class="tip-spark"><Sparkles size={15}/></span><strong>Um passo de cada vez.</strong><span>Suas escolhas de hoje constroem seu amanhã financeiro.</span></div><button class="nav-link sidebar-help" onclick={() => navigate('chat')}><CircleHelp size={17}/><span>Ajuda e suporte</span></button><div class="sidebar-account"><span class="account-avatar">{(user.nome ?? 'F').slice(0,1).toUpperCase()}</span><span class="account-details"><strong>{user.nome}</strong><small>{user.tipo === 'PJ' ? 'Pessoa jurídica' : 'Pessoa física'}</small></span><button class="account-menu" aria-label="Sair da conta" title="Sair" onclick={logout}><LogOut size={17}/></button></div></div>
  </aside>
  <main class="main-area"><header class="topbar"><div class="topbar-left"><button class="icon-button mobile-menu-button" aria-label="Abrir menu" onclick={() => sidebarOpen=true}><Menu size={20}/></button><div class="breadcrumbs"><span>Início</span><ArrowRight size={13}/><strong>{titles[activePage]}</strong></div></div><div class="topbar-actions"><button class="icon-button" aria-label="Buscar lançamentos" title="Buscar lançamentos" onclick={() => navigate('lancamentos')}><Search size={18}/></button><span class="topbar-divider"></span><div class="user-picker-wrap"><button class="user-picker" onclick={() => accountMenuOpen=!accountMenuOpen}><span class="picker-avatar">{#if user.tipo==='PJ'}<BriefcaseBusiness size={15}/>{:else}<UserRound size={15}/>{/if}</span><span class="picker-name"><strong>{user.nome}</strong><small>{user.tipo}</small></span><ChevronDown size={14}/></button>{#if accountMenuOpen}<div class="user-dropdown"><div class="dropdown-label">MINHA CONTA</div><button class="dropdown-selected" onclick={editProfile}><span class="picker-avatar small-picker">{#if user.tipo==='PJ'}<BriefcaseBusiness size={14}/>{:else}<UserRound size={14}/>{/if}</span><span><strong>{user.nome}</strong><small>{user.email}</small></span></button><button class="add-user-dropdown" onclick={logout}><LogOut size={14}/> Sair da conta</button></div>{/if}</div><div class="notif-wrap"><button class="icon-button notification-button" aria-label="Notificações" onclick={() => {notificationsOpen = !notificationsOpen; accountMenuOpen = false}}><Bell size={18}/>{#if notifications.length}<i></i>{/if}</button>{#if notificationsOpen}<div class="notif-dropdown"><div class="dropdown-label">NOTIFICAÇÕES</div>{#if notifications.length}{#each notifications as n}<button class="notif-item" onclick={() => {notificationsOpen = false; navigate('lancamentos')}}><span class:notif-late={n.atrasado} class="notif-ic">{#if n.tipo === 'DESPESA'}<ArrowUpRight size={14}/>{:else}<ArrowDownLeft size={14}/>{/if}</span><span class="notif-main"><strong>{n.descricao}</strong><small>{n.tipo === 'DESPESA' ? 'A pagar' : 'A receber'} · {n.categoriaNome} · {n.atrasado ? 'venceu' : 'vence'} {dateBR(n.dataVencimento)}</small></span><span class="notif-value">{brl(n.valor)}</span></button>{/each}{:else}<div class="notif-empty">Nada pendente para os próximos dias.</div>{/if}</div>{/if}</div></div></header>
    {#if errorMessage}<div class="toast toast-error"><span class="toast-indicator">!</span><span><strong>{errorMessage}</strong>{#if errorTechnical}<small>{errorTechnical}</small>{/if}</span><button aria-label="Fechar aviso" onclick={() => errorMessage=''}><X size={16}/></button></div>{/if}
    {#if successMessage}<div class="toast toast-success"><span class="toast-indicator"><Check size={14}/></span><strong>{successMessage}</strong><button aria-label="Fechar aviso" onclick={() => successMessage=''}><X size={16}/></button></div>{/if}
    {#if activePage==='dashboard'}<Dashboard user={user} {transactions} {categories} {monthlyStats} {yearlyStats} loading={loadingData} {startDate} {endDate} onRange={monthRange} onYear={changeYear} onAdd={() => editTransaction()} onNavigate={navigate} onCardSelect={(titulo, subtitulo, itens) => openListaDetalhe(titulo, subtitulo, itens)} onMonthSelect={(ano, mes) => openMesResumo(ano, mes)}/>
    {:else if activePage==='lancamentos'}<Transactions {transactions} {categories} loading={loadingData} onAdd={() => editTransaction()} onEdit={(item) => editTransaction(item)} onPaid={(item) => updateTransaction(item,{status:'PAGO',dataPagamento:isoToday()},'Lançamento marcado como pago.')} onCancel={(item) => updateTransaction(item,{status:'CANCELADO'},'Lançamento cancelado.')} onDelete={deleteTransaction}/>
    {:else if activePage==='categorias'}<Categories {categories} loading={loadingData} onAdd={() => editCategory()} onEdit={(item) => editCategory(item)}/>
    {:else if activePage==='perfil'}<Profile {user} onEdit={editProfile}/>
    {:else if activePage==='fluxo'}<Cashflow user={user} days={cashflowDays} loading={loadingCashflow} {startDate} {endDate} onFilter={monthRange}/>
    {:else}<Chat user={user} {messages} loading={loadingChat} sending={sendingChat} {sessionId} onSession={(id) => {sessionId=id;messages=[]}} onSend={sendChat} onLoad={loadChat}/>{/if}
  </main>
</div>

{#if modal}<div class="modal-backdrop" role="presentation" onclick={(event) => {if(event.target===event.currentTarget)modal=null}} onkeydown={(event)=>{if(event.key==='Escape')modal=null}}><div class="modal-card" role="dialog" aria-modal="true" aria-labelledby="modal-title"><header class="modal-header"><div><p class="eyebrow">{modal==='transaction'?'MOVIMENTAÇÃO':modal==='category'?'ORGANIZAÇÃO':'MINHA CONTA'}</p><h2 id="modal-title">{editing?'Editar':'Novo'} {modal==='transaction'?'lançamento':modal==='category'?'categoria':'perfil'}</h2></div><button class="icon-button" aria-label="Fechar" onclick={() => modal=null}><X size={18}/></button></header>
  <form onsubmit={saveModal}>
  {#if modal==='transaction'}<div class="form-grid"><label class="form-field full-field">Descrição<input required bind:value={transactionForm.descricao} placeholder="Ex.: Conta de luz"/></label><label class="form-field">Valor (R$)<input required type="number" min="0.01" step="0.01" bind:value={transactionForm.valor} placeholder="0,00"/></label><label class="form-field">Tipo<select bind:value={transactionForm.tipo}><option value="RECEITA">Receita</option><option value="DESPESA">Despesa</option></select></label><label class="form-field">Categoria<select required bind:value={transactionForm.categoriaId}><option value="" disabled>Selecione</option>{#each categories.filter(c=>c.tipo===transactionForm.tipo) as cat}<option value={String(cat.id)}>{cat.nome}</option>{/each}</select></label><label class="form-field">Status<select bind:value={transactionForm.status}><option value="PENDENTE">Pendente</option><option value="PAGO">Pago</option><option value="CANCELADO">Cancelado</option></select></label><label class="form-field">Data de vencimento<input required type="date" bind:value={transactionForm.dataVencimento}/></label><label class="form-field">Data de pagamento<input type="date" bind:value={transactionForm.dataPagamento}/></label><label class="checkbox-field full-field"><input type="checkbox" bind:checked={transactionForm.recorrente}/> Lançamento recorrente</label></div>
  {:else if modal==='category'}<div class="form-grid"><label class="form-field full-field">Nome da categoria<input required bind:value={categoryForm.nome} placeholder="Ex.: Alimentação"/></label><label class="form-field full-field">Tipo de movimentação<select bind:value={categoryForm.tipo}><option value="RECEITA">Receita</option><option value="DESPESA">Despesa</option></select></label></div>
  {:else}<div class="form-grid"><label class="form-field">Tipo de pessoa<select value={profileForm.tipoPessoa} onchange={(e)=>onPersonType(e.currentTarget.value)}><option value="PF">Pessoa física · PF</option><option value="PJ">Pessoa jurídica · PJ</option></select></label><label class="form-field">{profileForm.tipoPessoa==='PF'?'Nome completo':'Razão social'}<input required bind:value={profileForm.nomeOuRazao} placeholder={profileForm.tipoPessoa==='PF'?'Seu nome completo':'Razão social da empresa'}/></label><label class="form-field">{profileForm.tipoPessoa==='PF'?'CPF':'CNPJ'}<input required bind:value={profileForm.documento} placeholder={profileForm.tipoPessoa==='PF'?'000.000.000-00':'00.000.000/0000-00'}/></label><label class="form-field">E-mail<input required type="email" bind:value={profileForm.email} placeholder="voce@email.com"/></label>{#if profileForm.tipoPessoa==='PF'}<label class="form-field">Data de nascimento<input type="date" bind:value={profileForm.dataNascimento}/></label>{/if}<label class="form-field">{profileForm.tipoPessoa==='PF'?'Renda mensal (R$)':'Faturamento mensal (R$)'}<input type="number" min="0" step="0.01" bind:value={profileForm.rendaOuFaturamento} placeholder="0,00"/></label><label class="form-field">CEP<input bind:value={profileForm.cep} placeholder="00000-000"/></label><label class="form-field">Nova senha<input type="password" minlength="6" autocomplete="new-password" bind:value={profileForm.senha} placeholder="Deixe em branco para manter"/></label><label class="checkbox-field full-field"><input type="checkbox" bind:checked={profileForm.ativo}/> Conta ativa</label></div>{/if}
  <footer class="modal-footer"><button type="button" class="button button-quiet" onclick={() => modal=null}>Cancelar</button><button type="submit" class="button button-primary" disabled={saving}>{saving?'Salvando...':editing?'Salvar alterações':'Criar '+(modal==='transaction'?'lançamento':modal==='category'?'categoria':'perfil')}</button></footer>
  </form></div></div>{/if}

{#if listaDetalhe || mesResumo}
<div class="modal-backdrop" role="presentation" onclick={(event) => {if(event.target===event.currentTarget)fecharDetalhe()}} onkeydown={(event)=>{if(event.key==='Escape')fecharDetalhe()}}><div class="modal-card" role="dialog" aria-modal="true" aria-labelledby="detail-title"><header class="modal-header"><div><p class="eyebrow">RESUMO</p><h2 id="detail-title">{mesResumo ? `${mesNome[mesResumo.mes - 1]} de ${mesResumo.ano}` : listaDetalhe?.titulo}</h2>{#if listaDetalhe}<p class="page-subtitle">{listaDetalhe.subtitulo}</p>{/if}</div><button class="icon-button" aria-label="Fechar" onclick={fecharDetalhe}><X size={18}/></button></header>
  {#if mesResumo}
    {#if mesResumoLoading}<div class="detail-empty">Carregando resumo do mês...</div>{:else}
    <div class="detail-summary"><div><span>Receitas</span><strong class="pos">{brl(mesResumo.receitas)}</strong></div><div><span>Despesas</span><strong class="neg">{brl(mesResumo.despesas)}</strong></div><div><span>Saldo do período</span><strong>{brl(mesResumo.saldo)}</strong></div><div><span>Saldo previsto</span><strong>{brl(mesResumo.saldoPrevisto)}</strong></div><div><span>A receber</span><strong class="pos">{brl(mesResumo.receitasPendentes)}</strong></div><div><span>A pagar</span><strong class="neg">{brl(mesResumo.despesasPendentes)}</strong></div></div>
    {#if mesResumo.categorias.length}<p class="dropdown-label">POR CATEGORIA</p><div class="detail-list">{#each mesResumo.categorias as cat}<div class="detail-row"><span class:notif-late={cat.tipo === 'DESPESA'} class="notif-ic">{#if cat.tipo === 'DESPESA'}<ArrowUpRight size={14}/>{:else}<ArrowDownLeft size={14}/>{/if}</span><span class="detail-row-main"><strong>{cat.nome}</strong><small>{cat.tipo === 'RECEITA' ? 'Receita' : 'Despesa'}</small></span><span class:pos={cat.tipo === 'RECEITA'} class:neg={cat.tipo === 'DESPESA'} class="detail-row-value">{brl(cat.total)}</span></div>{/each}</div>{/if}
    {/if}
  {:else if listaDetalhe}
    {#if listaDetalhe.itens.length}<div class="detail-list">{#each listaDetalhe.itens as item}<div class="detail-row"><span class:notif-late={item.tipo === 'DESPESA'} class="notif-ic">{#if item.tipo === 'DESPESA'}<ArrowUpRight size={14}/>{:else}<ArrowDownLeft size={14}/>{/if}</span><span class="detail-row-main"><strong>{item.descricao}</strong><small>{nomeCategoria(item.categoriaId)} · {dateBR(item.dataVencimento)} · {item.status === 'PAGO' ? 'Pago' : 'Pendente'}</small></span><span class:pos={item.tipo === 'RECEITA'} class:neg={item.tipo === 'DESPESA'} class="detail-row-value">{brl(item.valor)}</span></div>{/each}</div>{:else}<div class="detail-empty">Nenhum lançamento nesta seleção.</div>{/if}
  {/if}
</div></div>
{/if}
{/if}
