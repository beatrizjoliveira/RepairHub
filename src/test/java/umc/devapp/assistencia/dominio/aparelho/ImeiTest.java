package umc.devapp.assistencia.dominio.aparelho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ImeiTest {

    @Test
    @DisplayName("Aceita IMEI com 15 dígitos")
    void aceitaQuinzeDigitos() {
        // Arrange e Act
        Imei imei = new Imei("356938035643809");
        // Assert
        assertEquals("356938035643809", imei.toString());
    }

    @Test
    @DisplayName("Rejeita IMEI com tamanho errado ou letras")
    void rejeitaFormatoInvalido() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class, () -> new Imei("12345"));
        assertThrows(IllegalArgumentException.class, () -> new Imei("35693803564380A"));
    }

    @Test
    @DisplayName("IMEIs com o mesmo número são iguais")
    void igualdadePorValor() {
        // Arrange
        Imei a = new Imei("356938035643809");
        Imei b = new Imei("356938035643809");
        // Act e Assert
        assertEquals(a, b);
    }
}
