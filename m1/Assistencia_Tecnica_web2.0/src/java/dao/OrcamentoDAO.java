package dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Orcamento;
import util.FabricaConexao;

/**
 * Padrão DAO para a tabela orcamento.
 * Também contém o PROCESSO DE NEGÓCIO AUTOMATIZADO: recalcularValor(),
 * que calcula o valor do orçamento somando serviços e peças e aplicando o desconto.
 */
public class OrcamentoDAO {

    public static Connection getConexao() throws ClassNotFoundException, SQLException {
        return FabricaConexao.getConexaoMySQL();
    }

    // transforma uma linha do ResultSet em Orcamento usando o Builder
    private Orcamento montar(ResultSet rs) throws SQLException {
        return new Orcamento.Builder()
                .idOrcamento(rs.getInt("id_orcamento"))
                .idCliente(rs.getInt("id_cliente"))
                .idAparelho(rs.getInt("id_aparelho"))
                .valorBruto(rs.getDouble("valor_bruto"))
                .desconto(rs.getDouble("desconto"))
                .valorOrcamento(rs.getDouble("valor_orcamento"))
                .dataCriacao(rs.getDate("data_criacao"))
                .dataValidade(rs.getDate("data_validade"))
                .status(rs.getString("status"))
                .observacoes(rs.getString("observacoes"))
                .build();
    }

    // grava data ou NULL (data de validade é opcional no banco)
    private void setDataOuNulo(PreparedStatement ps, int posicao, Date data) throws SQLException {
        if (data == null) {
            ps.setNull(posicao, Types.DATE);
        } else {
            ps.setDate(posicao, data);
        }
    }

    public void cadastrar(Orcamento orc) throws ClassNotFoundException, SQLException, IOException {
        if (orc.getId_cliente() <= 0) {
            throw new IllegalArgumentException("ID do cliente inválido.");
        }
        if (orc.getId_aparelho() <= 0) {
            throw new IllegalArgumentException("ID do aparelho inválido.");
        }
        Connection con = getConexao();
        // o orçamento nasce com valor 0: o valor é calculado quando serviços/peças forem adicionados
        PreparedStatement comando = con.prepareStatement(
                "INSERT INTO orcamento (id_cliente, id_aparelho, valor_bruto, desconto, valor_orcamento, "
                + "data_criacao, data_validade, status, observacoes) VALUES (?, ?, 0, ?, 0, ?, ?, ?, ?)");
        comando.setInt(1, orc.getId_cliente());
        comando.setInt(2, orc.getId_aparelho());
        comando.setDouble(3, orc.getDesconto());
        comando.setDate(4, orc.getDataCriacao());
        setDataOuNulo(comando, 5, orc.getDataValidade());
        comando.setString(6, orc.getStatus());
        comando.setString(7, orc.getObservacoes());
        comando.executeUpdate();
        comando.close();
        con.close();
    }

    public void deletar(Orcamento orc) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "DELETE FROM orcamento WHERE id_orcamento = ?");
        comando.setInt(1, orc.getId_orcamento());
        comando.executeUpdate();
        comando.close();
        con.close();
    }

    public void atualizar(Orcamento orc) throws ClassNotFoundException, SQLException, IOException {
        Connection con = getConexao();
        // o valor NÃO é atualizado aqui: ele é recalculado logo abaixo
        PreparedStatement comando = con.prepareStatement(
                "UPDATE orcamento "
                + "SET id_cliente = ?, id_aparelho = ?, desconto = ?, data_validade = ?, "
                + "status = ?, observacoes = ? "
                + "WHERE id_orcamento = ?");
        comando.setInt(1, orc.getId_cliente());
        comando.setInt(2, orc.getId_aparelho());
        comando.setDouble(3, orc.getDesconto());
        setDataOuNulo(comando, 4, orc.getDataValidade());
        comando.setString(5, orc.getStatus());
        comando.setString(6, orc.getObservacoes());
        comando.setInt(7, orc.getId_orcamento());
        comando.executeUpdate();
        comando.close();
        con.close();
        // o desconto pode ter mudado, então o valor final precisa ser recalculado
        recalcularValor(orc.getId_orcamento());
    }

    public Orcamento consultarById(Orcamento orc) throws ClassNotFoundException, SQLException {
        // processo automatizado: o valor é recalculado a cada consulta do orçamento
        recalcularValor(orc.getId_orcamento());
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement(
                "SELECT * FROM orcamento WHERE id_orcamento = ?");
        comando.setInt(1, orc.getId_orcamento());
        ResultSet rs = comando.executeQuery();
        // se não achar, devolve objeto vazio (id 0), como antes
        Orcamento resultado = new Orcamento();
        if (rs.next()) {
            resultado = montar(rs);
        }
        rs.close();
        comando.close();
        con.close();
        return resultado;
    }

    public List<Orcamento> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = getConexao();
        PreparedStatement comando = con.prepareStatement("SELECT * FROM orcamento");
        ResultSet rs = comando.executeQuery();
        List<Orcamento> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(montar(rs));
        }
        rs.close();
        comando.close();
        con.close();
        return lista;
    }

    /**
     * PROCESSO DE NEGÓCIO AUTOMATIZADO.
     * valor bruto = soma dos preços dos serviços + soma (quantidade x preço unitário) das peças
     * valor final = valor bruto - desconto (em %)
     * É chamado pelos DAOs de Serviço e Peça (cadastrar/atualizar/deletar),
     * ao atualizar o orçamento e ao consultá-lo por ID.
     */
    public void recalcularValor(int idOrcamento) throws ClassNotFoundException, SQLException {
        if (idOrcamento <= 0) {
            return;
        }
        Connection con = getConexao();
        try {
            double totalServicos = lerValor(con,
                    "SELECT COALESCE(SUM(preco), 0) FROM servico WHERE id_orcamento = ?", idOrcamento);
            double totalPecas = lerValor(con,
                    "SELECT COALESCE(SUM(quantidade * preco_unitario), 0) FROM peca WHERE id_orcamento = ?",
                    idOrcamento);
            double desconto = lerValor(con,
                    "SELECT desconto FROM orcamento WHERE id_orcamento = ?", idOrcamento);
            double bruto = arredondar(totalServicos + totalPecas);
            double final_ = arredondar(bruto - (bruto * desconto / 100.0));
            PreparedStatement upd = con.prepareStatement(
                    "UPDATE orcamento SET valor_bruto = ?, valor_orcamento = ? WHERE id_orcamento = ?");
            upd.setDouble(1, bruto);
            upd.setDouble(2, final_);
            upd.setInt(3, idOrcamento);
            upd.executeUpdate();
            upd.close();
        } finally {
            con.close();
        }
    }

    // duas casas decimais, como dinheiro
    private double arredondar(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // executa um SELECT que devolve um número e retorna esse número (0 se não houver linha)
    private double lerValor(Connection con, String sql, int idOrcamento) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idOrcamento);
        ResultSet rs = ps.executeQuery();
        double valor = rs.next() ? rs.getDouble(1) : 0;
        rs.close();
        ps.close();
        return valor;
    }
}
