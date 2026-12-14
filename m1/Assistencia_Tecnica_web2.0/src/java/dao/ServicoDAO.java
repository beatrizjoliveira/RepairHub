package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Servico;
import util.FabricaConexao;

/**
 * Padrão DAO para a tabela servico.
 * Depois de cadastrar, atualizar ou deletar um serviço, o valor do orçamento é recalculado.
 *
 * @author beatriz
 */
public class ServicoDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    // transforma uma linha do ResultSet em Servico usando o Builder
    private Servico montar(ResultSet rs) throws SQLException {
        return new Servico.Builder()
                .idServico(rs.getInt("id_servico"))
                .idOrcamento(rs.getInt("id_orcamento"))
                .tipoDeServico(rs.getString("tipo_de_servico"))
                .descricao(rs.getString("descricao"))
                .preco(rs.getDouble("preco"))
                .tempoEstimadoHoras(rs.getDouble("tempo_estimado_horas"))
                .garantiaDias(rs.getInt("garantia_dias"))
                .tecnicoResponsavel(rs.getString("tecnico_responsavel"))
                .status(rs.getString("status"))
                .dataExecucao(rs.getDate("data_execucao"))
                .build();
    }

    // grava data ou NULL (data de execução é opcional)
    private void setDataOuNulo(PreparedStatement ps, int posicao, Date data) throws SQLException {
        if (data == null) {
            ps.setNull(posicao, Types.DATE);
        } else {
            ps.setDate(posicao, data);
        }
    }

    // descobre a qual orçamento o serviço pertence (0 se o serviço não existir)
    private int buscarIdOrcamento(int idServico) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "select id_orcamento from servico where id_servico = ?");
        comando.setInt(1, idServico);
        ResultSet rs = comando.executeQuery();
        int id = rs.next() ? rs.getInt(1) : 0;
        rs.close();
        comando.close();
        con.close();
        return id;
    }

    public void cadastrar(Servico ser) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "insert into servico (id_orcamento, tipo_de_servico, descricao, preco, tempo_estimado_horas, "
                + "garantia_dias, tecnico_responsavel, status, data_execucao) values (?,?,?,?,?,?,?,?,?)");
        comando.setInt(1, ser.getId_orcamento());
        comando.setString(2, ser.getTipo_de_servico());
        comando.setString(3, ser.getDescricao());
        comando.setDouble(4, ser.getPreco());
        comando.setDouble(5, ser.getTempoEstimadoHoras());
        comando.setInt(6, ser.getGarantiaDias());
        comando.setString(7, ser.getTecnicoResponsavel());
        comando.setString(8, ser.getStatus());
        setDataOuNulo(comando, 9, ser.getDataExecucao());
        comando.execute();
        comando.close();
        con.close();
        // processo automatizado: atualiza o valor do orçamento
        new OrcamentoDAO().recalcularValor(ser.getId_orcamento());
    }

    public void deletar(Servico ser) throws ClassNotFoundException, SQLException {
        // precisa descobrir o orçamento ANTES de apagar o serviço
        int idOrcamento = buscarIdOrcamento(ser.getId_servico());
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("delete from servico where id_servico = ?");
        comando.setInt(1, ser.getId_servico());
        comando.execute();
        comando.close();
        con.close();
        new OrcamentoDAO().recalcularValor(idOrcamento);
    }

    public void atualizar(Servico ser) throws ClassNotFoundException, SQLException {
        int idOrcamento = buscarIdOrcamento(ser.getId_servico());
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "update servico set tipo_de_servico = ?, descricao = ?, preco = ?, tempo_estimado_horas = ?, "
                + "garantia_dias = ?, tecnico_responsavel = ?, status = ?, data_execucao = ? where id_servico = ?");
        comando.setString(1, ser.getTipo_de_servico());
        comando.setString(2, ser.getDescricao());
        comando.setDouble(3, ser.getPreco());
        comando.setDouble(4, ser.getTempoEstimadoHoras());
        comando.setInt(5, ser.getGarantiaDias());
        comando.setString(6, ser.getTecnicoResponsavel());
        comando.setString(7, ser.getStatus());
        setDataOuNulo(comando, 8, ser.getDataExecucao());
        comando.setInt(9, ser.getId_servico());
        comando.execute();
        comando.close();
        con.close();
        new OrcamentoDAO().recalcularValor(idOrcamento);
    }

    public Servico consultarById(Servico ser) throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("select * from servico where id_servico = ?");
        comando.setInt(1, ser.getId_servico());
        ResultSet rs = comando.executeQuery();
        // se não achar, devolve objeto vazio (id 0), como antes
        Servico se = new Servico();
        if (rs.next()) {
            se = montar(rs);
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
            lser.add(montar(rs));
        }
        rs.close();
        comando.close();
        con.close();
        return lser;
    }
}
