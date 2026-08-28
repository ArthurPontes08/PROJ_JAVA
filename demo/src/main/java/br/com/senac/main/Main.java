package br.com.senac.main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.senac.repository.ProdutoRepository;
import br.com.senac.services.ProdutoService;
import br.com.senac.view.ProdutoViewAlunos;

public class Main {

    public static void main(String[] args) {
        configurarAparencia();

        ProdutoRepository repository = new ProdutoRepository();
        ProdutoService service = new ProdutoService(repository);

        SwingUtilities.invokeLater(() -> {
            ProdutoViewAlunos view = new ProdutoViewAlunos(service);
            view.setVisible(true);
        });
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