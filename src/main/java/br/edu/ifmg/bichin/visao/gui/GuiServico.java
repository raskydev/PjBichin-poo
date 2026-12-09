package br.edu.ifmg.bichin.visao.gui;

import br.edu.ifmg.bichin.controller.ServicoController;
import br.edu.ifmg.bichin.model.Servico;
import br.edu.ifmg.bichin.model.ServicoExterno;
import br.edu.ifmg.bichin.model.ServicoInterno;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/*
    Aba de serviços da interface gráfica.
    Esta classe faz o mesmo papel da UiCmdServico (linha de comando): cada botão
    corresponde a uma opção do menu de serviços (adicionar, alterar, apagar,
    listar e buscar). Ela apenas recebe os dados do usuário e chama os métodos
    do controller. As regras de negócio e o acesso ao banco ficam nas outras camadas.
*/
public class GuiServico extends JPanel {

    // Controller recebido pelo construtor (injeção de dependência feita no Main)
    private ServicoController controller;

    // O modelo guarda os dados da tabela e o JTable exibe o conteúdo dele
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public GuiServico(ServicoController controller) {
        this.controller = controller;

        // BorderLayout divide o painel em regiões: tabela no centro e botões embaixo
        setLayout(new BorderLayout(8, 8));

        // Modelo da tabela com o nome das colunas e nenhuma linha inicial.
        // O método isCellEditable é sobrescrito para a tabela não ser editada
        // diretamente, já que a alteração é feita pelo botão "Alterar"
        String[] colunas = {"ID", "Descrição", "Tipo", "Valor-base", "CRMV", "Terceirizado", "Valor final"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);

        // Permite selecionar somente uma linha por vez
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // O JScrollPane adiciona a barra de rolagem à tabela
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Botões alinhados à esquerda, um para cada opção do menu da linha de comando
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoAlterar = new JButton("Alterar");
        JButton botaoApagar = new JButton("Apagar");
        JButton botaoListar = new JButton("Listar");
        JButton botaoBuscar = new JButton("Buscar");
        painelBotoes.add(botaoAdicionar);
        painelBotoes.add(botaoAlterar);
        painelBotoes.add(botaoApagar);
        painelBotoes.add(botaoListar);
        painelBotoes.add(botaoBuscar);
        add(painelBotoes, BorderLayout.SOUTH);

        // Cada botão chama o método correspondente quando é clicado.
        // A expressão "e -> ..." é a forma curta de escrever o ouvinte do clique
        botaoAdicionar.addActionListener(e -> adicionar());
        botaoAlterar.addActionListener(e -> alterar());
        botaoApagar.addActionListener(e -> apagar());
        botaoListar.addActionListener(e -> listar());
        botaoBuscar.addActionListener(e -> buscar());

        // Carrega os serviços do banco assim que a aba é criada
        listar();
    }

    // Limpa a tabela e preenche novamente com todos os serviços cadastrados
    private void listar() {
        modeloTabela.setRowCount(0);   // remove todas as linhas

        ArrayList<Servico> servicos = controller.listar();

        for (int i = 0; i < servicos.size(); i++) {
            Servico s = servicos.get(i);

            // Valores padrão: cada tipo de serviço preenche somente o que possui
            String tipo = "-";
            String crmv = "-";
            String terceirizado = "-";

            // O serviço pode ser interno ou externo. O instanceof verifica o tipo
            // real do objeto para acessar o dado que existe apenas nele
            if (s instanceof ServicoInterno interno) {
                tipo = "Interno";
                crmv = interno.getCrmv();
            } else if (s instanceof ServicoExterno externo) {
                tipo = "Externo";
                terceirizado = String.format("%.2f", externo.getValorTerceirizado());
            }

            // valorFinalDoServico() é polimórfico: cada classe calcula o seu valor
            Object[] linha = {
                    s.getId(),
                    s.getDescricao(),
                    tipo,
                    String.format("%.2f", s.getValor()),
                    crmv,
                    terceirizado,
                    String.format("%.2f", s.valorFinalDoServico())
            };
            modeloTabela.addRow(linha);
        }
    }

