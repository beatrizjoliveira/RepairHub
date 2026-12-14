package dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;
import util.FabricaConexao;

/**
 * Padrão DAO: concentra todo o acesso ao banco da tabela cliente.
 *
 * @author beatriz
 */
public class ClienteDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    // transforma uma linha do ResultSet em Cliente usando o Builder
    private Cliente montar(ResultSet rs) throws SQLException {
        return new Cliente.Builder()
                .idCliente(rs.getInt("id_cliente"))
                .nome(rs.getString("nome"))
                .telefone(rs.getString("telefone"))
                .email(rs.getString("email"))
                .bairro(rs.getString("bairro"))
                .endereco(rs.getString("endereco"))
                .cidade(rs.getString("cidade"))
                .estado(rs.getString("estado"))
                .cep(rs.getString("cep"))
                .dataCadastro(rs.getDate("data_cadastro"))
                .build();
    }

    public void cadastrar(Cliente cli) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "INSERT INTO cliente(nome, telefone, email, bairro, endereco, cidade, estado, cep, data_cadastro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        comando.setString(1, cli.getNome());
        comando.setString(2, cli.getTelefone());
        comando.setString(3, cli.getEmail());
        comando.setString(4, cli.getBairro());
        comando.setString(5, cli.getEndereco());
        comando.setString(6, cli.getCidade());
        comando.setString(7, cli.getEstado());
        comando.setString(8, cli.getCep());
        comando.setDate(9, cli.getDataCadastro());
        comando.execute();
        comando.close();
        con.close();
    }

    public void deletar(Cliente cli) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("delete from cliente where id_cliente = ?");
        comando.setInt(1, cli.getId_cliente());
        comando.execute();
        comando.close();
        con.close();
    }

    public void atualizar(Cliente cli) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        // a data de cadastro não muda na atualização
        PreparedStatement comando = con.prepareStatement(
                "update cliente set nome = ?, telefone = ?, email = ?, bairro = ?, endereco = ?, "
                + "cidade = ?, estado = ?, cep = ? where id_cliente = ?");
        comando.setString(1, cli.getNome());
        comando.setString(2, cli.getTelefone());
        comando.setString(3, cli.getEmail());
        comando.setString(4, cli.getBairro());
        comando.setString(5, cli.getEndereco());
        comando.setString(6, cli.getCidade());
        comando.setString(7, cli.getEstado());
        comando.setString(8, cli.getCep());
        comando.setInt(9, cli.getId_cliente());
        comando.execute();
        comando.close();
        con.close();
    }

    public Cliente consultarById(Cliente cli) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from cliente where id_cliente = ?");
        comando.setInt(1, cli.getId_cliente());
        ResultSet rs = comando.executeQuery();
        // se não achar, devolve objeto vazio (id 0), como antes
        Cliente cl = new Cliente();
        if (rs.next()) {
            cl = montar(rs);
        }
        rs.close();
        comando.close();
        con.close();
        return cl;
    }

    public List<Cliente> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from cliente");
        ResultSet rs = comando.executeQuery();
        List<Cliente> lcli = new ArrayList<Cliente>();
        while (rs.next()) {
            lcli.add(montar(rs));
        }
        rs.close();
        comando.close();
        con.close();
        return lcli;
    }
}
