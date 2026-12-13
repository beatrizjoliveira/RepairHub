package model;
public class Aparelho {
    private int id_aparelho;
    private String sistemaOperacional;
    private String armazenamento;
    private String descricao_do_problema;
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
}
