package br.edu.ifmg.bichin.visao.cmd;

import br.edu.ifmg.bichin.controller.ClienteController;
import br.edu.ifmg.bichin.controller.ServicoPrestadoController;
import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.model.ServicoPrestado;
import br.edu.ifmg.bichin.model.Servico;

import java.time.LocalDate;
import java.util.ArrayList;

import static br.edu.ifmg.bichin.visao.cmd.EntradaCmd.FORMATO_DATA;

public class UiCmdServicoPrestado {
    private EntradaCmd entrada;
    private ClienteController clienteController;
    private ServicoPrestadoController controller;

    public UiCmdServicoPrestado(
            EntradaCmd entrada,
            ClienteController clienteController,
            ServicoPrestadoController controller) {

        this.entrada = entrada;
        this.clienteController = clienteController;
        this.controller = controller;
    }

    public void servicosPorPeriodo() {
        LocalDate inicio = entrada.lerData("Digite a data inicial: ");
        LocalDate fim = entrada.lerData("Digite a data final: ");

        ArrayList<ServicoPrestado> servicos = controller.buscarPorPeriodo(inicio, fim);

        if (!servicos.isEmpty()) {
            System.out.println("Listando todos os serviços prestados de " +
                    inicio.format(FORMATO_DATA) + " até " + fim.format(FORMATO_DATA) + ": ");
            System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                    "ID", "Descrição", "Valor cobrado", "Nome pet", "Data");

            for (int i = 0; i < servicos.size(); i++) {
                System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                        servicos.get(i).getId(),
                        servicos.get(i).getServico().getDescricao(),
                        servicos.get(i).getValorCobrado(),
                        servicos.get(i).getPet().getNome(),
                        servicos.get(i).getData().format(FORMATO_DATA));
            }
        } else {
            System.out.println("Nenhum serviço prestado foi realizado no período informado!");
        }
    }

    private void adicionar() {
        while (true) {
            int id = entrada.lerInteiro("Digite um ID: ");
            ServicoPrestado sp = controller.buscar(id);

            if (sp == null) {
                // Confirma que o serviço existe e mostra o serviço e o valor antes de pedir o
                // valor cobrado
                int idServico;
                Servico servico;
                while (true) {
                    idServico = entrada.lerInteiro("Digite o ID do serviço: ");
                    servico = controller.buscarServico(idServico);
                    if (servico != null) {
                        break;
                    }
                    System.out.printf("\tServiço [%d] não encontrado! Tente novamente.\n", idServico);
                }
                System.out.println(servico);
                System.out.printf("Valor do serviço: %.2f\n", servico.valorFinalDoServico());

                int idPet;
                while (true) {
                    idPet = entrada.lerInteiro("Digite o ID do pet: ");
                    if (controller.buscarPet(idPet) != null) {
                        break;
                    }
                    System.out.printf("\tPet [%d] não encontrado! Tente novamente.\n", idPet);
                }

                double valor = entrada.lerValor("Digite o valor cobrado: ");
                LocalDate data = entrada.lerData("Digite a data: ");

                try {
                    controller.adicionar(id, idServico, idPet, valor, data);
                    System.out.printf("Serviço prestado [%d] cadastrado com sucesso!\n", id);
                    break;
                } catch (IllegalArgumentException e) {
                    // Regra de negócio violada no service (data no passado ou valor negativo)
                    System.out.println("Erro! " + e.getMessage() + " Tente novamente.\n");
                }
            } else {
                System.out.println("Erro! ID já existe! Tente novamente.\n");
            }
        }
    }

    public void animaisDoDono() {
        String nomeDono = entrada.lerString("Digite o nome do dono: ");
        ArrayList<Pet> pets = controller.buscarBichosPorNomeDono(nomeDono);

        if (!pets.isEmpty()) {
            System.out.println("Listando todos os pets de " + nomeDono + ": ");
            System.out.printf("%-4s %-15s %-30s %-12s %-12s %-15s %-6s\n",
                    "ID", "Nome", "Cliente", "Espécie", "Raça", "Data nascimento", "Idade");

            for (int i = 0; i < pets.size(); i++) {
                System.out.printf("%-4s %-15s %-30s %-12s %-12s %-15s %-6s\n",
                        pets.get(i).getId(),
                        pets.get(i).getNome(),
                        pets.get(i).getCliente().getNome(),
                        pets.get(i).getEspecie().getDescricao(),
                        pets.get(i).getRaca(),
                        pets.get(i).getNascimento().format(FORMATO_DATA),
                        pets.get(i).getIdade());
            }
        } else {
            System.out.println("Nenhum pet cadastrado para o dono " + nomeDono + "!");
        }
    }

    private void apagar() {
        int id = entrada.lerInteiro("Digite o ID do serviço prestado para EXCLUIR: ");
        ServicoPrestado sp = controller.buscar(id);

        if (sp != null) {
            System.out.println(sp.toString());
            if (entrada.lerConfirmacao("Esse serviço prestado mesmo que gostaria de excluir? (s/n): ")) {
                if (controller.remover(id)) {
                    System.out.printf("\tServiço prestado [%d] excluído com sucesso!\n", id);
                }
            } else {
                System.out.println("Operação cancelada!");
            }

        } else {
            System.out.printf("\tServiço prestado [%d] não encontrado!\n", id);
        }
    }

    public void iniciar() {
        int op;
        do {
            System.out.print("""
                    ┌────────────────────────┐
                    │    Serviço prestado    │
                    ├────────────────────────┤
                    │1. Adicionar            │
                    │2. Apagar               │
                    │3. Listar               │
                    │4. Buscar               │
                    │5. Maior valor          │
                    │6. Serviços por período │
                    │7. Serviços do cliente  │
                    │8. Animais do dono      │
                    │0. Voltar               │
                    └────────────────────────┘
                    """);
            op = entrada.lerInteiro("Digite uma opção: ");

            switch (op) {
                case 1:
                    adicionar();
                    break;

                case 2:
                    apagar();
                    break;

                case 3:
                    listar();
                    break;

                case 4:
                    buscar();
                    break;

                case 5:
                    maiorValor();
                    break;

                case 6:
                    servicosPorPeriodo();
                    break;

                case 7:
                    servicosDoCliente();
                    break;

                case 8:
                    animaisDoDono();
                    break;

                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;

                default:
                    System.out.println("Opção inválida! ");
                    break;
            }
        } while (op != 0);
    }

    public void maiorValor() {
        int id = entrada.lerInteiro("Digite o ID do cliente para buscar o seu maior valor: ");
        Cliente c = clienteController.buscar(id);

        if (c != null) {
            if (controller.maiorValorPorCliente(c) > 0) {
                System.out.println(c.getNome() + " - R$" + controller.maiorValorPorCliente(c));
            } else {
                System.out.printf("\tCliente [%d] não possui nenhum serviço prestado!\n", id);
            }
        } else {
            System.out.printf("\tCliente [%d] não encontrado!\n", id);
        }
    }

    private void listar() {
        ArrayList<ServicoPrestado> servicosPrestado = controller.listar();

        if (!servicosPrestado.isEmpty()) {
            System.out.println("Listando todos os serviços prestados: ");
            System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                    "ID", "Descrição", "Valor cobrado", "Nome pet", "Data");

            for (int i = 0; i < servicosPrestado.size(); i++) {
                System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                        servicosPrestado.get(i).getId(),
                        servicosPrestado.get(i).getServico().getDescricao(),
                        servicosPrestado.get(i).getValorCobrado(),
                        servicosPrestado.get(i).getPet().getNome(),
                        servicosPrestado.get(i).getData().format(FORMATO_DATA));
            }
        } else {
            System.out.println("Nenhum serviço prestado cadastrado!");
        }
    }

    public void servicosDoCliente() {
        int id = entrada.lerInteiro("Digite o ID do cliente para exibir seus serviços prestados: ");
        Cliente c = clienteController.buscar(id);

        if (c != null) {
            ArrayList<ServicoPrestado> servicosPrestado = controller.buscarPorCliente(c);

            if (!servicosPrestado.isEmpty()) {
                System.out.println("Listando todos os serviços prestados do cliente: ");
                System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                        "ID", "Descrição", "Valor cobrado", "Nome pet", "Data");

                for (int i = 0; i < servicosPrestado.size(); i++) {
                    System.out.printf("%-4s %-30s %-15s %-15s %-15s\n",
                            servicosPrestado.get(i).getId(),
                            servicosPrestado.get(i).getServico().getDescricao(),
                            servicosPrestado.get(i).getValorCobrado(),
                            servicosPrestado.get(i).getPet().getNome(),
                            servicosPrestado.get(i).getData().format(FORMATO_DATA));
                }
            } else {
                System.out.printf("\tCliente [%d] não possui nenhum serviço prestado!\n", id);
            }
        } else {
            System.out.printf("\tCliente [%d] não encontrado!\n", id);
        }
    }

    private void buscar() {
        int id = entrada.lerInteiro("Digite o ID do serviço prestado: ");
        ServicoPrestado sp = controller.buscar(id);

        if (sp != null) {
            System.out.println(sp.toString());
        } else {
            System.out.printf("\tServiço prestado [%d] não encontrado!\n", id);
        }
    }

}
