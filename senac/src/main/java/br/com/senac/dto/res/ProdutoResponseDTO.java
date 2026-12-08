package br.com.senac.dto.res;

import br.com.senac.model.Produto;

public record ProdutoResponseDTO(
    Integer id,
    String nome,
    String descricao,
    double preco,
    Integer quantidadeEstoque,
    CategoriaResponseDTO categoria
) {
    public static ProdutoResponseDTO deProduto(Produto produto) {
        return new ProdutoResponseDTO(
            produto.getId(),
            produto.getNome(),
            produto.getDescricao(),
            produto.getPreco(),
            produto.getEstoque(),
            produto.getCategoria() != null ? CategoriaResponseDTO.deCategoria(produto.getCategoria()) : null
        );
    }
}