package br.com.senac.dto.req;

import br.com.senac.model.Produto;

public record ProdutoCadastroRequestDTO(
    String nome,
    String descricao,
    double preco,
    Integer quantidadeEstoque,
    Integer categoriaId
) {
    public Produto paraProduto() {
        return new Produto(nome, descricao, preco, quantidadeEstoque);
    }
}