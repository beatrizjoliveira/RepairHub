package umc.devapp.assistencia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;
import umc.devapp.assistencia.dominio.orcamento.TipoDeAdicional;
import umc.devapp.assistencia.dominio.orcamento.TipoDeDesconto;

class OrcamentoResponseTest {

    @Test
    @DisplayName("Resposta traz valores calculados, relacionamentos e status")
    void montaResposta() {
        // Arrange
        Cliente cliente = new Cliente("Maria Silva", "11999990000", "maria@email.com");
        NovoOrcamentoRequest request = new NovoOrcamentoRequest(1L,
                new NovoOrcamentoRequest.AparelhoDados("Android 14", "128 GB", "356938035643809",
                        null, null, "Tela trincada", null, null, null),
                List.of(new NovoOrcamentoRequest.ItemDados("Troca de tela", new BigDecimal("250.00"),
                        List.of(TipoDeAdicional.PELICULA_PROTETORA))),
                TipoDeDesconto.SEM_DESCONTO, null, null, null, null, null, null, null);
        Orcamento orcamento = request.paraDominio(cliente, Clock.systemDefaultZone());
        // Act
        OrcamentoResponse resposta = OrcamentoResponse.de(orcamento);
        // Assert
        assertEquals(new BigDecimal("275.00"), resposta.total());
        assertEquals("Maria Silva", resposta.cliente().nome());
        assertEquals("Android 14", resposta.aparelho().sistemaOperacional());
        assertEquals("128 GB", resposta.aparelho().armazenamento());
        assertEquals(1, resposta.itens().size());
        assertEquals("Troca de tela, Película protetora", resposta.itens().get(0).descricao());
        assertEquals(StatusOrcamento.PENDENTE, resposta.status());
    }
}
