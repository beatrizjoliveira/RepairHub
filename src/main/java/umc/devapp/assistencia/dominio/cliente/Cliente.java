package umc.devapp.assistencia.dominio.cliente;

import java.time.LocalDate;
import umc.devapp.assistencia.dominio.Entidade;
import umc.devapp.assistencia.dominio.Validacao;

/** Um cliente possui vários orçamentos (1:N, lado "um"). Atributos: nome, telefone, e-mail e data de cadastro. */
public class Cliente extends Entidade {

    private final String nome;
    private final Telefone telefone;
    private final Email email;
    private final LocalDate dataCadastro;

    public Cliente(String nome, String telefone, String email) {
        this(nome, telefone, email, LocalDate.now());
    }

    public Cliente(String nome, String telefone, String email, LocalDate dataCadastro) {
        this.nome = Validacao.textoObrigatorio(nome, "nome");
        this.telefone = new Telefone(telefone);
        this.email = new Email(email);
        this.dataCadastro = Validacao.obrigatorio(dataCadastro, "data de cadastro");
    }

    public String getNome() { return nome; }
    public String getTelefone() { return telefone.valor(); }
    public String getEmail() { return email.valor(); }
    public LocalDate getDataCadastro() { return dataCadastro; }
}
