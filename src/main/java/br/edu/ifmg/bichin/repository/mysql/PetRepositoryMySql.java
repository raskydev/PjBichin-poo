package br.edu.ifmg.bichin.repository.mysql;

import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Especie;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.repository.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PetRepositoryMySql implements Repository<Pet> {

    @Override
    public void adicionar(Pet pet) {
        String sql = """
                INSERT INTO
                    pet (id, nome, especie, raca, nascimento, cliente_id)
                VALUES
                    (?, ?, ?, ?, ?, ?)
                """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, pet.getId());
            comando.setString(2, pet.getNome());
            comando.setString(3, pet.getEspecie().name());
            comando.setString(4, pet.getRaca());
            comando.setObject(5, pet.getNascimento());
            comando.setInt(6, pet.getCliente().getId());

            comando.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pet.", e);
        }
    }

    @Override
    public Pet buscarPorId(int id) {
        String sql = """
                SELECT
                    p.id, p.nome, p.especie, p.raca, p.nascimento, p.cliente_id,
                    c.id AS cli_id, c.nome AS cli_nome, c.telefone AS cli_telefone
                FROM
                    pet p
                    INNER JOIN cliente c ON (p.cliente_id = c.id)
                WHERE
                    p.id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    Cliente cliente = new Cliente(
                            resultado.getInt("cli_id"),
                            resultado.getString("cli_nome"),
                            resultado.getString("cli_telefone"));

                    return new Pet(
                            resultado.getInt("id"),
                            resultado.getString("nome"),
                            Especie.valueOf(resultado.getString("especie")),
                            resultado.getString("raca"),
                            cliente,
                            resultado.getObject("nascimento", LocalDate.class));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pet.", e);
        }
        return null;
    }

    @Override
    public ArrayList<Pet> listar() {
        ArrayList<Pet> pets = new ArrayList<>();
        String sql = """
                SELECT
                    p.id, p.nome, p.especie, p.raca, p.nascimento, p.cliente_id,
                    c.id AS cli_id, c.nome AS cli_nome, c.telefone AS cli_telefone
                 FROM
                    pet p
                    INNER JOIN cliente c ON (p.cliente_id = c.id)
                ORDER BY
                    p.id
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                Cliente cliente = new Cliente(resultado.getInt("cli_id"),
                        resultado.getString("cli_nome"),
                        resultado.getString("cli_telefone"));

                Pet pet = new Pet(resultado.getInt("id"),
                        resultado.getString("nome"),
                        Especie.valueOf(resultado.getString("especie")),
                        resultado.getString("raca"),
                        cliente,
                        resultado.getObject("nascimento", LocalDate.class));

                pets.add(pet);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pets.", e);
        }
        return pets;
    }

    @Override
    public boolean alterar(int id, Pet pet) {
        String sql = """
                UPDATE pet
                    SET nome = ?, especie = ?, raca = ?, nascimento = ?, cliente_id = ?
                WHERE
                    id = ?
                """;
        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, pet.getNome());
            comando.setString(2, pet.getEspecie().name());
            comando.setString(3, pet.getRaca());
            comando.setObject(4, pet.getNascimento());
            comando.setInt(5, pet.getCliente().getId());
            comando.setInt(6, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar pet.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        String sql = """
                DELETE FROM pet
                WHERE
                    id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover pet.", e);
        }
    }

}
