package umc.devapp.assistencia.api;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import umc.devapp.assistencia.comando.EntradaDoComando;
import umc.devapp.assistencia.comando.FabricaDeComandos;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final FabricaDeComandos comandos;

    public ClienteController(FabricaDeComandos comandos) {
        this.comandos = comandos;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody NovoClienteRequest request) {
        ClienteResponse criado = comandos.executar("CadastrarCliente",
                new EntradaDoComando(null, request), ClienteResponse.class);
        return ResponseEntity.created(URI.create("/api/clientes/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return comandos.executarLista("ListarClientes",
                new EntradaDoComando(null, null), ClienteResponse.class);
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) {
        return comandos.executar("ConsultarCliente",
                new EntradaDoComando(id, null), ClienteResponse.class);
    }

    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody NovoClienteRequest request) {
        return comandos.executar("AtualizarCliente",
                new EntradaDoComando(id, request), ClienteResponse.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        comandos.executar("RemoverCliente", new EntradaDoComando(id, null));
        return ResponseEntity.noContent().build();
    }
}
