package umc.devapp.assistencia.dominio.aparelho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AparelhoTest {

    private Aparelho.Builder builderValido() {
        return Aparelho.builder()
                .sistemaOperacional("Android 14")
                .armazenamento("128 GB")
                .imei(new Imei("356938035643809"))
                .defeitoRelatado("Tela trincada");
    }

    @Test
    @DisplayName("Constrói com apenas os campos obrigatórios")
    void construiComObrigatorios() {
        // Arrange
        Aparelho.Builder builder = builderValido();
        // Act
        Aparelho aparelho = builder.constroi();
        // Assert
        assertEquals("Android 14", aparelho.getSistemaOperacional());
        assertEquals("128 GB", aparelho.getArmazenamento());
        assertEquals("Tela trincada", aparelho.getDefeitoRelatado());
        assertEquals("", aparelho.getCor());
    }

    @Test
    @DisplayName("Aceita campos opcionais de forma fluente")
    void aceitaOpcionais() {
        // Arrange e Act
        Aparelho aparelho = builderValido().cor("Preto").estadoFisico("Riscos leves").constroi();
        // Assert
        assertEquals("Preto", aparelho.getCor());
        assertEquals("Riscos leves", aparelho.getEstadoFisico());
    }

    @Test
    @DisplayName("Falta de sistema operacional impede a construção")
    void semSistemaOperacionalFalha() {
        // Arrange
        Aparelho.Builder builder = Aparelho.builder()
                .armazenamento("128 GB").imei(new Imei("356938035643809")).defeitoRelatado("Não liga");
        // Act e Assert
        assertThrows(IllegalArgumentException.class, builder::constroi);
    }

    @Test
    @DisplayName("Falta de armazenamento impede a construção")
    void semArmazenamentoFalha() {
        // Arrange
        Aparelho.Builder builder = Aparelho.builder()
                .sistemaOperacional("Android 14").imei(new Imei("356938035643809")).defeitoRelatado("Não liga");
        // Act e Assert
        assertThrows(IllegalArgumentException.class, builder::constroi);
    }

    @Test
    @DisplayName("Falta de IMEI impede a construção")
    void semImeiFalha() {
        // Arrange
        Aparelho.Builder builder = Aparelho.builder()
                .sistemaOperacional("Android 14").armazenamento("128 GB").defeitoRelatado("Não liga");
        // Act e Assert
        assertThrows(IllegalArgumentException.class, builder::constroi);
    }
}
