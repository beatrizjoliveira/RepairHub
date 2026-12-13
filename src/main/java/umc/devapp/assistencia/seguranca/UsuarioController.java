package umc.devapp.assistencia.seguranca;

import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Somente ADMIN (regra em ConfiguracaoDeSeguranca). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@RequestBody NovoUsuarioRequest request) {
        UsuarioEntity criado = usuarios.criar(request.login(), request.senha(), request.papel());
        UsuarioResponse resposta = UsuarioResponse.de(criado);
        return ResponseEntity.created(URI.create("/api/usuarios/" + resposta.id())).body(resposta);
    }
}
