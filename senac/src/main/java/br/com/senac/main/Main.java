package br.com.senac.main;

import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.senac.model.Produto;
import br.com.senac.repository.CategoriaRepository;
import br.com.senac.repository.ProdutoRepository;
import br.com.senac.service.ProdutoService;
import br.com.senac.view.ProdutoViewAlunos;

public class Main {

    public static void main(String[] args) {
        configurarAparencia();

        ProdutoRepository repository = new ProdutoRepository();
        ProdutoService service = new ProdutoService(repository);
        CategoriaRepository categoriaRepository = new CategoriaRepository();

        SwingUtilities.invokeLater(() -> {
            ProdutoViewAlunos view = new ProdutoViewAlunos(service, categoriaRepository);
            view.setVisible(true);
        });

        System.out.println("Listando produtos paginados (página 1, tamanho 10):");
        service.listarPaginado(1, 10);

        Long categoriaId = 1L;
        List<Produto> produtos = repository.buscarPorCategoria(categoriaId);
            
        for (Produto p : produtos) {
            System.out.println(p.getNome());
}
    }

    private static void configurarAparencia() {
        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.out.println(
                "Não foi possível aplicar o tema do sistema."
            );
        }
    }

    
    

    

    

    
}