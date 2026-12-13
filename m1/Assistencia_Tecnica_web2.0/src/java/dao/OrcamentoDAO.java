package dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Orcamento;
import util.FabricaConexao;

public class OrcamentoDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    public void cadastrar(Orcamento orc)
            throws ClassNotFoundException, SQLException, IOException {

        if (orc.getId_cliente() <= 0) {
            throw new IllegalArgumentException("ID do cliente inválido.");
        }

        Connection con = getConexao();

        PreparedStatement comando = con.prepareStatement(
                "INSERT INTO orcamento (id_cliente, valor_orcamento) VALUES (?, ?)");

        comando.setInt(1, orc.getId_cliente());
        comando.setDouble(2, orc.getValor_orcamento());

        comando.executeUpdate();

        comando.close();
        con.close();
    }

    public void deletar(Orcamento orc)
            throws ClassNotFoundException, SQLException, IOException {

        Connection con = getConexao();

        PreparedStatement comando = con.prepareStatement(
                "DELETE FROM orcamento WHERE id_orcamento = ?");

        comando.setInt(1, orc.getId_orcamento());

        comando.executeUpdate();

        comando.close();
        con.close();
    }

    public void atualizar(Orcamento orc)
            throws ClassNotFoundException, SQLException, IOException {

        Connection con = getConexao();

        PreparedStatement comando = con.prepareStatement(
                "UPDATE orcamento "
                + "SET id_cliente = ?, valor_orcamento = ? "
                + "WHERE id_orcamento = ?");

        comando.setInt(1, orc.getId_cliente());
        comando.setDouble(2, orc.getValor_orcamento());
        comando.setInt(3, orc.getId_orcamento());

        comando.executeUpdate();

        comando.close();
        con.close();
    }

    public Orcamento consultarById(Orcamento orc)
            throws ClassNotFoundException, SQLException {

        Connection con = getConexao();

        PreparedStatement comando = con.prepareStatement(
                "SELECT * FROM orcamento WHERE id_orcamento = ?");

        comando.setInt(1, orc.getId_orcamento());

        ResultSet rs = comando.executeQuery();

        Orcamento resultado = new Orcamento();

        if (rs.next()) {
            resultado.setId_orcamento(rs.getInt("id_orcamento"));
            resultado.setId_cliente(rs.getInt("id_cliente"));
            resultado.setValor_orcamento(rs.getDouble("valor_orcamento"));
        }

        rs.close();
        comando.close();
        con.close();

        return resultado;
    }

    public List<Orcamento> consultarTodos()
            throws ClassNotFoundException, SQLException {

        Connection con = getConexao();

        PreparedStatement comando = con.prepareStatement(
                "SELECT * FROM orcamento");

        ResultSet rs = comando.executeQuery();

        List<Orcamento> lista = new ArrayList<>();

        while (rs.next()) {

            Orcamento orc = new Orcamento();

            orc.setId_orcamento(rs.getInt("id_orcamento"));
            orc.setId_cliente(rs.getInt("id_cliente"));
            orc.setValor_orcamento(rs.getDouble("valor_orcamento"));

            lista.add(orc);
        }

        rs.close();
        comando.close();
        con.close();

        return lista;
    }
}