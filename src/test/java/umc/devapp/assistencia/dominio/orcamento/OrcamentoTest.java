package umc.devapp.assistencia.dominio.orcamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;
import umc.devapp.assistencia.dominio.cliente.Cliente;

class OrcamentoTest {

    private static final LocalDate CRIACAO = LocalDate.of(2026, 11, 25);

    private Cliente cliente() {
        return new Cliente("Maria Silva", "11999990000", "maria@email.com");
    }

    private Aparelho aparelho() {
        return Aparelho.builder().sistemaOperacional("Android 14").armazenamento("128 GB")
                .imei(new Imei("356938035643809")).defeitoRelatado("Tela trincada").constroi();
    }

    private Orcamento.Builder builderBase() {
        return Orcamento.builder().paraCliente(cliente()).doAparelho(aparelho()).criadoEm(CRIACAO);
    }

    private ItemOrcamento item(String descricao, String preco) {
        return new ServicoBase(descricao, Dinheiro.de(preco));
    }

    @Test
    @DisplayName("Subtotal soma todos os itens, inclusive os decorados")
    void subtotalSomaItens() {
        // Arrange
        Orcamento orcamento = builderBase()
                .comItem(new PeliculaProtetora(item("Troca de tela", "250.00")))
                .comItem(item("Troca de bateria", "120.00"))
                .constroi();
        // Act
        Dinheiro subtotal = orcamento.subtotal();
        // Assert
        assertEquals(Dinheiro.de("395.00"), subtotal);
    }

    @Test
    @DisplayName("Sem regra informada, o total é o subtotal")
    void totalSemDesconto() {
        // Arrange
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act
        Dinheiro total = orcamento.total();
        // Assert
        assertEquals(Dinheiro.de("120.00"), total);
    }

    @Test
    @DisplayName("Aplica a regra de desconto escolhida (Strategy)")
    void totalComDescontoAVista() {
        // Arrange
        Orcamento orcamento = builderBase()
                .comItem(item("Troca de tela", "250.00"))
                .comItem(item("Troca de bateria", "145.00"))
                .comDesconto(new DescontoAVista())
                .constroi();
        // Act
        Dinheiro total = orcamento.total();
        // Assert
        assertEquals(Dinheiro.de("355.50"), total);
    }

    @Test
    @DisplayName("Orçamento nasce pendente e pode ser aprovado dentro da validade")
    void aprovaDentroDaValidade() {
        // Arrange
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act
        orcamento.aprovar(CRIACAO.plusDays(7));
        // Assert
        assertEquals(StatusOrcamento.APROVADO, orcamento.getStatus());
    }

    @Test
    @DisplayName("Não aprova orçamento vencido")
    void naoAprovaVencido() {
        // Arrange
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> orcamento.aprovar(CRIACAO.plusDays(8)));
        assertEquals(StatusOrcamento.PENDENTE, orcamento.getStatus());
    }

    @Test
    @DisplayName("Não aprova duas vezes nem aprova depois de recusar")
    void naoAprovaForaDePendente() {
        // Arrange
        Orcamento aprovado = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        aprovado.aprovar(CRIACAO);
        Orcamento recusado = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        recusado.recusar();
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> aprovado.aprovar(CRIACAO));
        assertThrows(IllegalStateException.class, () -> recusado.aprovar(CRIACAO));
    }

    @Test
    @DisplayName("Relacionamentos: guarda cliente e aparelho (1:1) e vários itens (1:N)")
    void guardaRelacionamentos() {
        // Arrange
        Orcamento orcamento = builderBase()
                .comItem(item("Troca de tela", "250.00"))
                .comItem(item("Troca de bateria", "120.00"))
                .constroi();
        // Act e Assert
        assertEquals("Maria Silva", orcamento.getCliente().getNome());
        assertEquals("Android 14", orcamento.getAparelho().getSistemaOperacional());
        assertEquals(2, orcamento.getItens().size());
    }

    @Test
    @DisplayName("A lista de itens exposta é somente leitura")
    void listaDeItensNaoEditavelPorFora() {
        // Arrange
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act e Assert
        assertThrows(UnsupportedOperationException.class,
                () -> orcamento.getItens().add(item("Extra", "10.00")));
    }

    @Test
    @DisplayName("Builder exige ao menos um item")
    void semItemFalha() {
        // Arrange
        Orcamento.Builder builder = builderBase();
        // Act e Assert
        assertThrows(IllegalArgumentException.class, builder::constroi);
    }

    @Test
    @DisplayName("Builder exige cliente e aparelho")
    void semClienteOuAparelhoFalha() {
        // Arrange
        Orcamento.Builder semCliente = Orcamento.builder().doAparelho(aparelho())
                .comItem(item("Troca de bateria", "120.00"));
        Orcamento.Builder semAparelho = Orcamento.builder().paraCliente(cliente())
                .comItem(item("Troca de bateria", "120.00"));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, semCliente::constroi);
        assertThrows(IllegalArgumentException.class, semAparelho::constroi);
    }

    @Test
    @DisplayName("Builder pode reconstituir um orçamento já aprovado")
    void reconstituiStatus() {
        // Arrange e Act
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00"))
                .comStatus(StatusOrcamento.APROVADO).constroi();
        // Assert
        assertEquals(StatusOrcamento.APROVADO, orcamento.getStatus());
    }

    @Test
    @DisplayName("Atualiza as condições de um orçamento pendente")
    void atualizaCondicoes() {
        // Arrange
        Orcamento orcamento = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act
        orcamento.atualizarCondicoes(5, 120, "Carlos", "Cliente avisado");
        // Assert
        assertEquals(5, orcamento.getPrazoEntregaDias());
        assertEquals(120, orcamento.getGarantiaDias());
        assertEquals("Carlos", orcamento.getTecnicoResponsavel());
        assertEquals("Cliente avisado", orcamento.getObservacoes());
    }

    @Test
    @DisplayName("Não atualiza orçamento aprovado nem aceita valores inválidos")
    void atualizacaoInvalida() {
        // Arrange
        Orcamento aprovado = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        aprovado.aprovar(CRIACAO);
        Orcamento pendente = builderBase().comItem(item("Troca de bateria", "120.00")).constroi();
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> aprovado.atualizarCondicoes(5, 120, "Carlos", "ok"));
        assertThrows(IllegalArgumentException.class, () -> pendente.atualizarCondicoes(-1, 120, "Carlos", "ok"));
        assertThrows(IllegalArgumentException.class, () -> pendente.atualizarCondicoes(5, 120, null, "ok"));
    }
}
