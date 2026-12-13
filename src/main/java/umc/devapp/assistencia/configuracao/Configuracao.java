package umc.devapp.assistencia.configuracao;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.comando.FabricaDeComandos;
import umc.devapp.assistencia.comando.Servicos;
import umc.devapp.assistencia.dominio.cliente.ClienteDAO;
import umc.devapp.assistencia.dominio.orcamento.OrcamentoDAO;
import umc.devapp.assistencia.seguranca.UsuarioJpa;
import umc.devapp.assistencia.seguranca.UsuarioService;

/** Injeção de dependências: liga as interfaces (DIP) às implementações. */
@Configuration
public class Configuracao {

    @Bean
    public Clock relogio() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public OrcamentoService orcamentoService(OrcamentoDAO dao, Clock relogio) {
        return new OrcamentoService(dao, relogio);
    }

    @Bean
    public ClienteService clienteService(ClienteDAO dao) {
        return new ClienteService(dao);
    }

    @Bean
    public UsuarioService usuarioService(UsuarioJpa usuarios, PasswordEncoder codificador) {
        return new UsuarioService(usuarios, codificador);
    }

    @Bean
    public FabricaDeComandos fabricaDeComandos(OrcamentoService orcamentos, ClienteService clientes) {
        return new FabricaDeComandos(new Servicos(orcamentos, clientes));
    }
}
