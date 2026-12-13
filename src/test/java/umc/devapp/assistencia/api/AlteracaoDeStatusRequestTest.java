package umc.devapp.assistencia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.aplicacao.OrcamentoDaoEmMemoria;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

class AlteracaoDeStatusRequestTest {

    private Long orcamentoPendente(OrcamentoService service) {
        Cliente cliente = new Cliente("Maria Silva", "11999990000", "maria@email.com");
        cliente.definirId(1L);
        NovoOrcamentoRequest request = new NovoOrcamentoRequest(1L,
                new NovoOrcamentoRequest.AparelhoDados("Android 14", "128 GB", "356938035643809",
                        null, null, "Tela trincada", null, null, null),
                List.of(new NovoOrcamentoRequest.ItemDados("Troca de tela", new BigDecimal("250.00"), null)),
                null, null, null, null, null, null, null, null);
        return service.registrar(request.paraDominio(cliente, service.relogio())).getId();
    }

    private OrcamentoService servico() {
        return new OrcamentoService(new OrcamentoDaoEmMemoria(), Clock.systemDefaultZone());
    }

    @Test
    @DisplayName("APROVADO aprova o orçamento")
    void aprova() {
        // Arrange
        OrcamentoService service = servico();
        Long id = orcamentoPendente(service);
        // Act
        var resultado = new AlteracaoDeStatusRequest(StatusOrcamento.APROVADO).aplicarEm(service, id);
        // Assert
        assertEquals(StatusOrcamento.APROVADO, resultado.getStatus());
    }

    @Test
    @DisplayName("RECUSADO recusa o orçamento")
    void recusa() {
        // Arrange
        OrcamentoService service = servico();
        Long id = orcamentoPendente(service);
        // Act
        var resultado = new AlteracaoDeStatusRequest(StatusOrcamento.RECUSADO).aplicarEm(service, id);
        // Assert
        assertEquals(StatusOrcamento.RECUSADO, resultado.getStatus());
    }

    @Test
    @DisplayName("PENDENTE ou ausente é rejeitado")
    void rejeitaPendenteOuNulo() {
        // Arrange
        OrcamentoService service = servico();
        Long id = orcamentoPendente(service);
        // Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> new AlteracaoDeStatusRequest(StatusOrcamento.PENDENTE).aplicarEm(service, id));
        assertThrows(IllegalArgumentException.class,
                () -> new AlteracaoDeStatusRequest(null).aplicarEm(service, id));
    }
}
