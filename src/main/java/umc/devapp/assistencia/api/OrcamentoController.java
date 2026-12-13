package umc.devapp.assistencia.api;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import umc.devapp.assistencia.comando.EntradaDoComando;
import umc.devapp.assistencia.comando.FabricaDeComandos;

/** Controller (MVC): traduz HTTP em comandos; quem cria o comando é a FabricaDeComandos. */
@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {

    private final FabricaDeComandos comandos;

    public OrcamentoController(FabricaDeComandos comandos) {
        this.comandos = comandos;
    }

    @PostMapping
    public ResponseEntity<OrcamentoResponse> criar(@RequestBody NovoOrcamentoRequest request) {
        OrcamentoResponse criado = comandos.executar("CadastrarOrcamento",
                new EntradaDoComando(null, request), OrcamentoResponse.class);
        return ResponseEntity.created(URI.create("/api/orcamentos/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<OrcamentoResponse> listar() {
        return comandos.executarLista("ListarOrcamentos",
                new EntradaDoComando(null, null), OrcamentoResponse.class);
    }

    @GetMapping("/{id}")
    public OrcamentoResponse buscar(@PathVariable Long id) {
        return comandos.executar("ConsultarOrcamento",
                new EntradaDoComando(id, null), OrcamentoResponse.class);
    }

    @PutMapping("/{id}")
    public OrcamentoResponse atualizar(@PathVariable Long id,
                                       @RequestBody AtualizacaoDeOrcamentoRequest request) {
        return comandos.executar("AtualizarOrcamento",
                new EntradaDoComando(id, request), OrcamentoResponse.class);
    }

    @PatchMapping("/{id}/status")
    public OrcamentoResponse alterarStatus(@PathVariable Long id,
                                           @RequestBody AlteracaoDeStatusRequest request) {
        return comandos.executar("AlterarStatusOrcamento",
                new EntradaDoComando(id, request), OrcamentoResponse.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        comandos.executar("RemoverOrcamento", new EntradaDoComando(id, null));
        return ResponseEntity.noContent().build();
    }
}
