package umc.devapp.assistencia.infraestrutura.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.DescontoAVista;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.PeliculaProtetora;
import umc.devapp.assistencia.dominio.orcamento.ServicoBase;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

@DataJpaTest
@Import({OrcamentoDAOJpa.class, ClienteDAOJpa.class})
class OrcamentoDAOJpaTest {

    @Autowired
    private OrcamentoDAOJpa orcamentos;

    @Autowired
    private ClienteDAOJpa clientes;

    private Orcamento novoOrcamento() {
        Cliente cliente = clientes.salvar(
                new Cliente("Maria Silva", "11999990000", "maria@email.com"));
        Aparelho aparelho = Aparelho.builder().sistemaOperacional("Android 14").armazenamento("128 GB")
                .imei(new Imei("356938035643809")).defeitoRelatado("Tela trincada").constroi();
        return Orcamento.builder().paraCliente(cliente).doAparelho(aparelho)
                .comItem(new PeliculaProtetora(new ServicoBase("Troca de tela", Dinheiro.de("250.00"))))
                .comItem(new ServicoBase("Troca de bateria", Dinheiro.de("120.00")))
                .comDesconto(new DescontoAVista())
                .constroi();
    }

    @Test
    @DisplayName("Salva e recupera o orçamento com cliente (N:1), aparelho (1:1) e itens (1:N)")
    void salvaERecuperaComRelacionamentos() {
        // Arrange
        Orcamento salvo = orcamentos.salvar(novoOrcamento());
        // Act
        Orcamento lido = orcamentos.buscarPorId(salvo.getId()).orElseThrow();
        // Assert
        assertEquals("Maria Silva", lido.getCliente().getNome());
        assertEquals("Android 14", lido.getAparelho().getSistemaOperacional());
        assertEquals("128 GB", lido.getAparelho().getArmazenamento());
        assertEquals(2, lido.getItens().size());
        assertEquals(Dinheiro.de("355.50"), lido.total());
    }

    @Test
    @DisplayName("A aprovação é persistida sem duplicar os itens")
    void persisteAprovacao() {
        // Arrange
        Orcamento salvo = orcamentos.salvar(novoOrcamento());
        salvo.aprovar(LocalDate.now());
        // Act
        orcamentos.salvar(salvo);
        Orcamento lido = orcamentos.buscarPorId(salvo.getId()).orElseThrow();
        // Assert
        assertEquals(StatusOrcamento.APROVADO, lido.getStatus());
        assertEquals(2, lido.getItens().size());
    }

    @Test
    @DisplayName("Remover apaga o orçamento")
    void removeOrcamento() {
        // Arrange
        Orcamento salvo = orcamentos.salvar(novoOrcamento());
        // Act
        orcamentos.remover(salvo.getId());
        // Assert
        assertTrue(orcamentos.buscarPorId(salvo.getId()).isEmpty());
    }
}
