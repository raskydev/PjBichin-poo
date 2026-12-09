package br.edu.ifmg.bichin.repository.mysql;

import br.edu.ifmg.bichin.model.Cliente;
import br.edu.ifmg.bichin.model.Especie;
import br.edu.ifmg.bichin.model.Pet;
import br.edu.ifmg.bichin.model.Servico;
import br.edu.ifmg.bichin.model.ServicoExterno;
import br.edu.ifmg.bichin.model.ServicoInterno;
import br.edu.ifmg.bichin.model.ServicoPrestado;
import br.edu.ifmg.bichin.repository.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ServicoPrestadoRepositoryMySql implements Repository<ServicoPrestado> {

    // Consulta base: traz o serviço prestado com pet, dono e serviço em uma só consulta.
    private static final String SELECT_BASE = """
            SELECT
                sp.id AS sp_id, sp.data AS sp_data, sp.valorCobrado AS sp_valor_cobrado,
                p.id AS pet_id, p.nome AS pet_nome, p.especie AS pet_especie,
                p.raca AS pet_raca, p.nascimento AS pet_nascimento,
                c.id AS cli_id, c.nome AS cli_nome, c.telefone AS cli_telefone,
                s.id AS serv_id, s.valor AS serv_valor, s.descricao AS serv_descricao,
                s.tipo AS serv_tipo, s.crmv AS serv_crmv,
                s.valorTerceirizado AS serv_valor_terceirizado
            FROM
                servico_prestado sp
                INNER JOIN pet p ON (sp.pet_id = p.id)
                INNER JOIN cliente c ON (p.cliente_id = c.id)
                INNER JOIN servico s ON (sp.servico_id = s.id)
            """;

    @Override
    public void adicionar(ServicoPrestado servicoPrestado) {
        String sql = """
                INSERT INTO
                    servico_prestado (id, servico_id, valorCobrado, pet_id, data)
                VALUES
                    (?, ?, ?, ?, ?)
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, servicoPrestado.getId());
            comando.setInt(2, servicoPrestado.getServico().getId());
            comando.setDouble(3, servicoPrestado.getValorCobrado());
            comando.setInt(4, servicoPrestado.getPet().getId());
            comando.setObject(5, servicoPrestado.getData());

            comando.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir serviço prestado.", e);
        }
    }

    @Override
    public ServicoPrestado buscarPorId(int id) {
        String sql = SELECT_BASE + """
                WHERE
                    sp.id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery();

            if (resultado.next()) {
                return montarServicoPrestado(resultado);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar serviço prestado.", e);
        }
        return null;
    }

    @Override
    public ArrayList<ServicoPrestado> listar() {
        ArrayList<ServicoPrestado> servicosPrestados = new ArrayList<>();
        String sql = SELECT_BASE + """
                ORDER BY
                    sp.id
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                servicosPrestados.add(montarServicoPrestado(resultado));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar serviços prestados.", e);
        }
        return servicosPrestados;
    }

    @Override
    public boolean alterar(int id, ServicoPrestado servicoPrestado) {
        String sql = """
                UPDATE servico_prestado
                    SET servico_id = ?, valorCobrado = ?, pet_id = ?, data = ?
                WHERE
                    id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, servicoPrestado.getServico().getId());
            comando.setDouble(2, servicoPrestado.getValorCobrado());
            comando.setInt(3, servicoPrestado.getPet().getId());
            comando.setObject(4, servicoPrestado.getData());
            comando.setInt(5, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar serviço prestado.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        String sql = """
                DELETE FROM servico_prestado
                WHERE
                    id = ?
                """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover serviço prestado.", e);
        }
    }

    // Monta o serviço prestado completo a partir da linha atual do ResultSet.
    // Usado pelo buscarPorId e pelo listar, que leem as mesmas colunas.
    private ServicoPrestado montarServicoPrestado(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(
                resultado.getInt("cli_id"),
                resultado.getString("cli_nome"),
                resultado.getString("cli_telefone"));

        Pet pet = new Pet(
                resultado.getInt("pet_id"),
                resultado.getString("pet_nome"),
                Especie.valueOf(resultado.getString("pet_especie")),
                resultado.getString("pet_raca"),
                cliente,
                resultado.getObject("pet_nascimento", LocalDate.class));


        Servico servico;
        if ("Interno".equalsIgnoreCase(resultado.getString("serv_tipo"))) {
            servico = new ServicoInterno(
                    resultado.getInt("serv_id"),
                    resultado.getString("serv_descricao"),
                    resultado.getDouble("serv_valor"),
                    resultado.getString("serv_crmv"));
        } else {
            servico = new ServicoExterno(
                    resultado.getInt("serv_id"),
                    resultado.getString("serv_descricao"),
                    resultado.getDouble("serv_valor"),
                    resultado.getDouble("serv_valor_terceirizado"));
        }

        return new ServicoPrestado(
                resultado.getInt("sp_id"),
                servico,
                resultado.getDouble("sp_valor_cobrado"),
                pet,
                resultado.getObject("sp_data", LocalDate.class));
    }
}