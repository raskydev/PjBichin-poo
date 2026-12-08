package br.edu.ifmg.bichin.service;

import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.model.ServicoPrestado;
import br.edu.ifmg.bichin.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;

// Camada de serviço: concentra as regras de negócio do serviço prestado
public class ServicoPrestadoService {
    private Repository<ServicoPrestado> repository;

    public ServicoPrestadoService(Repository<ServicoPrestado> repository) {
        this.repository = repository;
    }

    // Regras de negócio: sem data no passado e sem valor negativo
    public void adicionar(ServicoPrestado servicoPrestado) throws IllegalArgumentException {
        if (servicoPrestado == null || servicoPrestado.getData() == null) {
            throw new IllegalArgumentException("A data do serviço prestado é obrigatória!");
        }

        if (servicoPrestado.getData().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Não é possível cadastrar um serviço prestado no passado!");

        }

        if (servicoPrestado.getValorCobrado() < 0) {
            throw new IllegalArgumentException(
                    "O valor cobrado deve ser um número não negativo!");
        }

        repository.adicionar(servicoPrestado);
    }

    // Os demais métodos não têm regra de negócio: só repassam para o repository
    public ServicoPrestado buscarPorId(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<ServicoPrestado> listar() {
        return repository.listar();
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }

    public double maiorValorPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> servicosCliente = buscarPorCliente(cliente);
        double maior = 0;

        for (int i = 0; i < servicosCliente.size(); i++) {
            if (servicosCliente.get(i).getValorCobrado() > maior) {
                maior = servicosCliente.get(i).getValorCobrado();
            }
        }
        return maior;
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nome) {
        ArrayList<Pet> resultado = new ArrayList<Pet>();
        ArrayList<ServicoPrestado> servicos = repository.listar();

        for (int i = 0; i < servicos.size(); i++) {
            Pet p = servicos.get(i).getPet();
            if (p.getCliente().getNome().equalsIgnoreCase(nome) &&
                    !resultado.contains(p)) {

                resultado.add(p);
            }
        }
        return resultado;
    }

    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<ServicoPrestado>();
        ArrayList<ServicoPrestado> servicos = repository.listar();

        for (int i = 0; i < servicos.size(); i++) {
            if (!servicos.get(i).getData().isBefore(inicio) &&
                    !servicos.get(i).getData().isAfter(fim)) {

                resultado.add(servicos.get(i));
            }
        }
        return resultado;
    }

    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<ServicoPrestado>();
        ArrayList<ServicoPrestado> servicos = repository.listar();

        for (int i = 0; i < servicos.size(); i++) {
            if (servicos.get(i).getPet().getCliente().equals(cliente)) {
                resultado.add(servicos.get(i));
            }
        }
        return resultado;
    }
}