package br.com.senac.dto.req;

import br.com.senac.model.Produto;

public record ProdutoRequestDTO(
    String nome,
    String descricao,
    double preco,
    Integer quantidadeEstoque
) {
    public Produto paraProduto() {
        return new Produto(nome, descricao, preco, quantidadeEstoque);
    }
}