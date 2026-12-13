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
 *
 * @author beatriz
 */
public class ClienteDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    public void cadastrar(Cliente cli) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("INSERT INTO cliente(nome, telefone, email) VALUES (?, ?, ?)");
        comando.setString(1, cli.getNome());
        comando.setString(2, cli.getTelefone());
        comando.setString(3, cli.getEmail());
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
        PreparedStatement comando = con.prepareStatement("update cliente set nome = ?, telefone = ?, email = ? where id_cliente = ?");
        comando.setString(1, cli.getNome());
        comando.setString(2, cli.getTelefone());
        comando.setString(3, cli.getEmail());
        comando.setInt(4, cli.getId_cliente());
        comando.execute();
        comando.close();
        con.close();
    }

    public Cliente consultarById(Cliente cli) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // era "where id = ?", mas a coluna se chama id_cliente
        PreparedStatement comando = con.prepareStatement("select * from cliente where id_cliente = ?");
        comando.setInt(1, cli.getId_cliente());
        ResultSet rs = comando.executeQuery();
        Cliente cl = new Cliente();
        if (rs.next()) {
            cl.setId_cliente(rs.getInt("id_cliente"));
            cl.setNome(rs.getString("nome"));
            cl.setTelefone(rs.getString("telefone"));
            cl.setEmail(rs.getString("email"));
        }
        rs.close();
        comando.close();
        con.close();
        return cl;
    }

    public List<Cliente> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // era "from cadastro_cliente", mas a tabela usada em todo o resto da classe é "cliente"
        PreparedStatement comando = con.prepareStatement("select * from cliente");
        ResultSet rs = comando.executeQuery();
        List<Cliente> lcli = new ArrayList<Cliente>();
        while (rs.next()) {
            Cliente cli = new Cliente();
            cli.setId_cliente(rs.getInt("id_cliente"));
            cli.setNome(rs.getString("nome"));
            cli.setTelefone(rs.getString("telefone"));
            cli.setEmail(rs.getString("email"));
            lcli.add(cli);
        }
        rs.close();
        comando.close();
        con.close();
        return lcli;
    }
}
