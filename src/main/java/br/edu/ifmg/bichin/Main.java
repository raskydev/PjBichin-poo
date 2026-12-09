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

        // Criando as UIs informando o controller que cada uma deve manipular
        EntradaCmd entrada = new EntradaCmd();
        UiCmdCliente uiCmdCliente = new UiCmdCliente(entrada, clienteController);
        UiCmdPet uiCmdPet = new UiCmdPet(entrada, clienteController, petController);
        UiCmdServico uiCmdServico = new UiCmdServico(entrada, servicoController);
        UiCmdServicoPrestado menuServicoPrestado =
                new UiCmdServicoPrestado(
                    entrada,
                    clienteController,
                    servicoPrestadoController
            );

        // Criando a UI principal, que recebe as UIs de cada menu
        UI_Cmd uiCmd =
                new UI_Cmd(
                        entrada,
                        uiCmdServico,
                        uiCmdPet,
                        uiCmdCliente,
                        menuServicoPrestado
                );

        // Iniciando a execução do programa
        uiCmd.iniciar();
    }
}