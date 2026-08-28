package br.com.senac.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import br.com.senac.model.Produto;
import br.com.senac.services.ProdutoService;

public class ProdutoViewAlunos extends JFrame {

    private final ProdutoService service;

    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoDescricao = new JTextField(20);
    private final JTextField campoPreco = new JTextField(10);
    private final JTextField campoEstoque = new JTextField(10);

    private final DefaultTableModel modeloTabela =
        new DefaultTableModel(
            new Object[] {"ID", "Nome", "Preço", "Estoque"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    private final JTable tabelaProdutos = new JTable(modeloTabela);
    private Long produtoIdSelecionado;

    public ProdutoViewAlunos(ProdutoService service) {
        this.service = service;

        configurarJanela();
        montarTela();
        configurarEventos();
        carregarProdutos();
    }

    private void configurarJanela() {
        setTitle("Gerenciamento de Produtos");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void montarTela() {
        JPanel formulario = criarFormulario();
        JPanel botoes = criarBotoes();

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        tabelaProdutos.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        tabelaProdutos.setRowHeight(25);

        JScrollPane rolagem = new JScrollPane(tabelaProdutos);
        rolagem.setBorder(
            BorderFactory.createTitledBorder("Produtos cadastrados")
        );

        setLayout(new BorderLayout(10, 10));
        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(
            BorderFactory.createTitledBorder("Dados do produto")
        );

        GridBagConstraints posicao = new GridBagConstraints();
        posicao.insets = new Insets(5, 5, 5, 5);
        posicao.anchor = GridBagConstraints.WEST;

        adicionarCampo(painel, posicao, 0, "Nome:", campoNome);
        adicionarCampo(
            painel,
            posicao,
            1,
            "Descrição:",
            campoDescricao
        );
        adicionarCampo(painel, posicao, 2, "Preço:", campoPreco);
        adicionarCampo(painel, posicao, 3, "Estoque:", campoEstoque);

        return painel;
    }

    private void adicionarCampo(
        JPanel painel,
        GridBagConstraints posicao,
        int linha,
        String rotulo,
        JTextField campo
    ) {
        posicao.gridx = 0;
        posicao.gridy = linha;
        painel.add(new JLabel(rotulo), posicao);

        posicao.gridx = 1;
        posicao.fill = GridBagConstraints.HORIZONTAL;
        posicao.weightx = 1;
        painel.add(campo, posicao);

        posicao.fill = GridBagConstraints.NONE;
        posicao.weightx = 0;
    }

    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton botaoCadastrar = new JButton("Cadastrar");
        JButton botaoAtualizar = new JButton("Atualizar");
        JButton botaoRemover = new JButton("Remover");
        JButton botaoVenda = new JButton("Registrar venda");
        JButton botaoDesconto = new JButton("Aplicar desconto");
        JButton botaoReposicao = new JButton("Repor estoque");
        JButton botaoLimpar = new JButton("Limpar");

        botaoCadastrar.addActionListener(e -> cadastrarProduto());
        botaoAtualizar.addActionListener(e -> atualizarProduto());
        botaoRemover.addActionListener(e -> removerProduto());
        botaoVenda.addActionListener(e -> registrarVenda());
        botaoDesconto.addActionListener(e -> aplicarDesconto());
        botaoReposicao.addActionListener(e -> reporEstoque());
        botaoLimpar.addActionListener(e -> limparFormulario());

        painel.add(botaoCadastrar);
        painel.add(botaoAtualizar);
        painel.add(botaoRemover);
        painel.add(botaoVenda);
        painel.add(botaoDesconto);
        painel.add(botaoReposicao);
        painel.add(botaoLimpar);

        return painel;
    }

    private void configurarEventos() {
        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });
    }

