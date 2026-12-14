package model;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import util.Validador;

/**
 * Entidade Servico (10 atributos). Relacionamento n:1 com Orcamento (id_orcamento).
 * Padrão BUILDER: new Servico.Builder()...build().
 *
 * @author beatriz
 */
public class Servico {

    private static final List<String> STATUS_VALIDOS =
            Arrays.asList("PENDENTE", "EM_ANDAMENTO", "CONCLUIDO");

    private int id_servico;
    private int id_orcamento;
    private String tipo_de_servico;
    private String descricao;
    private double preco;
    private double tempoEstimadoHoras;
    private int garantiaDias;
    private String tecnicoResponsavel;
    private String status;
    private Date dataExecucao;

    public Servico() {
    }

    private Servico(Builder b) {
        this.id_servico = b.id_servico;
        this.id_orcamento = b.id_orcamento;
        this.tipo_de_servico = b.tipo_de_servico;
        this.descricao = b.descricao;
        this.preco = b.preco;
        this.tempoEstimadoHoras = b.tempoEstimadoHoras;
        this.garantiaDias = b.garantiaDias;
        this.tecnicoResponsavel = b.tecnicoResponsavel;
        this.status = b.status;
        this.dataExecucao = b.dataExecucao;
    }

    /** Validação no servidor. Devolve a mensagem de erro, ou null se estiver tudo certo. */
    public String validar() {
        if (Validador.vazio(tipo_de_servico)) {
            return "Informe o tipo de serviço.";
        }
        if (Validador.vazio(tecnicoResponsavel)) {
            return "Informe o técnico responsável.";
        }
        if (preco < 0 || preco > 99999.99) {
            return "O preço deve estar entre 0 e 99999,99.";
        }
        if (tempoEstimadoHoras < 0 || tempoEstimadoHoras > 999) {
            return "O tempo estimado deve estar entre 0 e 999 horas.";
        }
        if (garantiaDias < 0 || garantiaDias > 3650) {
            return "A garantia deve estar entre 0 e 3650 dias.";
        }
        if (status == null || !STATUS_VALIDOS.contains(status)) {
            return "Status do serviço inválido.";
        }
        if (Validador.maiorQue(tipo_de_servico, 100)
                || Validador.maiorQue(descricao, 255)
                || Validador.maiorQue(tecnicoResponsavel, 100)) {
            return "Algum campo excedeu o tamanho máximo permitido.";
        }
        return null;
    }

    public void setId_servico(int id_servico) {
        this.id_servico = id_servico;
    }

    public int getId_servico() {
        return id_servico;
    }

    public void setId_orcamento(int id_orcamento) {
        this.id_orcamento = id_orcamento;
    }

    public int getId_orcamento() {
        return id_orcamento;
    }

    public void setTipo_de_servico(String tipo_de_servico) {
        this.tipo_de_servico = tipo_de_servico;
    }

    public String getTipo_de_servico() {
        return tipo_de_servico;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public double getTempoEstimadoHoras() {
        return tempoEstimadoHoras;
    }

    public void setTempoEstimadoHoras(double tempoEstimadoHoras) {
        this.tempoEstimadoHoras = tempoEstimadoHoras;
    }

    public int getGarantiaDias() {
        return garantiaDias;
    }

    public void setGarantiaDias(int garantiaDias) {
        this.garantiaDias = garantiaDias;
    }

    public String getTecnicoResponsavel() {
        return tecnicoResponsavel;
    }

    public void setTecnicoResponsavel(String tecnicoResponsavel) {
        this.tecnicoResponsavel = tecnicoResponsavel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getDataExecucao() {
        return dataExecucao;
    }

    public void setDataExecucao(Date dataExecucao) {
        this.dataExecucao = dataExecucao;
    }

    /** Builder do Servico. */
    public static class Builder {

        private int id_servico;
        private int id_orcamento;
        private String tipo_de_servico;
        private String descricao;
        private double preco;
        private double tempoEstimadoHoras;
        private int garantiaDias;
        private String tecnicoResponsavel;
        private String status;
        private Date dataExecucao;

        public Builder idServico(int v) {
            this.id_servico = v;
            return this;
        }

        public Builder idOrcamento(int v) {
            this.id_orcamento = v;
            return this;
        }

        public Builder tipoDeServico(String v) {
            this.tipo_de_servico = v;
            return this;
        }

        public Builder descricao(String v) {
            this.descricao = v;
            return this;
        }

        public Builder preco(double v) {
            this.preco = v;
            return this;
        }

        public Builder tempoEstimadoHoras(double v) {
            this.tempoEstimadoHoras = v;
            return this;
        }

        public Builder garantiaDias(int v) {
            this.garantiaDias = v;
            return this;
        }

        public Builder tecnicoResponsavel(String v) {
            this.tecnicoResponsavel = v;
            return this;
        }

        public Builder status(String v) {
            this.status = v;
            return this;
        }

        public Builder dataExecucao(Date v) {
            this.dataExecucao = v;
            return this;
        }

        public Servico build() {
            return new Servico(this);
        }
    }
}
