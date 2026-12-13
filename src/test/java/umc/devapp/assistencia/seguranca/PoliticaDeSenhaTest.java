package umc.devapp.assistencia.seguranca;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PoliticaDeSenhaTest {

    @Test
    @DisplayName("Aceita senha com 8+ caracteres, letras e números")
    void aceitaSenhaForte() {
        // Arrange, Act e Assert (não deve lançar exceção)
        PoliticaDeSenha.validar("Senha1234");
    }

    @Test
    @DisplayName("Rejeita senha curta ou nula")
    void rejeitaSenhaCurta() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class, () -> PoliticaDeSenha.validar("abc123"));
        assertThrows(IllegalArgumentException.class, () -> PoliticaDeSenha.validar(null));
    }

    @Test
    @DisplayName("Rejeita senha só com letras ou só com números")
    void rejeitaSemMistura() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class, () -> PoliticaDeSenha.validar("somenteletras"));
        assertThrows(IllegalArgumentException.class, () -> PoliticaDeSenha.validar("123456789"));
    }

    @Test
    @DisplayName("Rejeita senha acima do limite do BCrypt (72)")
    void rejeitaSenhaMuitoLonga() {
        // Arrange
        String longa = "a1".repeat(37);
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> PoliticaDeSenha.validar(longa));
    }
}
