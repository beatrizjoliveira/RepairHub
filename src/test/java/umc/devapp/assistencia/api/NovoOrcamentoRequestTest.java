package umc.devapp.assistencia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.TipoDeAdicional;
import umc.devapp.assistencia.dominio.orcamento.TipoDeDesconto;

class NovoOrcamentoRequestTest {

    private final Clock relogio = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    private Cliente cliente() {
        return new Cliente("Maria Silva", "11999990000", "maria@email.com");
    }

    private NovoOrcamentoRequest.AparelhoDados aparelho() {
        return new NovoOrcamentoRequest.AparelhoDados("Android 14", "128 GB", "356938035643809",
                "Preto", null, "Tela trincada", null, null, null);
    }

    private NovoOrcamentoRequest.ItemDados tela() {
        return new NovoOrcamentoRequest.ItemDados("Troca de tela", new BigDecimal("250.00"),
                List.of(TipoDeAdicional.PELICULA_PROTETORA, TipoDeAdicional.GARANTIA_ESTENDIDA));
    }

    private NovoOrcamentoRequest.ItemDados bateria() {
        return new NovoOrcamentoRequest.ItemDados("Troca de bateria", new BigDecimal("120.00"), null);
    }

    private NovoOrcamentoRequest requisicao(TipoDeDesconto desconto, List<NovoOrcamentoRequest.ItemDados> itens) {
        return new NovoOrcamentoRequest(1L, aparelho(), itens, desconto,
                null, null, null, null, null, null, null);
    }

    private NovoOrcamentoRequest requisicaoPorData(Integer percentual, LocalDate dataLimite) {
        return new NovoOrcamentoRequest(1L, aparelho(), List.of(tela(), bateria()), TipoDeDesconto.POR_DATA,
                percentual, dataLimite, null, null, null, null, null);
    }

    @Test
    @DisplayName("Converte a requisição: Decorator nos itens e desconto à vista")
    void converteComDecoratorEDesconto() {
        // Arrange
        NovoOrcamentoRequest request = requisicao(TipoDeDesconto.A_VISTA, List.of(tela(), bateria()));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals(Dinheiro.de("440.00"), orcamento.subtotal());
        assertEquals(Dinheiro.de("44.00"), orcamento.desconto());
        assertEquals(Dinheiro.de("396.00"), orcamento.total());
        assertEquals(2, orcamento.getItens().size());
    }

    @Test
    @DisplayName("Converte os dados do aparelho (sistema operacional e armazenamento)")
    void converteAparelho() {
        // Arrange
        NovoOrcamentoRequest request = requisicao(null, List.of(tela()));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals("Android 14", orcamento.getAparelho().getSistemaOperacional());
        assertEquals("128 GB", orcamento.getAparelho().getArmazenamento());
    }

    @Test
    @DisplayName("Sem tipo de desconto informado, não há desconto")
    void semDescontoPorPadrao() {
        // Arrange
        NovoOrcamentoRequest request = requisicao(null, List.of(tela()));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals(Dinheiro.ZERO, orcamento.desconto());
    }

    @Test
    @DisplayName("Desconto POR_DATA aplica o percentual dentro do prazo")
    void descontoPorData() {
        // Arrange
        NovoOrcamentoRequest request = requisicaoPorData(10, LocalDate.of(2026, 12, 31));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals(Dinheiro.de("44.00"), orcamento.desconto());
        assertEquals(Dinheiro.de("396.00"), orcamento.total());
    }

    @Test
    @DisplayName("Desconto POR_DATA ainda vale no próprio dia limite")
    void descontoPorDataNoDiaLimite() {
        // Arrange
        NovoOrcamentoRequest request = requisicaoPorData(10, LocalDate.of(2026, 12, 1));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals(Dinheiro.de("44.00"), orcamento.desconto());
    }

