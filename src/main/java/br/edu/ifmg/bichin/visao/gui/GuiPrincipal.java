package br.edu.ifmg.bichin.visao.gui;

import br.edu.ifmg.bichin.controller.ClienteController;
import br.edu.ifmg.bichin.controller.PetController;
import br.edu.ifmg.bichin.controller.ServicoController;
import br.edu.ifmg.bichin.controller.ServicoPrestadoController;

import javax.swing.*;

// JFrame é a janela principal da interface, cada menu da linha de comando
// vira uma aba
//
public class GuiPrincipal extends JFrame {

    public GuiPrincipal(
            ClienteController clienteController,
            PetController petController,
            ServicoController servicoController,
            ServicoPrestadoController servicoPrestadoController) {

        super("Petshop Bichin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);   // centraliza na tela

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", new GuiCliente(clienteController));
        // As abas de Pets, Serviços e Serviços Prestados entram nos próximos pedaços
        abas.addTab("Serviços", new GuiServico(servicoController));        
        add(abas);
    }

    public void iniciar() {
        setVisible(true);
    }
}