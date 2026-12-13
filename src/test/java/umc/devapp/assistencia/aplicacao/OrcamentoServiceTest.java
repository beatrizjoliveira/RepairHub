package umc.devapp.assistencia.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.ServicoBase;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

class OrcamentoServiceTest {

    private final Clock hoje = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    private Orcamento orcamentoCriadoEm(LocalDate data) {
        Cliente cliente = new Cliente("Maria Silva", "11999990000", "maria@email.com");
        Aparelho aparelho = Aparelho.builder().sistemaOperacional("Android 14").armazenamento("128 GB")
                .imei(new Imei("356938035643809")).defeitoRelatado("Tela trincada").constroi();
        return Orcamento.builder().paraCliente(cliente).doAparelho(aparelho).criadoEm(data)
                .comItem(new ServicoBase("Troca de tela", Dinheiro.de("250.00"))).constroi();
    }

    @Test
    @DisplayName("Registrar persiste e atribui um id")
    void registraEAtribuiId() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        // Act
        Orcamento salvo = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 12, 1)));
        // Assert
        assertEquals(1L, salvo.getId());
        assertEquals(1, service.listar().size());
    }

    @Test
    @DisplayName("Aprovar altera o status e persiste")
    void aprovaOrcamento() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        Long id = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 12, 1))).getId();
        // Act
        service.aprovar(id);
        // Assert
        assertEquals(StatusOrcamento.APROVADO, service.buscar(id).getStatus());
    }

    @Test
    @DisplayName("Aprovar orçamento vencido falha e mantém pendente")
    void naoAprovaVencido() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        Long id = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 11, 20))).getId();
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> service.aprovar(id));
        assertEquals(StatusOrcamento.PENDENTE, service.buscar(id).getStatus());
    }

    @Test
    @DisplayName("Buscar id inexistente lança exceção de domínio")
    void buscaInexistente() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        // Act e Assert
        assertThrows(OrcamentoNaoEncontradoException.class, () -> service.buscar(99L));
    }

    @Test
    @DisplayName("Remover apaga o orçamento")
    void removeOrcamento() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        Long id = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 12, 1))).getId();
        // Act
        service.remover(id);
        // Assert
        assertEquals(0, service.listar().size());
    }

    @Test
    @DisplayName("Recusar altera o status e persiste")
    void recusaOrcamento() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        Long id = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 12, 1))).getId();
        // Act
        service.recusar(id);
        // Assert
        assertEquals(StatusOrcamento.RECUSADO, service.buscar(id).getStatus());
    }

    @Test
    @DisplayName("Atualizar persiste as novas condições")
    void atualizaOrcamento() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        Long id = service.registrar(orcamentoCriadoEm(LocalDate.of(2026, 12, 1))).getId();
        // Act
        service.atualizar(id, 5, 120, "Carlos", "Cliente avisado");
        // Assert
        assertEquals("Carlos", service.buscar(id).getTecnicoResponsavel());
        assertEquals(120, service.buscar(id).getGarantiaDias());
    }

    @Test
    @DisplayName("O serviço expõe o relógio que recebeu")
    void expoeRelogio() {
        // Arrange
        OrcamentoService service = new OrcamentoService(new OrcamentoDaoEmMemoria(), hoje);
        // Act e Assert
        assertEquals(hoje, service.relogio());
    }
}
