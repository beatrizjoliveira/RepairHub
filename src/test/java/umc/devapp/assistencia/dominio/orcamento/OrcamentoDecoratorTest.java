package umc.devapp.assistencia.dominio.orcamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;

class OrcamentoDecoratorTest {

    private ItemOrcamento trocaDeTela() {
        return new ServicoBase("Troca de tela", Dinheiro.de("250.00"));
    }

    @Test
    @DisplayName("Serviço sem adicionais custa o preço base")
    void servicoSemAdicionais() {
        // Arrange
        ItemOrcamento item = trocaDeTela();
        // Act
        Dinheiro custo = item.custo();
        // Assert
        assertEquals(Dinheiro.de("250.00"), custo);
    }

    @Test
    @DisplayName("Película protetora soma o valor fixo ao serviço")
    void somaPelicula() {
        // Arrange
        ItemOrcamento item = new PeliculaProtetora(trocaDeTela());
        // Act
        Dinheiro custo = item.custo();
        // Assert
        assertEquals(Dinheiro.de("275.00"), custo);
    }

    @Test
    @DisplayName("Combina vários adicionais e monta a descrição")
    void combinaAdicionais() {
        // Arrange
        ItemOrcamento item = new GarantiaEstendida(new PeliculaProtetora(trocaDeTela()));
        // Act
        Dinheiro custo = item.custo();
        String descricao = item.getDescricao();
        // Assert
        assertEquals(Dinheiro.de("320.00"), custo);
        assertEquals("Troca de tela, Película protetora, Garantia estendida", descricao);
    }

    @Test
    @DisplayName("Urgência aplica 30% sobre o subtotal acumulado")
    void urgenciaSobreSubtotal() {
        // Arrange
        ItemOrcamento item = new Urgencia(new PeliculaProtetora(trocaDeTela()));
        // Act
        Dinheiro custo = item.custo();
        // Assert
        assertEquals(Dinheiro.de("357.50"), custo);
    }

    @Test
    @DisplayName("A ordem dos decorators altera o resultado")
    void ordemImporta() {
        // Arrange
        ItemOrcamento urgenciaPrimeiro = new PeliculaProtetora(new Urgencia(trocaDeTela()));
        // Act
        Dinheiro custo = urgenciaPrimeiro.custo();
        // Assert
        assertEquals(Dinheiro.de("350.00"), custo);
    }

    @Test
    @DisplayName("Não deve decorar um item nulo")
    void rejeitaItemNulo() {
        // Arrange, Act e Assert
        assertThrows(NullPointerException.class, () -> new Urgencia(null));
    }
}
