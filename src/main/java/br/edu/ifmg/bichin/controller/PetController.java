package br.edu.ifmg.bichin.controller;

import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.model.Especie;
import br.edu.ifmg.bichin.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;

public class PetController {
    private Repository<Pet> repository;
    private Repository<Cliente> repositoryCliente;

    public PetController(
            Repository<Pet> repository,
            Repository<Cliente> repositoryCliente) {

        this.repository = repository;
        this.repositoryCliente = repositoryCliente;
    }

    public ArrayList<Pet> listar() {
        return repository.listar();
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }

    public boolean alterar(int id, Pet pet) {
        return repository.alterar(id, pet);
    }

    public void adicionar(
            int id, String nome, Especie especie, String raca, LocalDate data, int clienteId) {

        Cliente c = repositoryCliente.buscarPorId(clienteId);

        if (repository.buscarPorId(id) == null && c != null) {
            Pet p = new Pet(id, nome, especie, raca, c, data);
            repository.adicionar(p);
        }
    }

    public Pet buscar(int id) {
        return repository.buscarPorId(id);
    }

}
