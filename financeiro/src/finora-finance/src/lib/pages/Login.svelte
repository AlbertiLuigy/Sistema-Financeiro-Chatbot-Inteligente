<script lang="ts">
  import { ArrowRight, Building2, Lock, Mail, Sparkles, UserRound } from '@lucide/svelte';
  import { api, ApiError } from '../api';
  import type { FinanceUser } from '../types';

  let { onAuthenticated }: { onAuthenticated: (user: FinanceUser) => void } = $props();

  let mode = $state<'login' | 'register'>('login');
  let loading = $state(false);
  let errorMessage = $state('');
  let errorTechnical = $state('');

  let loginForm = $state({ email: '', senha: '' });
  let registerForm = $state({
    tipoPessoa: 'PF' as 'PF' | 'PJ',
    nomeOuRazao: '',
    documento: '',
    email: '',
    senha: '',
    dataNascimento: '',
    rendaOuFaturamento: '',
    cep: ''
  });

  function showError(error: unknown) {
    errorMessage = error instanceof Error ? error.message : 'Ocorreu um erro inesperado.';
    errorTechnical = error instanceof ApiError
      ? [error.status ? `HTTP ${error.status}` : '', error.detail].filter(Boolean).join(' · ')
      : '';
  }

  function switchMode(next: 'login' | 'register') {
    mode = next;
    errorMessage = '';
    errorTechnical = '';
  }

  async function submitLogin(event: SubmitEvent) {
    event.preventDefault();
    loading = true; errorMessage = ''; errorTechnical = '';
    try {
      await api.login(loginForm.email.trim(), loginForm.senha);
      onAuthenticated(await api.me());
    } catch (error) { showError(error); }
    finally { loading = false; }
  }

  async function submitRegister(event: SubmitEvent) {
    event.preventDefault();
    loading = true; errorMessage = ''; errorTechnical = '';
    try {
      await api.register({
        tipoPessoa: registerForm.tipoPessoa,
        nomeOuRazao: registerForm.nomeOuRazao.trim(),
        documento: registerForm.documento.trim(),
        email: registerForm.email.trim(),
        senha: registerForm.senha,
        dataNascimento: registerForm.tipoPessoa === 'PF' && registerForm.dataNascimento ? registerForm.dataNascimento : null,
        rendaOuFaturamento: registerForm.rendaOuFaturamento ? Number(registerForm.rendaOuFaturamento) : undefined,
        cep: registerForm.cep.trim() || undefined
      });
      await api.login(registerForm.email.trim(), registerForm.senha);
      onAuthenticated(await api.me());
    } catch (error) { showError(error); }
    finally { loading = false; }
  }
</script>

<svelte:head><title>Entrar — Finora</title></svelte:head>

<div class="auth-shell">
  <div class="auth-card panel">
    <div class="auth-brand">
      <span class="brand-mark"><span></span><span></span><span></span><span></span></span>
      <span class="brand-name auth-brand-name">finora<span>.</span></span>
    </div>

    <div class="auth-tabs">
      <button class:active={mode === 'login'} onclick={() => switchMode('login')}>Entrar</button>
      <button class:active={mode === 'register'} onclick={() => switchMode('register')}>Criar conta</button>
    </div>

    {#if mode === 'login'}
      <p class="auth-subtitle">Acesse sua conta para ver suas finanças.</p>
      <form class="form-grid" onsubmit={submitLogin}>
        <label class="form-field full-field">E-mail
          <span class="auth-input"><Mail size={15}/><input required type="email" autocomplete="username" bind:value={loginForm.email} placeholder="voce@email.com"/></span>
        </label>
        <label class="form-field full-field">Senha
          <span class="auth-input"><Lock size={15}/><input required type="password" autocomplete="current-password" bind:value={loginForm.senha} placeholder="••••••••"/></span>
        </label>
        {#if errorMessage}<div class="auth-error full-field"><strong>{errorMessage}</strong>{#if errorTechnical}<small>{errorTechnical}</small>{/if}</div>{/if}
        <button type="submit" class="button button-primary auth-submit full-field" disabled={loading}>
          {loading ? 'Entrando...' : 'Entrar'} <ArrowRight size={16}/>
        </button>
      </form>
      <p class="auth-alt">Ainda não tem conta? <button class="text-action" onclick={() => switchMode('register')}>Cadastre-se</button></p>
    {:else}
      <p class="auth-subtitle">Crie seu perfil PF ou PJ para começar.</p>
      <form class="form-grid" onsubmit={submitRegister}>
        <label class="form-field full-field">Tipo de pessoa
          <select bind:value={registerForm.tipoPessoa}><option value="PF">Pessoa física · PF</option><option value="PJ">Pessoa jurídica · PJ</option></select>
        </label>
        <label class="form-field full-field">{registerForm.tipoPessoa === 'PF' ? 'Nome completo' : 'Razão social'}
          <input required bind:value={registerForm.nomeOuRazao} placeholder={registerForm.tipoPessoa === 'PF' ? 'Seu nome completo' : 'Razão social da empresa'}/>
        </label>
        <label class="form-field full-field">{registerForm.tipoPessoa === 'PF' ? 'CPF' : 'CNPJ'}
          <input required bind:value={registerForm.documento} placeholder={registerForm.tipoPessoa === 'PF' ? '000.000.000-00' : '00.000.000/0000-00'}/>
        </label>
        <label class="form-field full-field">E-mail
          <input required type="email" autocomplete="username" bind:value={registerForm.email} placeholder="voce@email.com"/>
        </label>
        <label class="form-field full-field">Senha
          <input required type="password" minlength="6" autocomplete="new-password" bind:value={registerForm.senha} placeholder="Mínimo de 6 caracteres"/>
        </label>
        {#if registerForm.tipoPessoa === 'PF'}
          <label class="form-field">Data de nascimento
            <input type="date" bind:value={registerForm.dataNascimento}/>
          </label>
        {/if}
        <label class="form-field">{registerForm.tipoPessoa === 'PF' ? 'Renda mensal (R$)' : 'Faturamento mensal (R$)'}
          <input type="number" min="0" step="0.01" bind:value={registerForm.rendaOuFaturamento} placeholder="0,00"/>
        </label>
        <label class="form-field">CEP
          <input bind:value={registerForm.cep} placeholder="00000-000"/>
        </label>
        {#if errorMessage}<div class="auth-error full-field"><strong>{errorMessage}</strong>{#if errorTechnical}<small>{errorTechnical}</small>{/if}</div>{/if}
        <button type="submit" class="button button-primary auth-submit full-field" disabled={loading}>
          {loading ? 'Criando conta...' : 'Criar conta'} <ArrowRight size={16}/>
        </button>
      </form>
      <p class="auth-alt">Já tem conta? <button class="text-action" onclick={() => switchMode('login')}>Entrar</button></p>
    {/if}

    <div class="auth-footer"><Sparkles size={13}/> Assistente financeiro com IA · Dados protegidos por usuário</div>
  </div>
</div>
