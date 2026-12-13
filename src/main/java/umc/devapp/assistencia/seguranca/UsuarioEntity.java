package umc.devapp.assistencia.seguranca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Guarda apenas o HASH da senha (BCrypt), nunca a senha em texto. */
@Entity
@Table(name = "usuarios")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 60)
    String login;

    @Column(nullable = false)
    String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Papel papel;

    @Column(nullable = false)
    boolean ativo = true;

    protected UsuarioEntity() {
    }

    static UsuarioEntity novo(String login, String senhaHash, Papel papel) {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.login = login;
        usuario.senhaHash = senhaHash;
        usuario.papel = papel;
        return usuario;
    }
}
