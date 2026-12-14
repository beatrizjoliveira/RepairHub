package model;

import util.Validador;

/**
 * Entidade Peca (10 atributos). Relacionamento n:1 com Orcamento (id_orcamento).
 * Padrão BUILDER: new Peca.Builder()...build().
 */
public class Peca {

    private int id_peca;
    private int id_orcamento;
    private String tipo;
    private double quantidade;
    private String nome;
    private String unidadeMedida;
    private double precoUnitario;
    private int garantiaMeses;
    private String fornecedor;
    private String codigo;

    public Peca() {
    }

    private Peca(Builder b) {
        this.id_peca = b.id_peca;
        this.id_orcamento = b.id_orcamento;
        this.tipo = b.tipo;
        this.quantidade = b.quantidade;
        this.nome = b.nome;
        this.unidadeMedida = b.unidadeMedida;
        this.precoUnitario = b.precoUnitario;
        this.garantiaMeses = b.garantiaMeses;
        this.fornecedor = b.fornecedor;
        this.codigo = b.codigo;
    }

    /** Validação no servidor. Devolve a mensagem de erro, ou null se estiver tudo certo. */
    public String validar() {
        if (Validador.vazio(tipo) || Validador.vazio(nome)) {
            return "Informe o tipo e o nome da peça.";
        }
        if (quantidade <= 0 || quantidade > 100) {
            return "A quantidade deve ser maior que zero (máximo 100).";
        }
        if (precoUnitario < 0 || precoUnitario > 99999.99) {
            return "O preço unitário deve estar entre 0 e 99999,99.";
        }
        if (garantiaMeses < 0 || garantiaMeses > 60) {
            return "A garantia deve estar entre 0 e 60 meses.";
        }
        if (Validador.maiorQue(tipo, 100) || Validador.maiorQue(nome, 100)
                || Validador.maiorQue(unidadeMedida, 20)
                || Validador.maiorQue(fornecedor, 100)
                || Validador.maiorQue(codigo, 30)) {
            return "Algum campo excedeu o tamanho máximo permitido.";
        }
        return null;
    }

    public int getId_peca() {
        return id_peca;
    }

    public void setId_peca(int id_peca) {
        this.id_peca = id_peca;
    }

    public int getId_orcamento() {
        return id_orcamento;
    }

    public void setId_orcamento(int id_orcamento) {
        this.id_orcamento = id_orcamento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        this.garantiaMeses = garantiaMeses;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /** Builder da Peca. */
    public static class Builder {

        private int id_peca;
        private int id_orcamento;
        private String tipo;
        private double quantidade;
        private String nome;
        private String unidadeMedida;
        private double precoUnitario;
        private int garantiaMeses;
        private String fornecedor;
        private String codigo;

        public Builder idPeca(int v) {
            this.id_peca = v;
            return this;
        }

        public Builder idOrcamento(int v) {
            this.id_orcamento = v;
            return this;
        }

        public Builder tipo(String v) {
            this.tipo = v;
            return this;
        }

        public Builder quantidade(double v) {
            this.quantidade = v;
            return this;
        }

        public Builder nome(String v) {
            this.nome = v;
            return this;
        }

        public Builder unidadeMedida(String v) {
            this.unidadeMedida = v;
            return this;
        }

        public Builder precoUnitario(double v) {
            this.precoUnitario = v;
            return this;
        }

        public Builder garantiaMeses(int v) {
            this.garantiaMeses = v;
            return this;
        }

        public Builder fornecedor(String v) {
            this.fornecedor = v;
            return this;
        }

        public Builder codigo(String v) {
            this.codigo = v;
            return this;
        }

        public Peca build() {
            return new Peca(this);
        }
    }
}
