package br.edu.ifmg.bichin.controller;

import br.edu.ifmg.bichin.model.Servico;
import br.edu.ifmg.bichin.repository.Repository;
import br.edu.ifmg.bichin.model.ServicoExterno;
import br.edu.ifmg.bichin.model.ServicoInterno;

import java.util.ArrayList;

public class ServicoController {
    private Repository<Servico> repository;

    public ServicoController(Repository<Servico> repository) {
        this.repository = repository;
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }

    public boolean alterar(int id, Servico servico) {
        return repository.alterar(id, servico);
    }

    public void adicionar(int id, String descricao, double valor, String responsavel, double valorTerceirizado) {
        if (repository.buscarPorId(id) != null) {
            throw new IllegalArgumentException("Já existe um serviço com o ID " + id + ".");
        }

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do serviço é obrigatória.");
        }

        if (valor < 0) {
            throw new IllegalArgumentException("O valor do serviço deve ser não negativo.");
        }

        Servico s;

        // Sem CRMV informado: serviço externo. Com CRMV: serviço interno.
        if (responsavel == null || responsavel.isBlank()) {
            if (valorTerceirizado < 0) {
                throw new IllegalArgumentException(
                        "O valor terceirizado deve ser não negativo.");
            }
            s = new ServicoExterno(id, descricao, valor, valorTerceirizado);
        } else {
            s = new ServicoInterno(id, descricao, valor, responsavel);
        }
        repository.adicionar(s);
    }

    public ArrayList<Servico> listar() {
        return repository.listar();
    }

    public Servico buscar(int id) {
        return repository.buscarPorId(id);
    }
}
