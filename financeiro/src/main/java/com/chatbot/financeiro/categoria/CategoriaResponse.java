package com.chatbot.financeiro.categoria;

public record CategoriaResponse(
    Integer id,
    Integer userId,
    String nome,
    TipoCategoria tipo) {

        public static CategoriaResponse fromEntity(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getUser().getId(),
                categoria.getNome(),
                categoria.getTipo()
        );
    }
    
}
