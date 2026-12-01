package com.chatbot.financeiro.chat;

import java.time.LocalDateTime;

public record MensagemChatResponse(
    Integer id,
    String sessaoId,
    RemetenteMensagem remetente,
    String conteudo,
    FonteResposta fonteResposta,
    LocalDateTime criadoEm) {

        public static MensagemChatResponse fromEntity(MensagemChat mensagem) {
        return new MensagemChatResponse(
                mensagem.getId(),
                mensagem.getSessaoId(),
                mensagem.getRemetente(),
                mensagem.getConteudo(),
                mensagem.getFonteResposta(),
                mensagem.getCriadoEm()
        );
    }
    
}
