package br.com.senac.main;

import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        ProdutoRepository repository = new ProdutoRepository();

        try {
            carregarDadosIniciais(repository);

            List<Produto> resultados = repository.buscarPorNome("teclado");
            System.out.println("\n--- Produtos Encontrados (Por Nome) ---");
            for (Produto p : resultados) {
                System.out.println("ID: " + p.getId() + " | Nome: " + p.getNome());
            }

            double precoMin = 50.0;
            double precoMax = 200.0;
            List<Produto> produtosNaFaixa = repository.buscarPorFaixaDePreco(precoMin, precoMax);

            System.out.println("\n--- Produtos Encontrados (Entre R$ " + precoMin + " e R$ " + precoMax + ") ---");
            for (Produto p : produtosNaFaixa) {
                System.out.println("ID: " + p.getId() + " | Nome: " + p.getNome() + " | Preço: R$ " + p.getPreco());
            }

            List<Produto> todosProdutos = repository.listarTodos();
            System.out.println("\n--- Todos os Produtos (Ordem Alfabética) ---");
            for (Produto p : todosProdutos) {
                System.out.println("ID: " + p.getId() + " | Nome: " + p.getNome() + " | Preço: R$ " + p.getPreco() + " | Estoque: " + p.getEstoque());
            }

            System.out.println("\n--- Estatísticas do Estoque ---");
            Long totalProdutos = repository.contarQuantidadeEstoq();
            System.out.println("Total de produtos cadastrados: " + totalProdutos);

            Double precoMedio = repository.calcularPrecoMedia();
            System.out.printf("Média de preço dos produtos: R$ %.2f\n", precoMedio);

            Double somaTotal = repository.CalcularSomaEstoq();
            System.out.printf("Valor total do estoque: R$ %.2f\n", somaTotal);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            repository.fechar();
        }
    }

    private static void carregarDadosIniciais(ProdutoRepository repository) {
        if (repository.contarQuantidadeEstoq() == 0) {
            System.out.println(">>> Banco de dados vazio. Cadastrando produtos iniciais...");

            Produto p1 = new Produto();
            p1.setNome("Teclado Mecânico");
            p1.setPreco(100.0);
            p1.setEstoque(10);

            Produto p2 = new Produto();
            p2.setNome("Mouse Gamer Ajustável");
            p2.setPreco(120.0);
            p2.setEstoque(15);

            Produto p3 = new Produto();
            p3.setNome("Monitor 24 Polegadas IPS");
            p3.setPreco(850.0);
            p3.setEstoque(5);

            Produto p4 = new Produto();
            p4.setNome("Cadeira ");
            p4.setPreco(650.0);
            p4.setEstoque(8);

            Produto p5 = new Produto();
            p5.setNome("Headset");
            p5.setPreco(180.0);
            p5.setEstoque(12);

            repository.salvar(p1);
            repository.salvar(p2);
            repository.salvar(p3);
            repository.salvar(p4);
            repository.salvar(p5);

            System.out.println(">>> Carga inicial concluída com sucesso!");
        } else {
            System.out.println(">>> Banco de dados já abastecido. Pulando carga inicial.");
        }
    }
}