    private void cadastrarProduto() {
        try {
            Produto produto = new Produto();
            produto.setNome(campoNome.getText());
            produto.setDescricao(campoDescricao.getText());
            produto.setPreco(lerPreco());     
            produto.setEstoque(lerEstoque());

            service.cadastrar(produto);



            carregarProdutos();
            limparFormulario();
            mostrarMensagem("Produto cadastrado com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

   
    private void carregarProdutos() {

        modeloTabela.setRowCount(0);

        List<Produto> produtos = service.listarTodos();

        produtos.forEach(produto -> {
            modeloTabela.addRow(new Object[] {
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getEstoque()
            });
        });

    }

    private void preencherFormulario() {
        int linha = tabelaProdutos.getSelectedRow();

        if (linha == -1) {
            return;
        }

        produtoIdSelecionado = (Long) modeloTabela.getValueAt(linha,0);

        preencherFormularioPorId(produtoIdSelecionado);
    }

    private void preencherFormularioPorId(long produtoId) {
        Produto produto = service.buscarPorId(produtoId);

        campoNome.setText(produto.getNome());
        campoDescricao.setText(produto.getDescricao());
        campoPreco.setText(String.valueOf(produto.getPreco()));
        campoEstoque.setText(
            String.valueOf(produto.getEstoque())
        );
    }


    private void atualizarProduto() {
        try {
            validarProdutoSelecionado();

            Produto  produto = service.buscarPorId(produtoIdSelecionado);

            produto.setNome(campoNome.getText());
            produto.setDescricao(campoDescricao.getText());
            produto.setPreco(lerPreco());
            produto.setEstoque(lerEstoque());

            service.atualizar(produto);

            carregarProdutos();
            limparFormulario();
            mostrarMensagem("Produto atualizado com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }


    private void removerProduto() {
        try {
            validarProdutoSelecionado();

            int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover este produto?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION
            );

            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }

            service.remover(produtoIdSelecionado);

        

            carregarProdutos();
            limparFormulario();
            mostrarMensagem("Produto removido com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void registrarVenda() {
        try {
            validarProdutoSelecionado();



            Integer quantidade = solicitarNumeroInteiro(
                "Informe a quantidade vendida:"
            );

            service.registrarVenda(produtoIdSelecionado,quantidade );

            carregarProdutos();
            preencherFormularioPorId(produtoIdSelecionado);
            mostrarMensagem("Venda registrada com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void aplicarDesconto() {
        try {
            validarProdutoSelecionado();

            double percentual = solicitarNumeroDecimal(
                "Informe o percentual de desconto:"
            );

            service.aplicarDesconto(produtoIdSelecionado, percentual);

          

            carregarProdutos();
            mostrarMensagem("Desconto aplicado com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

   
    private void reporEstoque() {
        try {
            validarProdutoSelecionado();

            Integer quantidade = solicitarNumeroInteiro(
                "Informe a quantidade da reposição:"
            );

            service.reporEstoque(produtoIdSelecionado, quantidade);

            carregarProdutos();
            mostrarMensagem("Estoque atualizado com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void limparFormulario() {
        produtoIdSelecionado = null;
        campoNome.setText("");
        campoDescricao.setText("");
        campoPreco.setText("");
        campoEstoque.setText("");
        tabelaProdutos.clearSelection();
        campoNome.requestFocus();
    }

    private void validarProdutoSelecionado() {
        if (produtoIdSelecionado == null) {
            throw new IllegalStateException(
                "Selecione um produto na tabela"
            );
        }
    }

    private double lerPreco() {
        try {
            return Double.parseDouble(
                campoPreco.getText().replace(",", ".")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Preço inválido");
        }
    }

    private Integer lerEstoque() {
        try {
            return Integer.parseInt(campoEstoque.getText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Estoque inválido");
        }
    }

    private Integer solicitarNumeroInteiro(String mensagem) {
        String valor = JOptionPane.showInputDialog(this, mensagem);

        if (valor == null) {
            throw new IllegalArgumentException("Operação cancelada");
        }

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inválido");
        }
    }

    private double solicitarNumeroDecimal(String mensagem) {
        String valor = JOptionPane.showInputDialog(this, mensagem);

        if (valor == null) {
            throw new IllegalArgumentException("Operação cancelada");
        }

        try {
            return Double.parseDouble(valor.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inválido");
        }
    }

    private void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void mostrarErro(Exception e) {
        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );
    }
}