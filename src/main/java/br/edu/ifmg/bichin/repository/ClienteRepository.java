package br.edu.ifmg.bichin.repository;

import br.edu.ifmg.bichin.model.Cliente;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class ClienteRepository implements Repository<Cliente> {

    private ArrayList<Cliente> clientes;

    public ClienteRepository() {
        clientes = new ArrayList<Cliente>();
    }


    @Override
    public void adicionar(Cliente cliente) {
        clientes.add(cliente);
    }

    @Override
    public ArrayList<Cliente> listar() {
        ArrayList<Cliente> listaClientes = new ArrayList<Cliente>(clientes);

        return listaClientes;
    }

    @Override
    public Cliente buscarPorId(int id) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == id) {
                return clientes.get(i);
            }
        }
        return null;
    }

    @Override
    public boolean remover(int id) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == id) {
                clientes.remove(i);
                return true;
            }
        }
        return false;
    }

    public void carregarDados(String arquivo) {
        File f = new File(arquivo);

        try (Scanner a = new Scanner(f)) {
            a.nextLine();
            while (a.hasNextLine()) {
                String linha = a.nextLine();
                String[] tokens = linha.split("\\;");

                if (tokens.length == 3) {
                    Cliente cliente = new Cliente(
                            Integer.parseInt(tokens[0].trim()),
                            tokens[1],
                            tokens[2]
                    );
                    adicionar(cliente);
                }
            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(
                    "Erro no carregamento do arquivo!",
                    e
            );
        }
    }

    @Override
    public boolean alterar(int id, Cliente objeto) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == id) {
                clientes.set(i, objeto);
                return true;
            }
        }
        return false;
    }

}