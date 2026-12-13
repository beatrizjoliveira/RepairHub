package umc.devapp.assistencia.dominio.cliente;

import umc.devapp.assistencia.dominio.Validacao;

/** Objeto de valor: envolve a String do e-mail. */
public final class Email {

    private final String endereco;

    public Email(String endereco) {
        String limpo = Validacao.textoObrigatorio(endereco, "email");
        if (!limpo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        this.endereco = limpo;
    }

    public String valor() {
        return endereco;
    }

    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Email)) {
            return false;
        }
        return endereco.equals(((Email) outro).endereco);
    }

    @Override
    public int hashCode() {
        return endereco.hashCode();
    }

    @Override
    public String toString() {
        return endereco;
    }
}
