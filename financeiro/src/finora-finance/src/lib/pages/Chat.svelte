<script lang="ts">
  import { ArrowUp, Bot, Check, Copy, MessageCircle, Paperclip, Plus, Sparkles, UserRound, X } from '@lucide/svelte';
  import type { ChatMessage, FinanceUser } from '../types';
  import { fullDateBR } from '../format';
  let { user, messages, loading, sending, sessionId, onSession, onSend, onLoad }: {user: FinanceUser | null; messages: ChatMessage[]; loading: boolean; sending: boolean; sessionId: string; onSession: (id: string) => void; onSend: (message: string, file?: File | null) => void; onLoad: (id: string) => void} = $props();
  let draft = $state(''); let copiedId = $state<string | number | null>(null); let scrollEl: HTMLDivElement;
  let file = $state<File | null>(null); let fileError = $state(''); let fileInput: HTMLInputElement;
  const LIMITE_MB = 10;
  let suggestions = [
    {icon:'↗', text:'Como funcionam lançamentos cancelados?', kind:'MANUAL'},
    {icon:'◉', text:'Qual é o meu saldo atual?', kind:'DADOS'},
    {icon:'◷', text:'Quais contas ainda preciso pagar?', kind:'DADOS'},
    {icon:'✦', text:'Me dê dicas para organizar meu mês.', kind:'MANUAL'}
  ];
  $effect(() => { messages.length; sending; if (scrollEl) scrollEl.scrollTop = scrollEl.scrollHeight; });
  function onFileChange(event: Event) {
    const input = event.currentTarget as HTMLInputElement;
    const selecionado = input.files?.[0] ?? null;
    fileError = '';
    if (selecionado) {
      const permitido = selecionado.type.startsWith('image/') || selecionado.type === 'application/pdf';
      if (!permitido) fileError = 'Envie apenas fotos (imagem) ou arquivos PDF.';
      else if (selecionado.size > LIMITE_MB * 1024 * 1024) fileError = `O arquivo deve ter no máximo ${LIMITE_MB} MB.`;
      else file = selecionado;
    }
    input.value = '';
  }
  function removeFile() { file = null; fileError = ''; }
  function submit(value = draft) { const message = value.trim(); if ((!message && !file) || sending) return; const anexo = file; draft = ''; file = null; fileError = ''; onSend(message, anexo); }
  function keydown(event: KeyboardEvent) { if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); submit(); } }
  async function copyText(message: ChatMessage) { await navigator.clipboard?.writeText(message.conteudo); copiedId = message.id; window.setTimeout(() => copiedId = null, 1500); }
