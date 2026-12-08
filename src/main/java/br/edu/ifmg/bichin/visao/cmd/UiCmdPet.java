package br.edu.ifmg.bichin.visao.cmd;

import br.edu.ifmg.bichin.controller.ClienteController;
import br.edu.ifmg.bichin.model.Especie;
import br.edu.ifmg.bichin.controller.PetController;
import br.edu.ifmg.bichin.model.Pet;

import java.time.LocalDate;
import java.util.ArrayList;

import static br.edu.ifmg.bichin.visao.cmd.EntradaCmd.FORMATO_DATA;

public class UiCmdPet {
    private EntradaCmd entrada;
    private ClienteController clienteController;
    private PetController controller;

    public UiCmdPet(
            EntradaCmd entrada,
            ClienteController clienteController,
            PetController controller) {

        this.entrada = entrada;
        this.clienteController = clienteController;
        this.controller = controller;
    }

    public void iniciar() {
        int op;
        do {
            System.out.print("""
                    ┌────────────────────┐
                    │         Pet        │
                    ├────────────────────┤
                    │1. Adicionar        │
                    │2. Alterar          │
                    │3. Apagar           │
                    │4. Listar           │
                    │5. Buscar           │
                    │0. Voltar           │
                    └────────────────────┘
                    """);
            op = entrada.lerInteiro("Digite uma opção: ");

            switch (op) {
                case 1:
                    adicionar();
                    break;

                case 2:
                    alterar();
                    break;

                case 3:
                    apagar();
                    break;

                case 4:
                    listar();
                    break;

                case 5:
                    buscar();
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

    private void adicionar() {
        while (true) {
            int id = entrada.lerInteiro("Digite um ID: ");
            Pet p = controller.buscar(id);

            if (p == null) {
                String nome = entrada.lerString("Digite o nome: ");
                Especie especie = entrada.lerEspecie("Escolher espécie: ");
                String raca = entrada.lerString("Digite a raça: ");
                LocalDate data = entrada.lerData("Digite a data de nascimento: ");
                int idCliente;

                while (true) {
                    idCliente = entrada.lerInteiro("Digite o ID do cliente: ");

                    if (clienteController.buscar(idCliente) == null) {
                        System.out.printf("Cliente [%d] não encontrado... \n", idCliente);
                        if (entrada.lerConfirmacao(
                                "Cadastrar um novo cliente? Se não, tente outro ID (s/n): ")) {

                            adicionarCliente(idCliente);
                            break;
                        }
                    } else {
                        break;
                    }
                }
                controller.adicionar(id, nome, especie, raca, data, idCliente);
                System.out.printf("Pet [%d] cadastrado com sucesso!\n", id);
                break;
            } else {
                System.out.println("Erro! ID já existe! Tente novamente.\n");
            }
        }
    }

    private void listar() {
        ArrayList<Pet> pets = controller.listar();

        if (!pets.isEmpty()) {
            System.out.println("Listando todos os pets existentes: ");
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
            System.out.println("Nenhum pet cadastrado!");
        }
    }

    private void adicionarCliente(int idCliente) {
        String nome = entrada.lerString("Digite o nome: ");
        String telefone = entrada.lerTelefone("Digite o telefone: ");

        clienteController.adicionar(idCliente, nome, telefone);
        System.out.printf("Cliente [%d] cadastrado com sucesso!\n", idCliente);
    }

    private void alterar() {
        int id = entrada.lerInteiro("Digite o ID do pet que deseja alterar: ");

        Pet p = controller.buscar(id);

        if (p != null) {
            String novoNome = entrada.lerString("Digite o novo nome: ");
            Especie novaEspecie = entrada.lerEspecie("Escolha a nova espécie: ");
            String novaRaca = entrada.lerString("Digite a nova raça: ");
            LocalDate novaData = entrada.lerData("Digite a nova data de nascimento: ");

            p.setNome(novoNome);
            p.setEspecie(novaEspecie);
            p.setRaca(novaRaca);
            p.setNascimento(novaData);

            if (controller.alterar(id, p)) {
                System.out.printf("\tPet [%d] alterado com sucesso!\n", id);
            } else {
                System.out.printf("\tPet [%d] não foi alterado!\n", id);
            }
        } else {
            System.out.printf("\tPet [%d] não encontrado!\n", id);
        }
    }

    private void buscar() {
        int id = entrada.lerInteiro("Digite o ID do pet: ");
        Pet p = controller.buscar(id);

        if (p != null) {
            System.out.println(p.toString());
        } else {
            System.out.printf("\tPet [%d] não encontrado!\n", id);
        }
    }

    private void apagar() {
        int id = entrada.lerInteiro("Digite o ID do pet para EXCLUIR: ");
        Pet p = controller.buscar(id);

        if (p != null) {
            System.out.println(p.toString());
            int idCliente = p.getCliente().getId();
            if (entrada.lerConfirmacao("Esse pet mesmo que gostaria de excluir? (s/n): ")) {
                if (controller.remover(id)) {
                    clienteController.remover(idCliente);
                    System.out.printf("\tPet [%d] excluído com sucesso!\n", id);
                }
            } else {
                System.out.println("Operação cancelada!");
            }

        } else {
            System.out.printf("\tPet [%d] não encontrado!\n", id);
        }
    }

}
