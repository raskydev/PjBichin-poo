package br.edu.ifmg.bichin;

import br.edu.ifmg.bichin.controller.ClienteController;
import br.edu.ifmg.bichin.controller.PetController;
import br.edu.ifmg.bichin.controller.ServicoController;
import br.edu.ifmg.bichin.controller.ServicoPrestadoController;
import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.model.Servico;
import br.edu.ifmg.bichin.model.ServicoPrestado;
import br.edu.ifmg.bichin.repository.Repository;
import br.edu.ifmg.bichin.repository.mysql.ClienteRepositoryMySql;
import br.edu.ifmg.bichin.repository.mysql.PetRepositoryMySql;
import br.edu.ifmg.bichin.repository.mysql.ServicoPrestadoRepositoryMySql;
import br.edu.ifmg.bichin.repository.mysql.ServicoRepositoryMySql;
import br.edu.ifmg.bichin.service.ServicoPrestadoService;
import br.edu.ifmg.bichin.visao.cmd.*;
import br.edu.ifmg.bichin.visao.gui.GuiPrincipal;
import javax.swing.SwingUtilities;

/*
    Trabalho prático - Programação Orientada a Objetos
    Grupo:
        Rayane Kaylla Venâncio Gomes Alves - 0117243
        Mateus Otacílio Silva Gomes - 0117242
*/

public class Main {
    public static void main(String[] args) {

        // Repositórios declarados pela interface
        Repository<Cliente> clienteRepository;
        Repository<Pet> petRepository;
        Repository<Servico> servicoRepository;
        Repository<ServicoPrestado> servicoPrestadoRepository;

        // Tentativa de inicialização dos repositórios com MySql
        try {
            clienteRepository = new ClienteRepositoryMySql();
            petRepository = new PetRepositoryMySql();
            servicoRepository = new ServicoRepositoryMySql();
            servicoPrestadoRepository = new ServicoPrestadoRepositoryMySql();
        } catch (RuntimeException e) {
            System.err.println("Erro ao iniciar o sistema: " + e.getMessage());
            return;
        }

        // Camada de serviço, que recebe o repository
        ServicoPrestadoService servicoPrestadoService =
                new ServicoPrestadoService(servicoPrestadoRepository);

        // Criando os objetos das classes controllers
        ClienteController clienteController =
                new ClienteController(clienteRepository, petRepository);
        PetController petController =
                new PetController(petRepository, clienteRepository);
        ServicoController servicoController =
                new ServicoController(servicoRepository);
        ServicoPrestadoController servicoPrestadoController =
                new ServicoPrestadoController(
                        petRepository,
                        servicoRepository,
                        servicoPrestadoService);

                // A camada de visão é a única que muda: o usuário escolhe a interface
        EntradaCmd entrada = new EntradaCmd();
        int opcaoInterface = entrada.lerInteiro(
                "Escolha a interface: 1) Linha de comando ou 2) Gráfica: ");

        if (opcaoInterface == 2) {
            // Interface gráfica: recebe os mesmos controllers da linha de comando
            SwingUtilities.invokeLater(() ->
                    new GuiPrincipal(
                            clienteController,
                            petController,
                            servicoController,
                            servicoPrestadoController
                    ).iniciar());
        } else {
            // Interface em linha de comando
            UiCmdCliente uiCmdCliente = new UiCmdCliente(entrada, clienteController);
            UiCmdPet uiCmdPet = new UiCmdPet(entrada, clienteController, petController);
            UiCmdServico uiCmdServico = new UiCmdServico(entrada, servicoController);
            UiCmdServicoPrestado menuServicoPrestado =
                    new UiCmdServicoPrestado(
                            entrada,
                            clienteController,
                            servicoPrestadoController
                    );

            UI_Cmd uiCmd =
                    new UI_Cmd(
                            entrada,
                            uiCmdServico,
                            uiCmdPet,
                            uiCmdCliente,
                            menuServicoPrestado
                    );
            uiCmd.iniciar();
        }
    }
}