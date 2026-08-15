package br.com.senac.main;
import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        ProdutoRepository repository = new ProdutoRepository();

        try {
        
            Produto produto = new Produto();
            produto.setNome("Teclado Mecânico");
            produto.setPreco(100.0);
            produto.setEstoque(10);
            repository.salvar(produto);

            List<Produto> resultados = repository.buscarPorNome("teclado");

            System.out.println("--- Produtos Encontrados ---");
            for (Produto p : resultados) {
                System.out.println("ID: " + p.getId() + " | Nome: " + p.getNome());
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            repository.fechar();
        }
    }
}