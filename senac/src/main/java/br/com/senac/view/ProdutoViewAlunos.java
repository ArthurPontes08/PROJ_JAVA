package br.com.senac.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import br.com.senac.model.Categoria;
import br.com.senac.model.Produto;
import br.com.senac.repository.CategoriaRepository;
import br.com.senac.service.ProdutoService;

public class ProdutoViewAlunos extends JFrame {
    private final ProdutoService service;
    private final CategoriaRepository categoriaRepository;

    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoDescricao = new JTextField(20);
    private final JTextField campoPreco = new JTextField(10);
    private final JTextField campoEstoque = new JTextField(10);
    private final JComboBox<Categoria> campoCategoria = new JComboBox<>();

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
        new Object[] {"ID", "Nome", "Categoria", "Preço", "Estoque"},
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelaProdutos = new JTable(modeloTabela);
    private Integer produtoIdSelecionado;

    public ProdutoViewAlunos(
        ProdutoService service,
        CategoriaRepository categoriaRepository
    ) {
        this.service = service;
        this.categoriaRepository = categoriaRepository;

        configurarJanela();
        montarTela();
        configurarEventos();
        carregarCategorias();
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

        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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
        painel.setBorder(BorderFactory.createTitledBorder("Dados do produto"));

        GridBagConstraints posicao = new GridBagConstraints();
        posicao.insets = new Insets(5, 5, 5, 5);
        posicao.anchor = GridBagConstraints.WEST;

        adicionarCampo(painel, posicao, 0, "Nome:", campoNome);
        adicionarCampo(painel, posicao, 1, "Descrição:", campoDescricao);
        adicionarCampo(painel, posicao, 2, "Preço:", campoPreco);
        adicionarCampo(painel, posicao, 3, "Estoque:", campoEstoque);
        adicionarCampo(painel, posicao, 4, "Categoria:", campoCategoria);

        return painel;
    }

    private void adicionarCampo(
        JPanel painel,
        GridBagConstraints posicao,
        int linha,
        String rotulo,
        Component campo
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
        JButton botaoNovaCategoria = new JButton("Nova categoria");

        botaoCadastrar.addActionListener(e -> cadastrarProduto());
        botaoAtualizar.addActionListener(e -> atualizarProduto());
        botaoRemover.addActionListener(e -> removerProduto());
        botaoVenda.addActionListener(e -> registrarVenda());
        botaoDesconto.addActionListener(e -> aplicarDesconto());
        botaoReposicao.addActionListener(e -> reporEstoque());
        botaoLimpar.addActionListener(e -> limparFormulario());
        botaoNovaCategoria.addActionListener(e -> cadastrarCategoria());

        painel.add(botaoCadastrar);
        painel.add(botaoAtualizar);
        painel.add(botaoRemover);
        painel.add(botaoVenda);
        painel.add(botaoDesconto);
        painel.add(botaoReposicao);
        painel.add(botaoLimpar);
        painel.add(botaoNovaCategoria);
        return painel;
    }

    private void configurarEventos() {
        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });
    }

    private void cadastrarCategoria() {
        String nome = JOptionPane.showInputDialog(
            this,
            "Informe o nome da categoria:"
        );
        if (nome == null || nome.isBlank()) {
            return;
        }

        try {
            Categoria categoria = new Categoria(nome.trim());
            categoriaRepository.salvar(categoria);
            carregarCategorias();
            campoCategoria.setSelectedItem(categoria);
            mostrarMensagem("Categoria cadastrada com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void carregarCategorias() {
        campoCategoria.removeAllItems();
        categoriaRepository.listarTodas().forEach(campoCategoria::addItem);
    }

    private void cadastrarProduto() {
        try {
            service.cadastrar(criarProdutoComCampos());
            carregarProdutos();
            limparFormulario();
            mostrarMensagem("Produto cadastrado com sucesso!");
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void carregarProdutos() {
        modeloTabela.setRowCount(0);
        service.listarTodos().forEach(produto -> modeloTabela.addRow(
            new Object[] {
                produto.getId(),
                produto.getNome(),
                produto.getCategoria(),
                produto.getPreco(),
                produto.getEstoque()
            }
        ));
    }

    private Produto criarProdutoComCampos() {
        return new Produto(
            campoNome.getText(),
            campoDescricao.getText(),
            lerPreco(),
            lerEstoque(),
            (Categoria) campoCategoria.getSelectedItem()
        );
    }

    private void preencherFormulario() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha == -1) {
            return;
        }

        produtoIdSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
        preencherFormularioPorId(produtoIdSelecionado);
    }

    private void preencherFormularioPorId(Integer produtoId) {
        Produto produto = service.buscarporId(produtoId);
        campoNome.setText(produto.getNome());
        campoDescricao.setText(produto.getDescricao());
        campoPreco.setText(String.valueOf(produto.getPreco()));
        campoEstoque.setText(String.valueOf(produto.getEstoque()));
        campoCategoria.setSelectedItem(produto.getCategoria());
    }

    private void atualizarProduto() {
        try {
            validarProdutoSelecionado();
            Produto produto = service.buscarporId(produtoIdSelecionado);
            produto.setNome(campoNome.getText());
            produto.setDescricao(campoDescricao.getText());
            produto.setPreco(lerPreco());
            produto.setEstoque(lerEstoque());
            produto.setCategoria((Categoria) campoCategoria.getSelectedItem());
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
            int quantidade = solicitarNumeroInteiro(
                "Informe a quantidade vendida:"
            );
            service.registrarVenda(produtoIdSelecionado, quantidade);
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
            int quantidade = solicitarNumeroInteiro(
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
        campoCategoria.setSelectedItem(null);
        tabelaProdutos.clearSelection();
        campoNome.requestFocus();
    }

    private void validarProdutoSelecionado() {
        if (produtoIdSelecionado == null) {
            throw new IllegalStateException("Selecione um produto na tabela");
        }
    }

    private double lerPreco() {
        try {
            return Double.parseDouble(campoPreco.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Preço inválido");
        }
    }

    private int lerEstoque() {
        try {
            return Integer.parseInt(campoEstoque.getText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Estoque inválido");
        }
    }

    private int solicitarNumeroInteiro(String mensagem) {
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
