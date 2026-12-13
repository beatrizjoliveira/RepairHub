package umc.devapp.assistencia.dominio.aparelho;

import java.time.LocalDate;
import umc.devapp.assistencia.dominio.Entidade;
import umc.devapp.assistencia.dominio.Validacao;

/** Um aparelho pertence a exatamente um orçamento (1:1). Criado pelo Builder. */
public class Aparelho extends Entidade {

    private final String sistemaOperacional;
    private final String armazenamento;
    private final Imei imei;
    private final String cor;
    private final String numeroDeSerie;
    private final String defeitoRelatado;
    private final String estadoFisico;
    private final String acessoriosEntregues;
    private final LocalDate dataEntrada;
    private final String observacoes;

    private Aparelho(Builder builder) {
        this.sistemaOperacional = builder.sistemaOperacional;
        this.armazenamento = builder.armazenamento;
        this.imei = builder.imei;
        this.cor = builder.cor;
        this.numeroDeSerie = builder.numeroDeSerie;
        this.defeitoRelatado = builder.defeitoRelatado;
        this.estadoFisico = builder.estadoFisico;
        this.acessoriosEntregues = builder.acessoriosEntregues;
        this.dataEntrada = builder.dataEntrada;
        this.observacoes = builder.observacoes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getSistemaOperacional() { return sistemaOperacional; }
    public String getArmazenamento() { return armazenamento; }
    public Imei getImei() { return imei; }
    public String getCor() { return cor; }
    public String getNumeroDeSerie() { return numeroDeSerie; }
    public String getDefeitoRelatado() { return defeitoRelatado; }
    public String getEstadoFisico() { return estadoFisico; }
    public String getAcessoriosEntregues() { return acessoriosEntregues; }
    public LocalDate getDataEntrada() { return dataEntrada; }
    public String getObservacoes() { return observacoes; }

    /** Builder (classe interna, interface fluente). Obrigatórios: sistema operacional, armazenamento, IMEI e defeito. */
    public static class Builder {

        private String sistemaOperacional;
        private String armazenamento;
        private Imei imei;
        private String cor = "";
        private String numeroDeSerie = "";
        private String defeitoRelatado;
        private String estadoFisico = "";
        private String acessoriosEntregues = "";
        private LocalDate dataEntrada = LocalDate.now();
        private String observacoes = "";

        public Builder sistemaOperacional(String valor) { this.sistemaOperacional = valor; return this; }
        public Builder armazenamento(String valor) { this.armazenamento = valor; return this; }
        public Builder imei(Imei valor) { this.imei = valor; return this; }
        public Builder cor(String valor) { this.cor = valor; return this; }
        public Builder numeroDeSerie(String valor) { this.numeroDeSerie = valor; return this; }
        public Builder defeitoRelatado(String valor) { this.defeitoRelatado = valor; return this; }
        public Builder estadoFisico(String valor) { this.estadoFisico = valor; return this; }
        public Builder acessorios(String valor) { this.acessoriosEntregues = valor; return this; }
        public Builder entregueEm(LocalDate valor) { this.dataEntrada = valor; return this; }
        public Builder observacoes(String valor) { this.observacoes = valor; return this; }

        public Aparelho constroi() {
            this.sistemaOperacional = Validacao.textoObrigatorio(sistemaOperacional, "sistema operacional");
            this.armazenamento = Validacao.textoObrigatorio(armazenamento, "armazenamento");
            Validacao.obrigatorio(imei, "imei");
            this.defeitoRelatado = Validacao.textoObrigatorio(defeitoRelatado, "defeito relatado");
            Validacao.obrigatorio(dataEntrada, "data de entrada");
            return new Aparelho(this);
        }
    }
}