    private void adicionar() {
        // Campos do formulário
        JTextField campoId = new JTextField(10);
        JTextField campoDescricao = new JTextField(20);
        JTextField campoValor = new JTextField(10);
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"Interno", "Externo"});
        JTextField campoCrmv = new JTextField(15);
        JTextField campoTerceirizado = new JTextField(10);

        // O tipo inicial é "Interno", por isso o campo do terceirizado começa desabilitado
        campoTerceirizado.setEnabled(false);

        // Ao trocar o tipo, habilita apenas o campo correspondente, como no menu
        // da linha de comando: o interno pede o CRMV e o externo pede o valor do terceirizado
        comboTipo.addActionListener(e -> {
            boolean ehInterno = comboTipo.getSelectedIndex() == 0;
            campoCrmv.setEnabled(ehInterno);
            campoTerceirizado.setEnabled(!ehInterno);
        });

        // GridLayout(0, 2) monta uma grade de duas colunas: rótulo e campo
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("ID:"));
        formulario.add(campoId);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Valor-base:"));
        formulario.add(campoValor);
        formulario.add(new JLabel("Tipo do serviço:"));
        formulario.add(comboTipo);
        formulario.add(new JLabel("CRMV do responsável (interno):"));
        formulario.add(campoCrmv);
        formulario.add(new JLabel("Valor do terceirizado (externo):"));
        formulario.add(campoTerceirizado);

        // Exibe o formulário em uma janela com os botões OK e Cancelar
        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                "Novo serviço", JOptionPane.OK_CANCEL_OPTION);

        // Se o usuário cancelou ou fechou a janela, o cadastro é encerrado
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            // Dados comuns a todos os serviços
            int id = Integer.parseInt(campoId.getText().trim());
            String descricao = campoDescricao.getText().trim();
            double valor = lerNumero(campoValor.getText());

            // Tipo do serviço: 1 = interno e 2 = externo (mesma numeração da linha de comando)
            int tipo = comboTipo.getSelectedIndex() + 1;

            // Dados que dependem do tipo escolhido
            String responsavel = null;
            double valorTerceirizado = 0;

            if (tipo == 1) {
                // Serviço interno: guarda o CRMV do responsável
                responsavel = campoCrmv.getText().trim();
            } else {
                // Serviço externo: guarda o valor cobrado pelo profissional terceirizado
                valorTerceirizado = lerNumero(campoTerceirizado.getText());
            }

            // O controller escolhe a classe certa: com CRMV cria ServicoInterno,
            // sem CRMV cria ServicoExterno
            controller.adicionar(id, descricao, valor, responsavel, valorTerceirizado);
            listar();

        } catch (NumberFormatException e) {
            // Foi digitado texto onde era esperado um número
            mostrarErro("Número inválido! Confira o ID e os valores.");

        } catch (IllegalArgumentException e) {
            // Regra violada no controller (ID repetido, descrição vazia, valor negativo).
            // Este catch fica depois do anterior porque NumberFormatException é filha
            // de IllegalArgumentException: com a ordem invertida, o código não compila
            mostrarErro(e.getMessage());
        }
    }

    private void alterar() {
        int id = idSelecionado();
        if (id < 0) {
            return;
        }

        // Busca o serviço no banco para preencher o formulário com os dados atuais
        Servico s = controller.buscar(id);

        JTextField campoDescricao = new JTextField(s.getDescricao(), 20);
        JTextField campoValor = new JTextField(String.valueOf(s.getValor()), 10);
        JTextField campoExtra = new JTextField(15);
        String rotuloExtra = "";

        // O campo extra depende do tipo do serviço: CRMV (interno) ou valor do terceirizado (externo)
        if (s instanceof ServicoInterno interno) {
            rotuloExtra = "CRMV:";
            campoExtra.setText(interno.getCrmv());
        } else if (s instanceof ServicoExterno externo) {
            rotuloExtra = "Valor do terceirizado:";
            campoExtra.setText(String.valueOf(externo.getValorTerceirizado()));
        }

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.add(new JLabel("Nova descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Novo valor-base:"));
        formulario.add(campoValor);
        formulario.add(new JLabel(rotuloExtra));
        formulario.add(campoExtra);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                "Alterar serviço " + id, JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String descricao = campoDescricao.getText().trim();
            double valor = lerNumero(campoValor.getText());

            // Mesmas exigências da linha de comando: descrição preenchida e valor positivo
            if (descricao.isEmpty() || valor <= 0) {
                mostrarErro("Informe uma descrição e um valor maior que zero!");
                return;
            }

            // Atualiza os dados comuns aos dois tipos
            s.setDescricao(descricao);
            s.setValor(valor);

            // Atualiza o dado específico de cada tipo
            if (s instanceof ServicoInterno internoAtual) {
                String crmv = campoExtra.getText().trim();
                if (crmv.isEmpty()) {
                    mostrarErro("O CRMV não pode ficar vazio!");
                    return;
                }
                internoAtual.setCrmv(crmv);
            } else if (s instanceof ServicoExterno externoAtual) {
                externoAtual.setValorTerceirizado(lerNumero(campoExtra.getText()));
            }

            // O controller retorna true quando a alteração é feita no banco
            if (controller.alterar(id, s)) {
                listar();
            } else {
                mostrarErro("Não foi possível alterar o serviço!");
            }

        } catch (NumberFormatException e) {
            mostrarErro("Número inválido! Confira os valores.");
        }
    }

    private void apagar() {
        int id = idSelecionado();
        if (id < 0) {
            return;
        }

        // Pede confirmação antes de excluir, como na linha de comando
        int opcao = JOptionPane.showConfirmDialog(this,
                "Esse serviço mesmo que gostaria de excluir? [" + id + "]",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (opcao != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (controller.remover(id)) {
                listar();
            } else {
                mostrarErro("Não foi possível excluir o serviço!");
            }
        } catch (RuntimeException e) {
            // O banco não permite excluir um serviço que já foi prestado a algum pet
            // (chave estrangeira), então o repository lança uma exceção
            mostrarErro("Não foi possível excluir: o serviço está em uso em um serviço prestado.");
        }
    }

    private void buscar() {
        // Janela simples que pede o ID digitado pelo usuário
        String texto = JOptionPane.showInputDialog(this, "Digite o ID do serviço:");

        // Retorna null quando o usuário cancela
        if (texto == null) {
            return;
        }

        try {
            int id = Integer.parseInt(texto.trim());
            Servico s = controller.buscar(id);

            if (s != null) {
                // O toString() de cada tipo mostra os dados do serviço encontrado
                JOptionPane.showMessageDialog(this, s.toString(),
                        "Serviço encontrado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                mostrarErro("Serviço [" + id + "] não encontrado!");
            }
        } catch (NumberFormatException e) {
            mostrarErro("ID inválido! Digite um número inteiro.");
        }
    }

    // Retorna o ID do serviço selecionado na tabela.
    // Se nenhuma linha estiver selecionada, exibe um aviso e retorna -1
    private int idSelecionado() {
        int linha = tabela.getSelectedRow();

        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        // O ID fica na coluna 0 da linha selecionada
        return (int) modeloTabela.getValueAt(linha, 0);
    }

    // Converte o texto digitado em número, aceitando vírgula ou ponto (50,5 ou 50.5).
    // Se o texto não for um número válido, lança NumberFormatException
    private double lerNumero(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    // Exibe uma janela de erro com a mensagem recebida
    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}