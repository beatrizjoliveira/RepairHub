/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author beatriz
 */
public class Servico {
  private int id_servico;
  private int id_orcamento;
  private String tipo_de_servico;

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
    
}
