package umc.devapp.assistencia.seguranca;

/** Regras mínimas de senha: tamanho (BCrypt usa no máximo 72 caracteres), letras e números. */
public final class PoliticaDeSenha {

    private static final int TAMANHO_MINIMO = 8;
    private static final int TAMANHO_MAXIMO = 72;

    private PoliticaDeSenha() {
    }

    public static void validar(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres");
        }
        if (senha.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("A senha deve ter no máximo 72 caracteres");
        }
        if (senha.chars().noneMatch(Character::isLetter) || senha.chars().noneMatch(Character::isDigit)) {
            throw new IllegalArgumentException("A senha deve conter letras e números");
        }
    }
}
