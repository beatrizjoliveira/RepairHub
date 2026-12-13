package umc.devapp.assistencia.dominio.orcamento;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;

class FabricaDeItensTest {

    @Test
    @DisplayName("Sem adicionais, devolve o serviço base")
    void semAdicionais() {
        // Arrange e Act
        ItemOrcamento item = FabricaDeItens.criar("Troca de tela", Dinheiro.de("250.00"), List.of());
        // Assert
        assertEquals(Dinheiro.de("250.00"), item.custo());
        assertEquals("Troca de tela", item.getDescricao());
    }

    @Test
    @DisplayName("Aplica os adicionais na ordem recebida")
    void aplicaNaOrdem() {
        // Arrange
        List<TipoDeAdicional> adicionais = List.of(TipoDeAdicional.PELICULA_PROTETORA, TipoDeAdicional.URGENCIA);
        // Act
        ItemOrcamento item = FabricaDeItens.criar("Troca de tela", Dinheiro.de("250.00"), adicionais);
        // Assert
        assertEquals(Dinheiro.de("357.50"), item.custo());
        assertEquals("Troca de tela, Película protetora, Urgência", item.getDescricao());
    }
}
