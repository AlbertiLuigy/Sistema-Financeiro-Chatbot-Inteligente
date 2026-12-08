<script lang="ts">
  import { Building2, Edit2, Mail, MapPin, UserRound } from '@lucide/svelte';
  import type { FinanceUser } from '../types';
  import { brl, dateBR } from '../format';
  let { user, onEdit }: { user: FinanceUser; onEdit: () => void } = $props();
</script>
<section class="content-page">
  <div class="page-heading-row"><div><p class="eyebrow">MINHA CONTA</p><h1>Perfil</h1><p class="page-subtitle">Gerencie suas informações pessoais e de acesso.</p></div><button class="button button-primary" onclick={onEdit}><Edit2 size={16}/> Editar perfil</button></div>
  <div class="user-count-strip"><UserRound size={18}/><span><strong>{user.nome}</strong><span> · Seus lançamentos, categorias e conversas estão vinculados a esta conta.</span></span></div>
  <article class="panel profile-card">
    <div class="profile-head">
      <span class:avatar-business={user.tipo === 'PJ'} class="user-avatar profile-avatar">{#if user.tipo === 'PJ'}<Building2 size={24}/>{:else}<UserRound size={24}/>{/if}</span>
      <div class="profile-identity"><h2>{user.nome}</h2><span class="user-type-label">Pessoa {user.tipo === 'PF' ? 'física' : 'jurídica'} · {user.tipo}</span><span class:status-user-off={!user.ativo} class="user-active-pill">{user.ativo ? 'Ativa' : 'Inativa'}</span></div>
    </div>
    <div class="profile-details">
      <div class="profile-item"><span>{user.tipo === 'PF' ? 'CPF' : 'CNPJ'}</span><strong>{user.documento || '—'}</strong></div>
      <div class="profile-item"><span>E-mail</span><strong><Mail size={13}/>{user.email}</strong></div>
      <div class="profile-item"><span>CEP</span><strong><MapPin size={13}/>{user.cep || 'Não informado'}</strong></div>
      {#if user.tipo === 'PF'}<div class="profile-item"><span>Data de nascimento</span><strong>{dateBR(user.dataNascimento)}</strong></div>{/if}
      <div class="profile-item"><span>{user.tipo === 'PF' ? 'Renda mensal' : 'Faturamento mensal'}</span><strong>{brl(Number(user.rendaMensal))}</strong></div>
    </div>
  </article>
</section>
