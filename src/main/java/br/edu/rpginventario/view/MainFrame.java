package br.edu.rpginventario.view;

import br.edu.rpginventario.model.Item;
import br.edu.rpginventario.service.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainFrame extends JFrame {
    private final InventarioService service;
    private final JTextField nomeField = new JTextField();
    private final JComboBox<String> categoriaBox = new JComboBox<>(
            new String[]{"Arma", "Armadura", "Poção", "Acessório", "Material", "Outro"});
    private final JComboBox<String> raridadeBox = new JComboBox<>(
            new String[]{"Comum", "Incomum", "Raro", "Épico", "Lendário"});
    private final JSpinner quantidadeSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JFormattedTextField valorField = new JFormattedTextField(
            java.text.NumberFormat.getNumberInstance(new Locale("pt", "BR")));
    private final JTextArea descricaoArea = new JTextArea(3, 20);
    private final JTextField pesquisaField = new JTextField();
    private final JComboBox<String> filtroCategoria = new JComboBox<>(
            new String[]{"Todas", "Arma", "Armadura", "Poção", "Acessório", "Material", "Outro"});
    private final JComboBox<String> filtroRaridade = new JComboBox<>(
            new String[]{"Todas", "Comum", "Incomum", "Raro", "Épico", "Lendário"});
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Categoria", "Raridade", "Qtd.", "Valor"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(tableModel);
    private String itemSelecionadoId;

    public MainFrame(InventarioService service) {
        this.service = service;
        setTitle("RPG Inventário | Gerenciador de Itens");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1120, 740);
        setLocationRelativeTo(null);
        setContentPane(criarConteudo());
        configurarTabela();
        atualizarTabela();
    }

    private JPanel criarConteudo() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(new Color(242, 245, 250));
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titulo = new JLabel("RPG INVENTÁRIO");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(31, 45, 68));
        JLabel subtitulo = new JLabel("Gerencie equipamentos, consumíveis e tesouros da sua aventura");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(105, 116, 134));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);
        header.add(textos, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(16, 16));
        centro.setOpaque(false);
        centro.add(criarFormulario(), BorderLayout.WEST);
        centro.add(criarLista(), BorderLayout.CENTER);
        root.add(centro, BorderLayout.CENTER);

        JLabel rodape = new JLabel("Os dados são salvos automaticamente em data/itens.csv");
        rodape.setForeground(new Color(105, 116, 134));
        rodape.setFont(new Font("SansSerif", Font.PLAIN, 11));
        root.add(rodape, BorderLayout.SOUTH);
        return root;
    }

    private JPanel criarFormulario() {
        JPanel card = cardPanel();
        card.setPreferredSize(new Dimension(310, 0));
        card.setLayout(new BorderLayout(0, 12));

        JLabel titulo = new JLabel("Detalhes do item");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        titulo.setForeground(new Color(31, 45, 68));
        card.add(titulo, BorderLayout.NORTH);

        JPanel campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        adicionarCampo(campos, "Nome do item", nomeField);
        adicionarCampo(campos, "Categoria", categoriaBox);
        adicionarCampo(campos, "Raridade", raridadeBox);
        adicionarCampo(campos, "Quantidade", quantidadeSpinner);
        valorField.setValue(0.0);
        adicionarCampo(campos, "Valor (moedas)", valorField);
        descricaoArea.setLineWrap(true);
        descricaoArea.setWrapStyleWord(true);
        descricaoArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane descScroll = new JScrollPane(descricaoArea);
        descScroll.setPreferredSize(new Dimension(250, 75));
        adicionarCampo(campos, "Descrição", descScroll);
        card.add(campos, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new GridLayout(3, 1, 0, 8));
        botoes.setOpaque(false);
        JButton salvar = botao("Cadastrar item", new Color(48, 105, 180));
        JButton editar = botao("Salvar alterações", new Color(55, 130, 105));
        JButton limpar = botao("Limpar formulário", new Color(105, 116, 134));
        salvar.addActionListener(e -> cadastrar());
        editar.addActionListener(e -> editar());
        limpar.addActionListener(e -> limparFormulario());
        botoes.add(salvar);
        botoes.add(editar);
        botoes.add(limpar);
        card.add(botoes, BorderLayout.SOUTH);
        return card;
    }

    private JPanel criarLista() {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setOpaque(false);
        JLabel titulo = new JLabel("Itens cadastrados");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        titulo.setForeground(new Color(31, 45, 68));
        topo.add(titulo, BorderLayout.NORTH);

        JPanel filtros = new JPanel(new GridLayout(2, 2, 8, 7));
        filtros.setOpaque(false);
        pesquisaField.setToolTipText("Pesquisar por nome ou descrição");
        pesquisaField.putClientProperty("JTextField.placeholderText", "Pesquisar item...");
        filtros.add(pesquisaField);
        filtros.add(filtroCategoria);
        filtros.add(new JLabel("Raridade:"));
        filtros.add(filtroRaridade);
        topo.add(filtros, BorderLayout.CENTER);
        JButton pesquisar = botao("Filtrar", new Color(48, 105, 180));
        pesquisar.addActionListener(e -> atualizarTabela());
        JPanel acaoPesquisa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acaoPesquisa.setOpaque(false);
        acaoPesquisa.add(pesquisar);
        topo.add(acaoPesquisa, BorderLayout.SOUTH);
        card.add(topo, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 231, 239)));
        card.add(scroll, BorderLayout.CENTER);

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        inferior.setOpaque(false);
        JButton excluir = botao("Excluir selecionado", new Color(176, 69, 72));
        JButton atualizar = botao("Atualizar lista", new Color(105, 116, 134));
        excluir.addActionListener(e -> excluir());
        atualizar.addActionListener(e -> atualizarTabela());
        inferior.add(atualizar);
        inferior.add(excluir);
        card.add(inferior, BorderLayout.SOUTH);
        return card;
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 231, 239)),
                new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    private void adicionarCampo(JPanel parent, String rotulo, JComponent campo) {
        JLabel label = new JLabel(rotulo);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(73, 85, 105));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, campo instanceof JScrollPane ? 85 : 34));
        campo.setPreferredSize(new Dimension(250, campo instanceof JScrollPane ? 75 : 34));
        parent.add(label);
        parent.add(Box.createVerticalStrut(5));
        parent.add(campo);
        parent.add(Box.createVerticalStrut(12));
    }

    private JButton botao(String texto, Color cor) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(cor);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void configurarTabela() {
        tabela.setRowHeight(30);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(235, 240, 247));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setMinWidth(0);
        tabela.getColumnModel().getColumn(0).setMaxWidth(0);
        tabela.getColumnModel().getColumn(0).setWidth(0);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) carregarSelecionado();
        });
    }

    private void cadastrar() {
        try {
            Dados d = lerFormulario();
            service.adicionar(d.nome, d.categoria, d.raridade, d.quantidade, d.valor, d.descricao);
            atualizarTabela();
            limparFormulario();
            JOptionPane.showMessageDialog(this, "Item cadastrado com sucesso!", "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            mostrarErro(ex);
        }
    }

    private void editar() {
        if (itemSelecionadoId == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela para editar.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Dados d = lerFormulario();
            service.atualizar(itemSelecionadoId, d.nome, d.categoria, d.raridade,
                    d.quantidade, d.valor, d.descricao);
            atualizarTabela();
            limparFormulario();
            JOptionPane.showMessageDialog(this, "Item atualizado com sucesso!", "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            mostrarErro(ex);
        }
    }

    private void excluir() {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        String nome = tableModel.getValueAt(row, 1).toString();
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir \"" + nome + "\"?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (resposta == JOptionPane.YES_OPTION) {
            try {
                service.excluir(id);
                atualizarTabela();
                limparFormulario();
            } catch (RuntimeException ex) {
                mostrarErro(ex);
            }
        }
    }

    private Dados lerFormulario() {
        String nome = nomeField.getText();
        String categoria = (String) categoriaBox.getSelectedItem();
        String raridade = (String) raridadeBox.getSelectedItem();
        int quantidade = (Integer) quantidadeSpinner.getValue();
        String valorTexto = valorField.getText().trim();
        double valor;
        try {
            valor = valorTexto.isEmpty() ? 0.0
                    : NumberFormat.getNumberInstance(new Locale("pt", "BR")).parse(valorTexto).doubleValue();
        } catch (Exception e) {
            throw new IllegalArgumentException("Informe um valor numérico válido.");
        }
        return new Dados(nome, categoria, raridade, quantidade, valor, descricaoArea.getText());
    }

    private void carregarSelecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) return;
        itemSelecionadoId = tableModel.getValueAt(row, 0).toString();
        service.buscarPorId(itemSelecionadoId).ifPresent(item -> {
            nomeField.setText(item.getNome());
            categoriaBox.setSelectedItem(item.getCategoria());
            raridadeBox.setSelectedItem(item.getRaridade());
            quantidadeSpinner.setValue(item.getQuantidade());
            valorField.setValue(item.getValor());
            descricaoArea.setText(item.getDescricao());
        });
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);
        String termo = pesquisaField.getText().trim().toLowerCase(Locale.ROOT);
        String categoria = (String) filtroCategoria.getSelectedItem();
        String raridade = (String) filtroRaridade.getSelectedItem();
        List<Item> itens = service.listar();
        for (Item item : itens) {
            boolean correspondeTexto = termo.isEmpty()
                    || item.getNome().toLowerCase(Locale.ROOT).contains(termo)
                    || item.getDescricao().toLowerCase(Locale.ROOT).contains(termo);
            boolean correspondeCategoria = "Todas".equals(categoria) || item.getCategoria().equals(categoria);
            boolean correspondeRaridade = "Todas".equals(raridade) || item.getRaridade().equals(raridade);
            if (correspondeTexto && correspondeCategoria && correspondeRaridade) {
                tableModel.addRow(new Object[]{item.getId(), item.getNome(), item.getCategoria(),
                        item.getRaridade(), item.getQuantidade(),
                        String.format(new Locale("pt", "BR"), "%.2f", item.getValor())});
            }
        }
    }

    private void limparFormulario() {
        itemSelecionadoId = null;
        tabela.clearSelection();
        nomeField.setText("");
        categoriaBox.setSelectedIndex(0);
        raridadeBox.setSelectedIndex(0);
        quantidadeSpinner.setValue(1);
        valorField.setValue(0.0);
        descricaoArea.setText("");
    }

    private void mostrarErro(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível concluir",
                JOptionPane.ERROR_MESSAGE);
    }

    private record Dados(String nome, String categoria, String raridade,
                         int quantidade, double valor, String descricao) {}
}
