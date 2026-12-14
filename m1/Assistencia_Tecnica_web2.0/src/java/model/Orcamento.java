package model;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import util.Validador;

/**
 * Entidade Orcamento (10 atributos).
 * Relacionamentos: n:1 com Cliente (id_cliente) e 1:1 com Aparelho
 * (id_aparelho, UNIQUE no banco).
 * valorBruto e valor_orcamento NÃO são digitados: são calculados pelo
 * OrcamentoDAO.recalcularValor().
 * Padrão BUILDER: new Orcamento.Builder()...build().
 */
public class Orcamento {

    private static final List<String> STATUS_VALIDOS = Arrays.asList("ABERTO",
            "APROVADO", "RECUSADO", "CONCLUIDO");

    private int id_orcamento;
    private int id_cliente;
    private int id_aparelho;
    private double valorBruto;      // soma de serviços + peças (calculado)
    private double desconto;        // em percentual (0 a 100)
    private double valor_orcamento; // valor final, já com desconto (calculado)
    private Date dataCriacao;
    private Date dataValidade;
    private String status;
    private String observacoes;

    public Orcamento() {
    }

    private Orcamento(Builder b) {
        this.id_orcamento = b.id_orcamento;
        this.id_cliente = b.id_cliente;
        this.id_aparelho = b.id_aparelho;
        this.valorBruto = b.valorBruto;
        this.desconto = b.desconto;
        this.valor_orcamento = b.valor_orcamento;
        this.dataCriacao = b.dataCriacao;
        this.dataValidade = b.dataValidade;
        this.status = b.status;
        this.observacoes = b.observacoes;
    }

    /** Validação no servidor. Devolve a mensagem de erro, ou null se estiver tudo certo. */
    public String validar() {
        if (id_cliente <= 0 || id_aparelho <= 0) {
            return "Informe o ID do cliente e o ID do aparelho do orçamento.";
        }
        if (desconto < 0 || desconto > 100) {
            return "O desconto deve estar entre 0 e 100%.";
        }
        if (status == null || !STATUS_VALIDOS.contains(status)) {
            return "Status do orçamento inválido.";
        }
        if (Validador.maiorQue(observacoes, 255)) {
            return "As observações podem ter no máximo 255 caracteres.";
        }
        if (dataValidade != null && dataCriacao != null
                && dataValidade.before(dataCriacao)) {
            return "A validade não pode ser anterior à data de criação.";
        }
        return null;
    }

    public int getId_orcamento() {
        return id_orcamento;
    }

    public void setId_orcamento(int id_orcamento) {
        this.id_orcamento = id_orcamento;
    }

    public int getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(int id_cliente) {
        this.id_cliente = id_cliente;
    }

    public int getId_aparelho() {
        return id_aparelho;
    }

    public void setId_aparelho(int id_aparelho) {
        this.id_aparelho = id_aparelho;
    }

    public double getValorBruto() {
        return valorBruto;
    }

    public void setValorBruto(double valorBruto) {
        this.valorBruto = valorBruto;
    }

    public double getDesconto() {
        return desconto;
    }

    public void setDesconto(double desconto) {
        this.desconto = desconto;
    }

    public double getValor_orcamento() {
        return valor_orcamento;
    }

    public void setValor_orcamento(double valor_orcamento) {
        this.valor_orcamento = valor_orcamento;
    }

    public Date getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(Date dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Date getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(Date dataValidade) {
        this.dataValidade = dataValidade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    @Override
    public String toString() {
        return "Orcamento{" +
                "id_orcamento=" + id_orcamento +
                ", id_cliente=" + id_cliente +
                ", id_aparelho=" + id_aparelho +
                ", valorBruto=" + valorBruto +
                ", desconto=" + desconto +
                ", valor_orcamento=" + valor_orcamento +
                ", status=" + status +
                '}';
    }

    /** Builder do Orcamento. */
    public static class Builder {

        private int id_orcamento;
        private int id_cliente;
        private int id_aparelho;
        private double valorBruto;
        private double desconto;
        private double valor_orcamento;
        private Date dataCriacao;
        private Date dataValidade;
        private String status;
        private String observacoes;

        public Builder idOrcamento(int v) {
            this.id_orcamento = v;
            return this;
        }

        public Builder idCliente(int v) {
            this.id_cliente = v;
            return this;
        }

        public Builder idAparelho(int v) {
            this.id_aparelho = v;
            return this;
        }

        public Builder valorBruto(double v) {
            this.valorBruto = v;
            return this;
        }

        public Builder desconto(double v) {
            this.desconto = v;
            return this;
        }

        public Builder valorOrcamento(double v) {
            this.valor_orcamento = v;
            return this;
        }

        public Builder dataCriacao(Date v) {
            this.dataCriacao = v;
            return this;
        }

        public Builder dataValidade(Date v) {
            this.dataValidade = v;
            return this;
        }

        public Builder status(String v) {
            this.status = v;
            return this;
        }

        public Builder observacoes(String v) {
            this.observacoes = v;
            return this;
        }

        public Orcamento build() {
            return new Orcamento(this);
        }
    }
}
