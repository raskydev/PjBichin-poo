package br.edu.ifmg.bichin.repository.mysql;

import br.edu.ifmg.bichin.model.Servico;

import br.edu.ifmg.bichin.model.ServicoExterno;
import br.edu.ifmg.bichin.model.ServicoInterno;
import br.edu.ifmg.bichin.repository.Repository;

import java.sql.*;
import java.util.ArrayList;


public class ServicoRepositoryMySql implements Repository<Servico> {

    @Override
    public void adicionar(Servico servico) {
        String sql = """
                INSERT INTO
                    servico (id, valor, descricao, tipo, valorTerceirizado, crmv)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, servico.getId());
            comando.setDouble(2, servico.getValor());
            comando.setString(3, servico.getDescricao());

            if (servico instanceof ServicoExterno externo) {
                comando.setString(4, "Externo");
                comando.setDouble(5, externo.getValorTerceirizado());
                comando.setNull(6, Types.VARCHAR);
            } else if (servico instanceof ServicoInterno interno) {
                comando.setString(4, "Interno");
                comando.setString(6, interno.getCrmv());
                comando.setNull(5, Types.DECIMAL);
            } else {
                throw new IllegalArgumentException("Tipo de serviço não suportado.");
            }

            comando.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir serviço.", e);
        }
    }

    @Override
    public Servico buscarPorId(int id) {
        String sql = """
                SELECT
                   id, valor, descricao, tipo, crmv, valorTerceirizado
                FROM
                   servico
                WHERE id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    String tipo = resultado.getString("tipo");
                    if ("Interno".equals(tipo)) {
                        return new ServicoInterno(
                                resultado.getInt("id"),
                                resultado.getString("descricao"),
                                resultado.getDouble("valor"),
                                resultado.getString("crmv"));
                    }
                    if ("Externo".equals(tipo)) {
                        return new ServicoExterno(
                                resultado.getInt("id"),
                                resultado.getString("descricao"),
                                resultado.getDouble("valor"),
                                resultado.getDouble("valorTerceirizado"));
                    }
                    throw new IllegalStateException("Tipo de serviço desconhecido: " + tipo);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar serviço.", e);
        }
        return null;
    }

    @Override
    public ArrayList<Servico> listar() {
        ArrayList<Servico> servicos = new ArrayList<>();
        String sql = """ 
                SELECT
                    id, valor, descricao, tipo, crmv, valorTerceirizado
                FROM
                    servico
                ORDER BY
                    id;
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                if ("Interno".equals(tipo)) {
                    Servico servicoInterno = new ServicoInterno(
                            resultado.getInt("id"),
                            resultado.getString("descricao"),
                            resultado.getDouble("valor"),
                            resultado.getString("crmv"));
                    servicos.add(servicoInterno);
                } else if ("Externo".equals(tipo)) {
                    Servico servicoExterno = new ServicoExterno(
                            resultado.getInt("id"),
                            resultado.getString("descricao"),
                            resultado.getDouble("valor"),
                            resultado.getDouble("valorTerceirizado"));
                    servicos.add(servicoExterno);
                } else {
                    throw new IllegalStateException("Tipo de serviço desconhecido: " + tipo);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar serviços.", e);
        }

        return servicos;
    }

    @Override
    public boolean alterar(int id, Servico servico) {
        String sql = """
                UPDATE servico
                    SET descricao = ?, valor = ?, tipo = ?, valorTerceirizado = ?, crmv = ?
                WHERE id = ?
                """;
        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, servico.getDescricao());
            comando.setDouble(2, servico.getValor());
            if (servico instanceof ServicoInterno interno) {
                comando.setString(3, "Interno");
                comando.setNull(4, Types.DECIMAL);
                comando.setString(5, interno.getCrmv());
            } else if (servico instanceof ServicoExterno externo) {
                comando.setString(3, "Externo");
                comando.setDouble(4, externo.getValorTerceirizado());
                comando.setNull(5, Types.VARCHAR);
            } else {
                throw new IllegalArgumentException("Tipo de serviço não suportado.");
            }
            comando.setInt(6, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar serviço.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        String sql = """
                DELETE FROM servico
                WHERE id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover serviço.", e);
        }
    }

}
