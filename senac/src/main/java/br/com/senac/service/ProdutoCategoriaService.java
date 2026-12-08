package br.com.senac.service;

import br.com.senac.model.Categoria;
import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import br.com.senac.util.ValidadorUtil;

public class ProdutoCategoriaService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaService categoriaService;

    public ProdutoCategoriaService(
        ProdutoRepository produtoRepository,
        CategoriaService categoriaService
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaService = categoriaService;
    }

    public Produto cadastrar(Produto produto, Integer categoriaId) {
        ValidadorUtil.validar(produto);

        if (categoriaId != null) {
            Categoria categoria = categoriaService.buscarPorId(categoriaId);
            produto.setCategoria(categoria);
        } else {
            produto.setCategoria(null);
        }

        produtoRepository.salvar(produto);
        return produto;
    }

    public Produto atualizarCategoria(Integer produtoId, Integer categoriaId) {
        Produto produto = produtoRepository.buscarPorId(produtoId);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }

        if (categoriaId != null) {
            Categoria categoria = categoriaService.buscarPorId(categoriaId);
            produto.setCategoria(categoria);
        } else {
            produto.setCategoria(null);
        }

        produtoRepository.atualizar(produto);
        return produto;
    }
}