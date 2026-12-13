package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Peca;
import util.FabricaConexao;

/**
 *
 * @author beatriz
 */
public class PecaDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    public void cadastrar(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // o INSERT só tinha 2 "?" (tipo, quantidade), mas o código passava 3
        // parâmetros (id incluso) -- faltava a coluna id_peca no SQL
        PreparedStatement comando = con.prepareStatement("insert into peca (id_orcamento,tipo,quantidade) values (?, ?, ?)");
        comando.setInt(1, pec.getId_orcamento());
        comando.setString(2, pec.getTipo());
        comando.setDouble(3, pec.getQuantidade());
        comando.execute();
        comando.close();
        con.close();
    }

    public void deletar(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("delete from peca where id_peca = ?");
        comando.setInt(1, pec.getId_peca());
        comando.execute();
        comando.close();
        con.close();
    }

    public void atualizar(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // era "update produtos ... where id = ?" (tabela/coluna erradas) e a
        // ordem dos parâmetros não batia com os "?" do SQL
        PreparedStatement comando = con.prepareStatement("update peca set tipo = ?, quantidade = ? where id_peca = ?");
        comando.setString(1, pec.getTipo());
        comando.setDouble(2, pec.getQuantidade());
        comando.setInt(3, pec.getId_peca());
        comando.execute();
        comando.close();
        con.close();
    }

    public Peca consultarById(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from peca where id_peca = ?");
        comando.setInt(1, pec.getId_peca());
        ResultSet rs = comando.executeQuery();
        Peca p = new Peca();
        if (rs.next()) {
            p.setId_peca(rs.getInt("id_peca"));
            p.setId_orcamento(rs.getInt("id_orcamento"));
            p.setTipo(rs.getString("tipo"));
            p.setQuantidade(rs.getDouble("quantidade"));
        }
        rs.close();
        comando.close();
        con.close();
        return p;
    }

    public List<Peca> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from peca");
        ResultSet rs = comando.executeQuery();
        List<Peca> lpec = new ArrayList<Peca>();
        while (rs.next()) {
            Peca pec = new Peca();
            pec.setId_peca(rs.getInt("id_peca"));
            pec.setId_orcamento(rs.getInt("id_orcamento"));
            pec.setTipo(rs.getString("tipo"));
            pec.setQuantidade(rs.getDouble("quantidade"));
            lpec.add(pec);
        }
        rs.close();
        comando.close();
        con.close();
        return lpec;
    }
}
