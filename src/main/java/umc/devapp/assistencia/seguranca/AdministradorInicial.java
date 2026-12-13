package umc.devapp.assistencia.seguranca;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Cria o primeiro ADMIN a partir de variáveis de ambiente. Não existe senha padrão. */
@Component
public class AdministradorInicial implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdministradorInicial.class);

    private final UsuarioService usuarios;
    private final String login;
    private final String senha;

    public AdministradorInicial(UsuarioService usuarios,
                                @Value("${app.admin.login}") String login,
                                @Value("${app.admin.password}") String senha) {
        this.usuarios = usuarios;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (senha.isBlank()) {
            LOG.warn("ADMIN_PASSWORD não definida: nenhum administrador foi criado");
            return;
        }
        usuarios.garantirAdministrador(login, senha);
    }
}
