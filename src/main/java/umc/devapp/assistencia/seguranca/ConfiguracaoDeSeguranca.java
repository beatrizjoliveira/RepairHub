package umc.devapp.assistencia.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * API stateless com HTTP Basic: autenticação a cada requisição, sem sessão.
 * Use sempre HTTPS em produção (Basic envia as credenciais em Base64).
 */
@Configuration
@EnableWebSecurity
public class ConfiguracaoDeSeguranca {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(acesso -> acesso
                        // arquivos da interface web: públicos (os dados continuam protegidos em /api)
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/app.js", "/estilo.css").permitAll()
                        // /error é a página de erro interna do Spring: sem liberar, um erro 400/404/500
                        // não tratado chegaria ao cliente como 401. Ela não mostra mensagem (ver application.properties).
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasAnyRole("ADMIN", "ATENDENTE")
                        .anyRequest().denyAll())
                .headers(cabecalhos -> cabecalhos
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'none'; script-src 'self'; style-src 'self'; "
                                        + "connect-src 'self'; img-src data:; base-uri 'none'; "
                                        + "form-action 'self'; frame-ancestors 'none'")));
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }
}
