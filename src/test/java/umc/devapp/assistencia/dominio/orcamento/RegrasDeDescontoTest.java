package umc.devapp.assistencia.dominio.orcamento;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;

class RegrasDeDescontoTest {

    private final Clock primeiroDeDezembro =
            Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    @Test
    @DisplayName("Sem desconto não abate nada")
    void semDesconto() {
        // Arrange
        RegraDeDesconto regra = new SemDesconto();
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("1000.00"));
        // Assert
        assertEquals(Dinheiro.ZERO, desconto);
    }

    @Test
    @DisplayName("À vista: até R$ 300 não tem desconto (limite estrito)")
    void aVistaAteTrezentos() {
        // Arrange
        RegraDeDesconto regra = new DescontoAVista();
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("300.00"));
        // Assert
        assertEquals(Dinheiro.ZERO, desconto);
    }

    @Test
    @DisplayName("À vista: acima de R$ 300 dá 10%")
    void aVistaAcimaDeTrezentos() {
        // Arrange
        RegraDeDesconto regra = new DescontoAVista();
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("350.00"));
        // Assert
        assertEquals(Dinheiro.de("35.00"), desconto);
    }

    @Test
    @DisplayName("À vista: acima de R$ 500 dá 15%")
    void aVistaAcimaDeQuinhentos() {
        // Arrange
        RegraDeDesconto regra = new DescontoAVista();
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("600.00"));
        // Assert
        assertEquals(Dinheiro.de("90.00"), desconto);
    }

    @Test
    @DisplayName("Promoção por data: vale até a data limite")
    void porDataDentroDoPrazo() {
        // Arrange
        RegraDeDesconto regra = new DescontoPorData(10, LocalDate.of(2026, 12, 1), primeiroDeDezembro);
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("200.00"));
        // Assert
        assertEquals(Dinheiro.de("20.00"), desconto);
    }

    @Test
    @DisplayName("Promoção por data: expirada não dá desconto")
    void porDataExpirada() {
        // Arrange
        RegraDeDesconto regra = new DescontoPorData(10, LocalDate.of(2026, 11, 30), primeiroDeDezembro);
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("200.00"));
        // Assert
        assertEquals(Dinheiro.ZERO, desconto);
    }

    @Test
    @DisplayName("Desconto fixo devolve sempre o valor guardado")
    void descontoFixo() {
        // Arrange
        RegraDeDesconto regra = new DescontoFixo(Dinheiro.de("39.50"));
        // Act
        Dinheiro desconto = regra.descontoSobre(Dinheiro.de("999.00"));
        // Assert
        assertEquals(Dinheiro.de("39.50"), desconto);
    }

    @Test
    @DisplayName("TipoDeDesconto cria a regra correspondente (Factory)")
    void tipoDeDescontoCriaRegra() {
        // Arrange e Act
        Dinheiro semDesconto = TipoDeDesconto.SEM_DESCONTO.criar().descontoSobre(Dinheiro.de("600.00"));
        Dinheiro aVista = TipoDeDesconto.A_VISTA.criar().descontoSobre(Dinheiro.de("600.00"));
        // Assert
        assertEquals(Dinheiro.ZERO, semDesconto);
        assertEquals(Dinheiro.de("90.00"), aVista);
    }
}
