package model;

public class Orcamento {

    private int id_orcamento;
    private int id_cliente;
    private double valor_orcamento;

    public Orcamento() {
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

    public double getValor_orcamento() {
        return valor_orcamento;
    }

    public void setValor_orcamento(double valor_orcamento) {
        this.valor_orcamento = valor_orcamento;
    }

    @Override
    public String toString() {
        return "Orcamento{" +
               "id_orcamento=" + id_orcamento +
               ", id_cliente=" + id_cliente +
               ", valor_orcamento=" + valor_orcamento +
               '}';
    }
}