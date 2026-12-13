package umc.devapp.assistencia.seguranca;

/** Nunca devolve a senha nem o hash. */
public record UsuarioResponse(Long id, String login, Papel papel, boolean ativo) {

    static UsuarioResponse de(UsuarioEntity usuario) {
        return new UsuarioResponse(usuario.id, usuario.login, usuario.papel, usuario.ativo);
    }
}
