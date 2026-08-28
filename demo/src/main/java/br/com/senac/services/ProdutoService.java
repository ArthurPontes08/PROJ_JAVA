package br.com.senac.services;
import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import java.util.List;

public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public Produto cadastrar(Produto produto) {
        validarProduto(produto);
        repository.salvar(produto);
        return produto ;
    }

    public List<Produto> listarTodos() {
        return repository.listarTodos();
    }

    public Produto buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    public void atualizar(Produto produto) {
        repository.atualizar(produto);
    }

    public void remover(long id) {
        repository.deletar(id);
    }

    public List<Produto> buscarPorNome(String termo) {
        return repository.buscarPorNome(termo);
    }

    public List<Produto> buscarPorFaixaDePreco(double min, double max) {
        return repository.buscarPorFaixaDePreco(min, max);
    }

    public void aplicarDesconto(long id, double percentual) {
        Produto produto = repository.buscarPorId(id);
        if (produto != null) {
            double novoPreco = produto.getPreco() - (produto.getPreco() * (percentual / 100.0));
            produto.setPreco(novoPreco);
            repository.atualizar(produto);
        }
    }

    public void registrarVenda(long id, int quantidade) {
        Produto produto = repository.buscarPorId(id);
        if (produto != null && produto.getEstoque() >= quantidade) {
            produto.setEstoque(produto.getEstoque() - quantidade);
            repository.atualizar(produto);
        }
    }

    public Long contarQuantidadeEstoque() {
        return repository.contarQuantidadeEstoq();
    }

    public Double calcularPrecoMedio() {
        return repository.calcularPrecoMedia();
    }

    public Double calcularSomaEstoque() {
        return repository.CalcularSomaEstoq();
    }

    public void validarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }

        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }

        if (produto.getPreco() < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }
    }

    public void reporEstoque(long id, int quantidade) {
        Produto produto = buscarPorId(id);
        produto.setEstoque(produto.getEstoque() + quantidade);
        atualizar(produto);
    }
}
