package br.com.senac.service;

import java.util.List;

import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import br.com.senac.util.ValidadorUtil;

public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository){
        this.repository = repository;
    }

    public Produto cadastrar(Produto produto) {
        ValidadorUtil.validar(produto);
        
        repository.salvar(produto);
        return produto; // Retorna o produto após ser salvo com sucesso
    }

    public Produto buscarporId(Integer id) {
        validarId(id);
        Produto produto = repository.buscarPorId(id);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        return produto;
    }

    public List<Produto> listarTodos() {
        return repository.listarTodos();
    }

    public List<Produto> listarPaginado(int pagina, int tamanhoPagina) {
        return repository.listarPaginado(pagina, tamanhoPagina);
    }

    public void atualizar(Produto produto) {
        ValidadorUtil.validar(produto);

        validarExistencia(produto.getId());
        repository.atualizar(produto);
    }

    public Produto atualizarPreco(Integer id, double novoPreco) {
        Produto produto = buscarporId(id);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }

        produto.setPreco(novoPreco);
        atualizar(produto);
        return produto;
    }

    public void remover(Integer id) {
        validarId(id);
        validarExistencia(id);
        repository.remover(id);
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Id deve ser maior que zero");
        }
    }

    private void validarExistencia(Integer id) {
        if (repository.buscarPorId(id) == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
    }

    public void registrarVenda(Integer id, int quantidade) {
        Produto produto = buscarporId(id);

        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "Quantidade deve ser maior que zero"
            );
        }
        if (produto.getEstoque() < quantidade) {
            throw new IllegalStateException(
                "valor em estoque invalida"
            );
        }

        produto.setEstoque(produto.getEstoque() - quantidade);
        repository.atualizar(produto);
    }

    public void aplicarDesconto(Integer id, double percentual) {
        Produto produto = buscarporId(id);

        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        if (percentual < 0 || percentual > 100) {
            throw new IllegalArgumentException(
                "Percentual deve estar entre 0 e 100"
            );
        }

        double fatorDesconto = 1 - (percentual / 100);
        produto.setPreco(produto.getPreco() * fatorDesconto);
        repository.atualizar(produto);
    }

    public void reporEstoque(Integer id, int quantidade) {
        Produto produto = buscarporId(id);

        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "Quantidade deve ser maior que zero"
            );
        }

        produto.setEstoque(produto.getEstoque() + quantidade);
        repository.atualizar(produto);
    }

    public Produto criarProdutoExemplo() {
        return new Produto(
            "Teclado", "Teclado mecânico", 199.90, 10
        );
    }
}