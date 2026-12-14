package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Aparelho;
import util.FabricaConexao;

/** Padrão DAO: acesso ao banco da tabela cadastro_aparelho. */
public class AparelhoDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    // transforma uma linha do ResultSet em Aparelho usando o Builder
    private Aparelho montar(ResultSet rs) throws SQLException {
        return new Aparelho.Builder()
                .idAparelho(rs.getInt("id_aparelho"))
                .sistemaOperacional(rs.getString("sistema_operacional"))
                .armazenamento(rs.getString("armazenamento"))
                .descricaoDoProblema(rs.getString("descricao_do_problema"))
                .imei(rs.getString("imei"))
                .cor(rs.getString("cor"))
                .estadoConservacao(rs.getString("estado_conservacao"))
                .acessorios(rs.getString("acessorios"))
                .dataEntrada(rs.getDate("data_entrada"))
                .numeroSerie(rs.getString("numero_serie"))
                .build();
    }

    public void cadastrar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // o id_aparelho é AUTO_INCREMENT, então não entra no INSERT
        PreparedStatement comando = con.prepareStatement(
                "INSERT INTO cadastro_aparelho (sistema_operacional, armazenamento, descricao_do_problema, "
                + "imei, cor, estado_conservacao, acessorios, data_entrada, numero_serie) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        comando.setString(1, ape.getSistemaOperacional());
        comando.setString(2, ape.getArmazenamento());
        comando.setString(3, ape.getDescricao_do_problema());
        comando.setString(4, ape.getImei());
        comando.setString(5, ape.getCor());
        comando.setString(6, ape.getEstadoConservacao());
        comando.setString(7, ape.getAcessorios());
        comando.setDate(8, ape.getDataEntrada());
        comando.setString(9, ape.getNumeroSerie());
        comando.executeUpdate();
        comando.close();
        con.close();
    }

    public void deletar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "DELETE FROM cadastro_aparelho WHERE id_aparelho = ?");
        comando.setInt(1, ape.getId_aparelho());
        comando.executeUpdate();
        comando.close();
        con.close();
    }

    public void atualizar(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        // o id só aparece no WHERE; a data de entrada não muda na atualização
        PreparedStatement comando = con.prepareStatement(
                "UPDATE cadastro_aparelho "
                + "SET sistema_operacional = ?, "
                + "armazenamento = ?, "
                + "descricao_do_problema = ?, "
                + "imei = ?, "
                + "cor = ?, "
                + "estado_conservacao = ?, "
                + "acessorios = ?, "
                + "numero_serie = ? "
                + "WHERE id_aparelho = ?");
        comando.setString(1, ape.getSistemaOperacional());
        comando.setString(2, ape.getArmazenamento());
        comando.setString(3, ape.getDescricao_do_problema());
        comando.setString(4, ape.getImei());
        comando.setString(5, ape.getCor());
        comando.setString(6, ape.getEstadoConservacao());
        comando.setString(7, ape.getAcessorios());
        comando.setString(8, ape.getNumeroSerie());
        comando.setInt(9, ape.getId_aparelho());
        comando.executeUpdate();
        comando.close();
        con.close();
    }

    public Aparelho consultarById(Aparelho ape) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "SELECT * FROM cadastro_aparelho WHERE id_aparelho = ?");
        comando.setInt(1, ape.getId_aparelho());
        ResultSet rs = comando.executeQuery();
        Aparelho resultado = null;
        if (rs.next()) {
            resultado = montar(rs);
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
            lista.add(montar(rs));
        }
        rs.close();
        comando.close();
        con.close();
        return lista;
    }
}
