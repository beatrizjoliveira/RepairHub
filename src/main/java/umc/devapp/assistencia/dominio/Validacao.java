package umc.devapp.assistencia.dominio;

/** Regras de validação reutilizadas pelas entidades e pelos builders. */
public final class Validacao {

    private Validacao() {
    }

    public static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("Campo obrigatório: " + campo);
        }
        return valor;
    }

    public static String textoObrigatorio(String valor, String campo) {
        if (obrigatorio(valor, campo).isBlank()) {
            throw new IllegalArgumentException("Campo obrigatório: " + campo);
        }
        return valor.trim();
    }

    public static int naoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException("Campo não pode ser negativo: " + campo);
        }
        return valor;
    }
}
