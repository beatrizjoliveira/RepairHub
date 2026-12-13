/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to
 * change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this
 * template
 */
package dao;

import model.Servico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.FabricaConexao;
/**
 * 
 * @author beatriz
 */
public class ServicoDAO {
    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }
    public void cadastrar(Servico ser) throws ClassNotFoundException, SQLException
    {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("insert into servico (id_orcamento,tipo_de_servico) values (?,?)");
        comando.setInt(1, ser.getId_orcamento());
        comando.setString(2, ser.getTipo_de_servico());

        comando.execute();
        comando.close();
        con.close();
    }
    public void deletar(Servico ser) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("delete from servico where id_servico = ?");
        comando.setInt(1, ser.getId_servico());
        comando.execute();
        comando.close();
        con.close();
    }
    public void atualizar(Servico ser) throws ClassNotFoundException, SQLException
    {
        Connection con = getConexao();
        // a ordem dos parametros estava trocada: a coluna tipo_de_servico
        // (String) recebia o id (int) por engano
        PreparedStatement comando = con.prepareStatement("update servico set tipo_de_servico = ? where id_servico = ?");
        comando.setString(1, ser.getTipo_de_servico());
        comando.setInt(2, ser.getId_servico());
        comando.execute();
        comando.close();
        con.close();
    }
    public Servico consultarById(Servico ser) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from servico where id_servico = ?");
        comando.setInt(1, ser.getId_servico());
        ResultSet rs = comando.executeQuery();
        Servico se = new Servico();
        if (rs.next()) {
            se.setId_servico (rs.getInt("id_servico"));
            se.setId_orcamento (rs.getInt("id_orcamento"));

            se.setTipo_de_servico (rs.getString("tipo_de_servico"));
        }
        rs.close();
        comando.close();
        con.close();
        return se;

    }
    public List<Servico> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from servico");
        ResultSet rs = comando.executeQuery();
        List<Servico> lser = new ArrayList<Servico>();
        while (rs.next()) {
            Servico ser = new Servico();
            ser.setId_servico (rs.getInt("id_servico"));
            ser.setId_orcamento (rs.getInt("id_orcamento"));
            ser.setTipo_de_servico (rs.getString("tipo_de_servico"));
            lser.add(ser);
        }
        rs.close();
        comando.close();
        con.close();
        return lser;
    }
}
