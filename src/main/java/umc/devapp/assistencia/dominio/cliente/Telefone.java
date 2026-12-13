package umc.devapp.assistencia.dominio.cliente;

import umc.devapp.assistencia.dominio.Validacao;

/** Objeto de valor: envolve a String do telefone (10 ou 11 dígitos com DDD). */
public final class Telefone {

    private final String numero;

    public Telefone(String numero) {
        String limpo = Validacao.textoObrigatorio(numero, "telefone").replaceAll("[()\\-\\s]", "");
        if (!limpo.matches("\\d{10,11}")) {
            throw new IllegalArgumentException("O telefone deve ter 10 ou 11 dígitos, com DDD");
        }
        this.numero = limpo;
    }

    public String valor() {
        return numero;
    }

    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Telefone)) {
            return false;
        }
        return numero.equals(((Telefone) outro).numero);
    }

    @Override
    public int hashCode() {
        return numero.hashCode();
    }

    @Override
    public String toString() {
        return numero;
    }
}
