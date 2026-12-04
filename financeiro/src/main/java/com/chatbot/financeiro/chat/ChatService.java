package com.chatbot.financeiro.chat;

import com.chatbot.financeiro.categoria.CategoriaService;
import com.chatbot.financeiro.exception.ErroIAException;
import com.chatbot.financeiro.lancamento.LancamentoService;
import com.chatbot.financeiro.user.User;
import com.chatbot.financeiro.user.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service 
public class ChatService {
    
    private final MensagemChatRepository mensagemChatRepository;
    private final UserService userService;
    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;
    private final ChatClient chatClient;

    @Value("classpath:manual-sistema.md")
    private Resource manualResource;

    private String conteudoManual = "";

    public ChatService(
            MensagemChatRepository mensagemChatRepository,
            UserService userService,
            LancamentoService lancamentoService,
            CategoriaService categoriaService,
            ChatClient.Builder chatClientBuilder
    ) {
        this.mensagemChatRepository = mensagemChatRepository;
        this.userService = userService;
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
        this.chatClient = chatClientBuilder.build();
    }

    @PostConstruct
    void carregarManual() {
        try {
            if (manualResource != null && manualResource.exists()) {
                this.conteudoManual = manualResource.getContentAsString(StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            this.conteudoManual = "Manual indisponível no momento.";
        }
    }

    public MensagemChatResponse enviarMensagem(Integer userId, String sessaoId, String conteudo) {
        User user = userService.buscarEntidadePorId(userId);

        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("O conteúdo da mensagem não pode estar vazio.");
        }

        String sessaoFinal = (sessaoId == null || sessaoId.isBlank())
                ? UUID.randomUUID().toString()
                : sessaoId;

        MensagemChat msgUsuario = new MensagemChat();
        msgUsuario.setUser(user);
        msgUsuario.setSessaoId(sessaoFinal);
        msgUsuario.setRemetente(RemetenteMensagem.USUARIO);
        msgUsuario.setConteudo(conteudo.trim());
        msgUsuario.setFonteResposta(FonteResposta.NENHUMA);
        mensagemChatRepository.save(msgUsuario);

        FinanceiroTools toolsDoUsuario = new FinanceiroTools(userId, lancamentoService, categoriaService);

        String systemPrompt = """
                Você é o assistente financeiro inteligente do sistema PF/PJ.
                Responda sempre em português de forma clara, objetiva e útil.
                Regras importantes:
                1. Quando a pergunta envolver valores, saldo, receitas, despesas, lançamentos ou categorias do usuário, USE as ferramentas disponíveis (elas já estão restritas ao usuário atual).
                2. Quando a pergunta envolver regras, funcionamento ou políticas do sistema, baseie-se no MANUAL DO SISTEMA abaixo.
                3. Nunca invente dados financeiros do usuário nem mencione outros usuários.
                4. Ao final da resposta, inclua em uma nova linha exatamente uma tag nesse formato:
                   [FONTE: DADOS] ou [FONTE: MANUAL] ou [FONTE: MISTO] ou [FONTE: REGRA]

                MANUAL DO SISTEMA:
                %s
                """.formatted(conteudoManual);

        String respostaBruta;
        try {
            respostaBruta = chatClient.prompt()
                    .system(systemPrompt)
                    .user(conteudo.trim())
                    .tools(toolsDoUsuario)
                    .call()
                    .content();
        } catch (RuntimeException e) {
            throw ErroIAException.traduzir(e);
        }

        FonteResposta fonte = extrairFonte(respostaBruta != null ? respostaBruta : "");
        String respostaLimpa = limparTagFonte(respostaBruta != null ? respostaBruta : "Não foi possível gerar resposta.");

        MensagemChat msgBot = new MensagemChat();
        msgBot.setUser(user);
        msgBot.setSessaoId(sessaoFinal);
        msgBot.setRemetente(RemetenteMensagem.BOT);
        msgBot.setConteudo(respostaLimpa);
        msgBot.setFonteResposta(fonte);

        return MensagemChatResponse.fromEntity(mensagemChatRepository.save(msgBot));
    }

    private FonteResposta extrairFonte(String texto) {
        String upper = texto.toUpperCase();
        if (upper.contains("[FONTE: MISTO]")) return FonteResposta.MISTO;
        if (upper.contains("[FONTE: DADOS]")) return FonteResposta.DADOS;
        if (upper.contains("[FONTE: MANUAL]")) return FonteResposta.MANUAL;
        if (upper.contains("[FONTE: REGRA]")) return FonteResposta.REGRA;
        return FonteResposta.REGRA;
    }

    private String limparTagFonte(String texto) {
        return texto.replaceAll("(?i)\\[FONTE:\\s*(DADOS|MANUAL|MISTO|REGRA)\\]", "").trim();
    }

    public List<MensagemChatResponse> buscarHistoricoSessao(Integer userId, String sessaoId) {
        userService.buscarEntidadePorId(userId);
        return mensagemChatRepository.findByUserIdAndSessaoIdOrderByCriadoEmAsc(userId, sessaoId)
                .stream()
                .map(MensagemChatResponse::fromEntity)
                .toList();
    }

    public List<MensagemChatResponse> listarPorUsuario(Integer userId) {
        userService.buscarEntidadePorId(userId);
        return mensagemChatRepository.findByUserIdOrderByCriadoEmDesc(userId)
                .stream()
                .map(MensagemChatResponse::fromEntity)
                .toList();
    }
}
