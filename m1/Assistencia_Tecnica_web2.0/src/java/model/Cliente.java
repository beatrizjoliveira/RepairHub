package model;

import java.sql.Date;
import util.Validador;

/**
 * Entidade Cliente (10 atributos).
 * Padrão BUILDER: use new Cliente.Builder().nome("...").build() para montar o objeto.
 */
public class Cliente {

    private int id_cliente;
    private String nome;
    private String telefone;
    private String email;
    private String bairro;
    private String endereco;
    private String cidade;
    private String estado;
    private String cep;
    private Date dataCadastro;

    public Cliente() {
    }

    // construtor privado: só o Builder cria o objeto por aqui
    private Cliente(Builder b) {
        this.id_cliente = b.id_cliente;
        this.nome = b.nome;
        this.telefone = b.telefone;
        this.email = b.email;
        this.bairro = b.bairro;
        this.endereco = b.endereco;
        this.cidade = b.cidade;
        this.estado = b.estado;
        this.cep = b.cep;
        this.dataCadastro = b.dataCadastro;
    }

    /** Validação no servidor. Devolve a mensagem de erro, ou null se estiver tudo certo. */
    public String validar() {
        if (Validador.vazio(nome) || Validador.vazio(telefone)) {
            return "Informe o nome e o telefone do cliente.";
        }
        if (Validador.vazio(endereco) || Validador.vazio(cidade)) {
            return "Informe o endereço e a cidade do cliente.";
        }
        if (Validador.vazio(bairro)) {
            return "Informe o bairro do cliente.";
        }
        if (cep == null || cep.length() != 8) {
            return "CEP inválido: informe 8 dígitos.";
        }
        if (estado == null || !estado.matches("[A-Z]{2}")) {
            return "Estado inválido: use a sigla com 2 letras (ex.: SP).";
        }
        if (!Validador.vazio(email) && !email.matches("[^@\\s]+@[^@\\s]+")) {
            return "E-mail inválido.";
        }
        if (Validador.maiorQue(nome, 100) || Validador.maiorQue(telefone, 20)
                || Validador.maiorQue(email, 100) || Validador.maiorQue(bairro, 80)
                || Validador.maiorQue(endereco, 150)
                || Validador.maiorQue(cidade, 80)) {
            return "Algum campo excedeu o tamanho máximo permitido.";
        }
        return null;
    }

    public int getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(int id_cliente) {
        this.id_cliente = id_cliente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public Date getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(Date dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    /** Builder: cada método preenche um campo e devolve o próprio Builder (encadeamento). */
    public static class Builder {

        private int id_cliente;
        private String nome;
        private String telefone;
        private String email;
        private String bairro;
        private String endereco;
        private String cidade;
        private String estado;
        private String cep;
        private Date dataCadastro;

        public Builder idCliente(int v) {
            this.id_cliente = v;
            return this;
        }

        public Builder nome(String v) {
            this.nome = v;
            return this;
        }

        public Builder telefone(String v) {
            this.telefone = v;
            return this;
        }

        public Builder email(String v) {
            this.email = v;
            return this;
        }

        public Builder bairro(String v) {
            this.bairro = v;
            return this;
        }

        public Builder endereco(String v) {
            this.endereco = v;
            return this;
        }

        public Builder cidade(String v) {
            this.cidade = v;
            return this;
        }

        public Builder estado(String v) {
            this.estado = v;
            return this;
        }

        public Builder cep(String v) {
            this.cep = v;
            return this;
        }

        public Builder dataCadastro(Date v) {
            this.dataCadastro = v;
            return this;
        }

        public Cliente build() {
            return new Cliente(this);
        }
    }
}
