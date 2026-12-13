package umc.devapp.assistencia.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DinheiroTest {

    @Test
    @DisplayName("Deve somar dois valores")
    void somaDoisValores() {
        // Arrange
        Dinheiro a = Dinheiro.de("10.50");
        Dinheiro b = Dinheiro.de("4.50");
        // Act
        Dinheiro total = a.somar(b);
        // Assert
        assertEquals(Dinheiro.de("15.00"), total);
    }

    @Test
    @DisplayName("Deve calcular percentual do valor")
    void calculaPercentual() {
        // Arrange
        Dinheiro valor = Dinheiro.de("275.00");
        // Act
        Dinheiro trintaPorCento = valor.percentual(30);
        // Assert
        assertEquals(Dinheiro.de("82.50"), trintaPorCento);
    }

    @Test
    @DisplayName("Somar não deve alterar o valor original (imutabilidade)")
    void somarNaoAlteraOriginal() {
        // Arrange
        Dinheiro original = Dinheiro.de("10.00");
        // Act
        original.somar(Dinheiro.de("5.00"));
        // Assert
        assertEquals(Dinheiro.de("10.00"), original);
    }

    @Test
    @DisplayName("Deve formatar no padrão brasileiro")
    void formataEmReais() {
        // Arrange
        Dinheiro valor = Dinheiro.de("250");
        // Act
        String texto = valor.toString();
        // Assert
        assertEquals("R$ 250,00", texto);
    }

    @Test
    @DisplayName("Não deve aceitar valor negativo")
    void rejeitaValorNegativo() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.de("-1.00"));
    }

    @Test
    @DisplayName("Deve subtrair e não permitir resultado negativo")
    void subtraiSemFicarNegativo() {
        // Arrange
        Dinheiro dez = Dinheiro.de("10.00");
        Dinheiro quatro = Dinheiro.de("4.00");
        // Act
        Dinheiro resto = dez.subtrair(quatro);
        // Assert
        assertEquals(Dinheiro.de("6.00"), resto);
        assertThrows(IllegalArgumentException.class, () -> quatro.subtrair(dez));
    }

    @Test
    @DisplayName("Comparação maiorQue é estrita")
    void maiorQueEhEstrito() {
        // Arrange
        Dinheiro trezentos = Dinheiro.de("300.00");
        // Act e Assert
        assertFalse(trezentos.maiorQue(Dinheiro.de("300.00")));
        assertTrue(trezentos.maiorQue(Dinheiro.de("299.99")));
    }
}