</script>
<section class="chat-page">
  <aside class="chat-sidebar"><div class="chat-sidebar-top"><div><p class="eyebrow">SEU ASSISTENTE</p><h2>Conversas</h2></div><button class="icon-button new-chat" aria-label="Nova conversa" onclick={() => {const id=`sessao-${String(Date.now()).slice(-6)}`;onSession(id);onLoad(id)}}><Plus size={17}/></button></div><button class="session-item session-active"><span class="session-icon"><MessageCircle size={16}/></span><span><strong>Conversa atual</strong><small>{sessionId}</small></span><span class="session-active-dot"></span></button><div class="chat-sidebar-info"><span class="chat-info-icon"><Sparkles size={16}/></span><strong>Sua parceira financeira</strong><p>Pergunte sobre seus lançamentos ou tire dúvidas sobre como usar a Finora.</p><div class="privacy-note"><span></span> Seus dados são privados e protegidos.</div></div></aside>
  <div class="chat-conversation"><header class="chat-header"><div class="bot-avatar"><Bot size={19}/><i></i></div><div><strong>Finora IA</strong><span><i></i> Assistente financeiro</span></div><div class="chat-header-context"><span>{user?.nome ?? 'Perfil não selecionado'}</span><small>Pessoa {user?.tipo ?? '—'}</small></div></header>
    <div class="chat-messages" bind:this={scrollEl}>
      {#if loading}<div class="chat-loading"><span class="typing-indicator"><i></i><i></i><i></i></span>Carregando conversa...</div>
      {:else if messages.length === 0}<div class="chat-welcome"><span class="welcome-sparkle"><Sparkles size={20}/></span><p class="eyebrow">SEU ASSISTENTE FINANCEIRO</p><h1>Olá! Vamos conversar<br/>sobre suas finanças?</h1><p>Posso ajudar com suas contas, explicar como a Finora funciona<br/>ou encontrar maneiras de organizar seu dinheiro.</p><div class="suggestions-title">PARA COMEÇAR, EXPERIMENTE</div><div class="suggestion-grid">{#each suggestions as suggestion}<button class="suggestion-card" onclick={() => submit(suggestion.text)}><span class:manual-suggestion={suggestion.kind === 'MANUAL'} class="suggestion-icon">{suggestion.icon}</span><span>{suggestion.text}</span><ArrowUp size={14}/></button>{/each}</div></div>
      {:else}<div class="message-history">{#each messages as message}<div class:own-message={message.papel === 'USUARIO'} class="message-row"><span class:bot-message-avatar={message.papel === 'BOT'} class:own-message-avatar={message.papel === 'USUARIO'} class="message-avatar">{#if message.papel === 'BOT'}<Bot size={15}/>{:else}<UserRound size={15}/>{/if}</span><div class="message-content"><div class="message-meta"><strong>{message.papel === 'BOT' ? 'Finora' : 'Você'}</strong>{#if message.criadoEm}<span>{fullDateBR(message.criadoEm)}</span>{/if}{#if message.papel === 'BOT' && message.origem}<span class:origin-data={message.origem === 'DADOS'} class="origin-badge">{message.origem === 'DADOS' ? 'Consulta financeira' : 'Guia Finora'}</span>{/if}</div><div class="message-bubble">{message.conteudo}</div>{#if message.papel === 'BOT'}<button class="copy-message" aria-label="Copiar resposta" onclick={() => copyText(message)}>{#if copiedId === message.id}<Check size={13}/> Copiado{:else}<Copy size={13}/> Copiar resposta{/if}</button>{/if}</div></div>{/each}</div>{/if}
      {#if sending}<div class="message-row bot-typing"><span class="message-avatar bot-message-avatar"><Bot size={15}/></span><div class="typing-bubble"><span class="typing-indicator"><i></i><i></i><i></i></span>Consultando suas informações...</div></div>{/if}
    </div>
    <div class="chat-composer-wrap">
      {#if file}<div class="composer-attachment"><span class="attach-chip"><Paperclip size={13}/> {file.name}<button type="button" aria-label="Remover arquivo" onclick={removeFile}><X size={13}/></button></span></div>{/if}
      {#if fileError}<div class="composer-error">{fileError}</div>{/if}
      <div class="chat-composer">
        <input bind:this={fileInput} class="visually-hidden" type="file" accept="image/*,application/pdf" aria-label="Anexar foto ou PDF" onchange={onFileChange}/>
        <button class="attach-button" type="button" aria-label="Anexar foto ou PDF" title="Anexar foto ou PDF" disabled={sending} onclick={() => fileInput?.click()}><Paperclip size={17}/></button>
        <textarea aria-label="Digite sua mensagem" bind:value={draft} onkeydown={keydown} placeholder="Pergunte qualquer coisa sobre suas finanças..." rows="1"></textarea>
        <button class="send-button" aria-label="Enviar mensagem" disabled={(!draft.trim() && !file) || sending} onclick={() => submit()}><ArrowUp size={17}/></button>
      </div>
      <div class="composer-footer"><span><span class="privacy-lock">⌑</span> Anexe fotos ou PDFs · respostas sobre seus dados são privadas</span><span>Enter para enviar · Shift + Enter para quebrar linha</span></div>
    </div>
  </div>
</section>
