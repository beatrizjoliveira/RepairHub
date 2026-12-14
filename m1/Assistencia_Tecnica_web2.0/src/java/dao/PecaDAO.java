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
 * Padrão DAO para a tabela peca.
 * Depois de cadastrar, atualizar ou deletar uma peça, o valor do orçamento é recalculado.
 *
 * @author beatriz
 */
public class PecaDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    // transforma uma linha do ResultSet em Peca usando o Builder
    private Peca montar(ResultSet rs) throws SQLException {
        return new Peca.Builder()
                .idPeca(rs.getInt("id_peca"))
                .idOrcamento(rs.getInt("id_orcamento"))
                .tipo(rs.getString("tipo"))
                .quantidade(rs.getDouble("quantidade"))
                .nome(rs.getString("nome"))
                .unidadeMedida(rs.getString("unidade_medida"))
                .precoUnitario(rs.getDouble("preco_unitario"))
                .garantiaMeses(rs.getInt("garantia_meses"))
                .fornecedor(rs.getString("fornecedor"))
                .codigo(rs.getString("codigo"))
                .build();
    }

    // descobre a qual orçamento a peça pertence (0 se a peça não existir)
    private int buscarIdOrcamento(int idPeca) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "select id_orcamento from peca where id_peca = ?");
        comando.setInt(1, idPeca);
        ResultSet rs = comando.executeQuery();
        int id = rs.next() ? rs.getInt(1) : 0;
        rs.close();
        comando.close();
        con.close();
        return id;
    }

    public void cadastrar(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "insert into peca (id_orcamento, tipo, quantidade, nome, unidade_medida, preco_unitario, "
                + "garantia_meses, fornecedor, codigo) values (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        comando.setInt(1, pec.getId_orcamento());
        comando.setString(2, pec.getTipo());
        comando.setDouble(3, pec.getQuantidade());
        comando.setString(4, pec.getNome());
        comando.setString(5, pec.getUnidadeMedida());
        comando.setDouble(6, pec.getPrecoUnitario());
        comando.setInt(7, pec.getGarantiaMeses());
        comando.setString(8, pec.getFornecedor());
        comando.setString(9, pec.getCodigo());
        comando.execute();
        comando.close();
        con.close();
        // processo automatizado: atualiza o valor do orçamento
        new OrcamentoDAO().recalcularValor(pec.getId_orcamento());
    }

    public void deletar(Peca pec) throws ClassNotFoundException, SQLException {
        // precisa descobrir o orçamento ANTES de apagar a peça
        int idOrcamento = buscarIdOrcamento(pec.getId_peca());
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("delete from peca where id_peca = ?");
        comando.setInt(1, pec.getId_peca());
        comando.execute();
        comando.close();
        con.close();
        new OrcamentoDAO().recalcularValor(idOrcamento);
    }

    public void atualizar(Peca pec) throws ClassNotFoundException, SQLException {
        int idOrcamento = buscarIdOrcamento(pec.getId_peca());
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "update peca set tipo = ?, quantidade = ?, nome = ?, unidade_medida = ?, preco_unitario = ?, "
                + "garantia_meses = ?, fornecedor = ?, codigo = ? where id_peca = ?");
        comando.setString(1, pec.getTipo());
        comando.setDouble(2, pec.getQuantidade());
        comando.setString(3, pec.getNome());
        comando.setString(4, pec.getUnidadeMedida());
        comando.setDouble(5, pec.getPrecoUnitario());
        comando.setInt(6, pec.getGarantiaMeses());
        comando.setString(7, pec.getFornecedor());
        comando.setString(8, pec.getCodigo());
        comando.setInt(9, pec.getId_peca());
        comando.execute();
        comando.close();
        con.close();
        new OrcamentoDAO().recalcularValor(idOrcamento);
    }

    public Peca consultarById(Peca pec) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from peca where id_peca = ?");
        comando.setInt(1, pec.getId_peca());
        ResultSet rs = comando.executeQuery();
        // se não achar, devolve objeto vazio (id 0), como antes
        Peca p = new Peca();
        if (rs.next()) {
            p = montar(rs);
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
            lpec.add(montar(rs));
        }
        rs.close();
        comando.close();
        con.close();
        return lpec;
    }
}
