package umc.devapp.assistencia.dominio.aparelho;

import umc.devapp.assistencia.dominio.Validacao;

/** Objeto de valor: envolve a String do IMEI (Calistenia, regra 3). */
public final class Imei {

    private final String numero;

    public Imei(String numero) {
        String limpo = Validacao.textoObrigatorio(numero, "imei");
        if (!limpo.matches("\\d{15}")) {
            throw new IllegalArgumentException("O IMEI deve ter 15 dígitos");
        }
        this.numero = limpo;
    }

    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Imei)) {
            return false;
        }
        return numero.equals(((Imei) outro).numero);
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
