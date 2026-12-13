package umc.devapp.assistencia.seguranca;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Ensina o Spring Security a buscar o usuário no banco. */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioJpa usuarios;

    public UsuarioDetailsService(UsuarioJpa usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        UsuarioEntity usuario = usuarios.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));
        return User.withUsername(usuario.login)
                .password(usuario.senhaHash)
                .roles(usuario.papel.name())
                .disabled(!usuario.ativo)
                .build();
    }
}
