package br.edu.ifmg.bichin.visao.gui;

import br.edu.ifmg.bichin.controller.ClienteController;
import br.edu.ifmg.bichin.model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Aba de clientes: lista, altera e apaga (o cliente é criado junto com o pet)
public class GuiCliente extends JPanel {
    private ClienteController controller;
    private DefaultTableModel modeloTabela;  //guarda as linhas
    private JTable tabela;

 //JTable é a tabela
// JPanel é o painel

    public GuiCliente(ClienteController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));

        // Tabela não editável diretamente: as alterações passam pelo botão Alterar
        modeloTabela = new DefaultTableModel(new String[]{"ID", "Nome", "Telefone"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnApagar = new JButton("Apagar");
        botoes.add(btnAtualizar);
        botoes.add(btnAlterar);
        botoes.add(btnApagar);
        add(botoes, BorderLayout.SOUTH);

        btnAtualizar.addActionListener(e -> atualizar());
        btnAlterar.addActionListener(e -> alterar());
        btnApagar.addActionListener(e -> apagar());

        atualizar();
    }

    // Recarrega a tabela com os dados atuais do controller 
   // atualizar() limpa e recarrega a tabela a partir de controller.listar().
    public void atualizar() {
        modeloTabela.setRowCount(0);
        ArrayList<Cliente> clientes = controller.listar();
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            modeloTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getTelefone()});
        }
    }

    // Devolve o ID da linha selecionada, ou -1 se não houver seleção
    private int idSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return (int) modeloTabela.getValueAt(linha, 0);
    }

    private void alterar() {
        int id = idSelecionado();
        if (id < 0) {
            return;
        }
        Cliente c = controller.buscar(id);

        JTextField campoNome = new JTextField(c.getNome(), 20);
        JTextField campoTelefone = new JTextField(c.getTelefone(), 20);
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Telefone (dd) ddddd-dddd:"));
        formulario.add(campoTelefone);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                "Alterar cliente " + id, JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText().trim();

        // Mesmas validações da linha de comando
        if (nome.isEmpty()) {
            mostrarErro("O nome não pode ficar vazio!");
            return;
        }
        if (!telefone.matches("\\(\\d{2}\\) \\d{5}-\\d{4}")) {
            mostrarErro("Telefone inválido! Use o formato (dd) ddddd-dddd");
            return;
        }

        c.setNome(nome);
        c.setTelefone(telefone);
        if (controller.alterar(id, c)) {
            atualizar();
        } else {
            mostrarErro("Não foi possível alterar o cliente!");
        }
    }

    private void apagar() {
        int id = idSelecionado();
        if (id < 0) {
            return;
        }
        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja mesmo excluir o cliente " + id + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (opcao != JOptionPane.YES_OPTION) {
            return;
        }

        // O controller recusa a exclusão se o cliente ainda tem pets
        if (controller.remover(id)) {
            atualizar();
        } else {
            mostrarErro("Não foi possível excluir: o cliente ainda possui pets!");
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
