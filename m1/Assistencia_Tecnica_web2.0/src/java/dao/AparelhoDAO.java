package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Aparelho;
import util.FabricaConexao;
public class AparelhoDAO {
    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }
    public void cadastrar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // o id_aparelho é AUTO_INCREMENT, então não entra no INSERT
        PreparedStatement comando = con.prepareStatement("INSERT INTO cadastro_aparelho (sistema_operacional, armazenamento, descricao_do_problema) VALUES (?, ?, ?)");
        comando.setString(1, ape.getSistemaOperacional());
        comando.setString(2, ape.getArmazenamento());
        comando.setString(3, ape.getDescricao_do_problema());
        comando.executeUpdate();
        comando.close();
        con.close();
    }
    public void deletar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("DELETE FROM cadastro_aparelho WHERE id_aparelho = ?");
        comando.setInt(1, ape.getId_aparelho());
        comando.executeUpdate();
        comando.close();
        con.close();
    }
    public void atualizar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // o id só aparece no WHERE (antes ele também era atualizado para o mesmo valor)
        PreparedStatement comando = con.prepareStatement("UPDATE cadastro_aparelho "
        + "SET sistema_operacional = ?, "
        + "armazenamento = ?, "

        + "descricao_do_problema = ? "
        + "WHERE id_aparelho = ?");
        comando.setString(1, ape.getSistemaOperacional());
        comando.setString(2, ape.getArmazenamento());
        comando.setString(3, ape.getDescricao_do_problema());
        comando.setInt(4, ape.getId_aparelho());
        comando.executeUpdate();
        comando.close();
        con.close();
    }
    public Aparelho consultarById(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("SELECT * FROM cadastro_aparelho WHERE id_aparelho = ?");
        comando.setInt(1, ape.getId_aparelho());
        ResultSet rs = comando.executeQuery();
        Aparelho resultado = null;
        if (rs.next()) {
            resultado = new Aparelho();
            resultado.setId_aparelho(rs.getInt("id_aparelho"));
            resultado.setSistemaOperacional(rs.getString("sistema_operacional"));
            resultado.setArmazenamento(rs.getString("armazenamento"));
            resultado.setDescricao_do_problema(rs.getString("descricao_do_problema"));

        }
        rs.close();
        comando.close();
        con.close();
        return resultado;
    }
    public List<Aparelho> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("SELECT * FROM cadastro_aparelho");
        ResultSet rs = comando.executeQuery();
        List<Aparelho> lista = new ArrayList<>();
        while (rs.next()) {
            Aparelho ape = new Aparelho();
            ape.setId_aparelho(rs.getInt("id_aparelho"));
            ape.setSistemaOperacional(rs.getString("sistema_operacional"));
            ape.setArmazenamento(rs.getString("armazenamento"));
            ape.setDescricao_do_problema(rs.getString("descricao_do_problema"));
            lista.add(ape);
        }
        rs.close();
        comando.close();
        con.close();

        return lista;
    }
}