    @Test
    @DisplayName("Desconto POR_DATA exige percentual e data limite")
    void descontoPorDataExigeParametros() {
        // Arrange
        NovoOrcamentoRequest semNada = requisicaoPorData(null, null);
        NovoOrcamentoRequest semData = requisicaoPorData(10, null);
        NovoOrcamentoRequest semPercentual = requisicaoPorData(null, LocalDate.of(2026, 12, 31));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> semNada.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> semData.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> semPercentual.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Desconto POR_DATA rejeita percentual fora de 0 a 100")
    void descontoPorDataPercentualInvalido() {
        // Arrange
        NovoOrcamentoRequest acimaDeCem = requisicaoPorData(101, LocalDate.of(2026, 12, 31));
        NovoOrcamentoRequest negativo = requisicaoPorData(-1, LocalDate.of(2026, 12, 31));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> acimaDeCem.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> negativo.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Desconto POR_DATA rejeita data limite no passado")
    void descontoPorDataNoPassado() {
        // Arrange
        NovoOrcamentoRequest request = requisicaoPorData(10, LocalDate.of(2026, 11, 30));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> request.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Percentual e data só valem para o desconto POR_DATA")
    void parametrosDeDescontoSoParaPorData() {
        // Arrange
        NovoOrcamentoRequest request = new NovoOrcamentoRequest(1L, aparelho(), List.of(tela()),
                TipoDeDesconto.A_VISTA, 10, null, null, null, null, null, null);
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> request.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Campos opcionais usam os valores padrão do Builder")
    void usaPadroesDoBuilder() {
        // Arrange
        NovoOrcamentoRequest request = requisicao(null, List.of(tela()));
        // Act
        Orcamento orcamento = request.paraDominio(cliente(), relogio);
        // Assert
        assertEquals(orcamento.getDataCriacao().plusDays(7), orcamento.getValidadeAte());
        assertEquals(90, orcamento.getGarantiaDias());
    }

    @Test
    @DisplayName("Requisição sem itens é inválida")
    void semItensFalha() {
        // Arrange
        NovoOrcamentoRequest vazio = requisicao(null, List.of());
        NovoOrcamentoRequest nulo = requisicao(null, null);
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> vazio.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> nulo.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Item nulo dentro da lista é rejeitado (e não vira erro 500)")
    void itemNuloNaListaFalha() {
        // Arrange
        NovoOrcamentoRequest request = requisicao(null, Arrays.asList(tela(), null));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> request.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Requisição sem aparelho ou com IMEI inválido é rejeitada")
    void aparelhoInvalidoFalha() {
        // Arrange
        NovoOrcamentoRequest semAparelho = new NovoOrcamentoRequest(1L, null, List.of(tela()),
                null, null, null, null, null, null, null, null);
        NovoOrcamentoRequest.AparelhoDados imeiRuim = new NovoOrcamentoRequest.AparelhoDados(
                "Android 14", "128 GB", "123", null, null, "Não liga", null, null, null);
        NovoOrcamentoRequest comImeiRuim = new NovoOrcamentoRequest(1L, imeiRuim, List.of(tela()),
                null, null, null, null, null, null, null, null);
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> semAparelho.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> comImeiRuim.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Aparelho sem sistema operacional ou sem armazenamento é rejeitado")
    void aparelhoSemSistemaOuArmazenamentoFalha() {
        // Arrange
        NovoOrcamentoRequest.AparelhoDados semSistema = new NovoOrcamentoRequest.AparelhoDados(
                null, "128 GB", "356938035643809", null, null, "Não liga", null, null, null);
        NovoOrcamentoRequest.AparelhoDados semArmazenamento = new NovoOrcamentoRequest.AparelhoDados(
                "Android 14", "  ", "356938035643809", null, null, "Não liga", null, null, null);
        NovoOrcamentoRequest requestSemSistema = new NovoOrcamentoRequest(1L, semSistema, List.of(tela()),
                null, null, null, null, null, null, null, null);
        NovoOrcamentoRequest requestSemArmazenamento = new NovoOrcamentoRequest(1L, semArmazenamento,
                List.of(tela()), null, null, null, null, null, null, null, null);
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> requestSemSistema.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> requestSemArmazenamento.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Item sem preço é rejeitado")
    void itemSemPrecoFalha() {
        // Arrange
        NovoOrcamentoRequest.ItemDados semPreco = new NovoOrcamentoRequest.ItemDados("Troca", null, null);
        NovoOrcamentoRequest request = requisicao(null, List.of(semPreco));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> request.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Item sem descrição é rejeitado (e não vira erro 500)")
    void itemSemDescricaoFalha() {
        // Arrange
        NovoOrcamentoRequest.ItemDados nulo = new NovoOrcamentoRequest.ItemDados(null, new BigDecimal("100.00"), null);
        NovoOrcamentoRequest.ItemDados emBranco = new NovoOrcamentoRequest.ItemDados("  ", new BigDecimal("100.00"), null);
        NovoOrcamentoRequest comNulo = requisicao(null, List.of(nulo));
        NovoOrcamentoRequest comEmBranco = requisicao(null, List.of(emBranco));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> comNulo.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> comEmBranco.paraDominio(cliente(), relogio));
    }

    @Test
    @DisplayName("Adicional repetido ou nulo no mesmo item é rejeitado")
    void adicionalRepetidoOuNuloFalha() {
        // Arrange
        NovoOrcamentoRequest.ItemDados repetido = new NovoOrcamentoRequest.ItemDados("Troca", new BigDecimal("100.00"),
                List.of(TipoDeAdicional.URGENCIA, TipoDeAdicional.URGENCIA));
        NovoOrcamentoRequest.ItemDados comNulo = new NovoOrcamentoRequest.ItemDados("Troca", new BigDecimal("100.00"),
                Arrays.asList(TipoDeAdicional.URGENCIA, null));
        NovoOrcamentoRequest requestRepetido = requisicao(null, List.of(repetido));
        NovoOrcamentoRequest requestComNulo = requisicao(null, List.of(comNulo));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> requestRepetido.paraDominio(cliente(), relogio));
        assertThrows(IllegalArgumentException.class, () -> requestComNulo.paraDominio(cliente(), relogio));
    }
}
