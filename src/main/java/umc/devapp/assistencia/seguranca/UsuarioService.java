package umc.devapp.assistencia.seguranca;

import org.springframework.security.crypto.password.PasswordEncoder;
import umc.devapp.assistencia.dominio.Validacao;

public class UsuarioService {

    private final UsuarioJpa usuarios;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioJpa usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    public UsuarioEntity criar(String login, String senha, Papel papel) {
        String loginLimpo = Validacao.textoObrigatorio(login, "login");
        Validacao.obrigatorio(papel, "papel");
        PoliticaDeSenha.validar(senha);
        if (usuarios.existsByLogin(loginLimpo)) {
            throw new IllegalStateException("Já existe um usuário com este login");
        }
        return usuarios.save(UsuarioEntity.novo(loginLimpo, codificador.encode(senha), papel));
    }

    /** Usado na partida da aplicação: só cria o primeiro administrador se não houver usuários. */
    public void garantirAdministrador(String login, String senha) {
        if (usuarios.count() == 0) {
            criar(login, senha, Papel.ADMIN);
        }
    }
}
