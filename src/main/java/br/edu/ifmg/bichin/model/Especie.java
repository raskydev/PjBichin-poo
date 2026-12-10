package br.edu.ifmg.bichin.model;

// Espécies de pequeno porte aceitas pelo petshop
//evitando erros de digitação 
//Cada constante guarda uma descricao formatada com acento 
public enum Especie {
    CAO("Cão"),
    GATO("Gato"),
    PASSARO("Pássaro"),
    PEIXE("Peixe"),
    COELHO("Coelho");

    private final String descricao;

    Especie(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
