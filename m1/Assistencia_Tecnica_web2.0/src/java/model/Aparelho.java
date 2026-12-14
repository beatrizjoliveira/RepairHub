package model;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import util.Validador;

/**
 * Entidade Aparelho (10 atributos). Mantém sistemaOperacional e armazenamento.
 * Padrão BUILDER: new Aparelho.Builder()...build().
 */
public class Aparelho {

    private static final List<String> CONSERVACAO_VALIDA =
            Arrays.asList("Excelente", "Bom", "Regular", "Ruim");

    private int id_aparelho;
    private String sistemaOperacional;
    private String armazenamento;
    private String descricao_do_problema;
    private String imei;
    private String cor;
    private String estadoConservacao;
    private String acessorios;
    private Date dataEntrada;
    private String numeroSerie;

    public Aparelho() {
    }

    private Aparelho(Builder b) {
        this.id_aparelho = b.id_aparelho;
        this.sistemaOperacional = b.sistemaOperacional;
        this.armazenamento = b.armazenamento;
        this.descricao_do_problema = b.descricao_do_problema;
        this.imei = b.imei;
        this.cor = b.cor;
        this.estadoConservacao = b.estadoConservacao;
        this.acessorios = b.acessorios;
        this.dataEntrada = b.dataEntrada;
        this.numeroSerie = b.numeroSerie;
    }

    /** Validação no servidor. Devolve a mensagem de erro, ou null se estiver tudo certo. */
    public String validar() {
        if (Validador.vazio(sistemaOperacional)
                || Validador.vazio(armazenamento) || Validador.vazio(descricao_do_problema)) {
            return "Informe o sistema operacional, o armazenamento e o defeito/avaliação.";
        }
        if (Validador.vazio(cor)) {
            return "Informe a cor do aparelho.";
        }
        if (imei == null || imei.length() != 15) {
            return "IMEI inválido: informe 15 dígitos.";
        }
        if (estadoConservacao == null
                || !CONSERVACAO_VALIDA.contains(estadoConservacao)) {
            return "Estado de conservação inválido.";
        }
        if (Validador.maiorQue(sistemaOperacional, 50)
                || Validador.maiorQue(armazenamento, 30)
                || Validador.maiorQue(descricao_do_problema, 255)
                || Validador.maiorQue(cor, 30)
                || Validador.maiorQue(acessorios, 150)
                || Validador.maiorQue(numeroSerie, 50)) {
            return "Algum campo excedeu o tamanho máximo permitido.";
        }
        return null;
    }

    public int getId_aparelho() {
        return id_aparelho;
    }

    public void setId_aparelho(int id_aparelho) {
        this.id_aparelho = id_aparelho;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    public String getArmazenamento() {
        return armazenamento;
    }

    public void setArmazenamento(String armazenamento) {
        this.armazenamento = armazenamento;
    }

    public String getDescricao_do_problema() {
        return descricao_do_problema;
    }

    public void setDescricao_do_problema(String descricao_do_problema) {
        this.descricao_do_problema = descricao_do_problema;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }

    public void setEstadoConservacao(String estadoConservacao) {
        this.estadoConservacao = estadoConservacao;
    }

    public String getAcessorios() {
        return acessorios;
    }

    public void setAcessorios(String acessorios) {
        this.acessorios = acessorios;
    }

    public Date getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(Date dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    /** Builder do Aparelho. */
    public static class Builder {

        private int id_aparelho;
        private String sistemaOperacional;
        private String armazenamento;
        private String descricao_do_problema;
        private String imei;
        private String cor;
        private String estadoConservacao;
        private String acessorios;
        private Date dataEntrada;
        private String numeroSerie;

        public Builder idAparelho(int v) {
            this.id_aparelho = v;
            return this;
        }

        public Builder sistemaOperacional(String v) {
            this.sistemaOperacional = v;
            return this;
        }

        public Builder armazenamento(String v) {
            this.armazenamento = v;
            return this;
        }

        public Builder descricaoDoProblema(String v) {
            this.descricao_do_problema = v;
            return this;
        }

        public Builder imei(String v) {
            this.imei = v;
            return this;
        }

        public Builder cor(String v) {
            this.cor = v;
            return this;
        }

        public Builder estadoConservacao(String v) {
            this.estadoConservacao = v;
            return this;
        }

        public Builder acessorios(String v) {
            this.acessorios = v;
            return this;
        }

        public Builder dataEntrada(Date v) {
            this.dataEntrada = v;
            return this;
        }

        public Builder numeroSerie(String v) {
            this.numeroSerie = v;
            return this;
        }

        public Aparelho build() {
            return new Aparelho(this);
        }
    }
}
