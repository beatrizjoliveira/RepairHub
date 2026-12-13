package umc.devapp.assistencia.comando;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.aplicacao.ClienteDaoEmMemoria;
import umc.devapp.assistencia.aplicacao.ClienteNaoEncontradoException;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoDaoEmMemoria;
import umc.devapp.assistencia.aplicacao.OrcamentoNaoEncontradoException;
import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.api.AlteracaoDeStatusRequest;
import umc.devapp.assistencia.api.AtualizacaoDeOrcamentoRequest;
import umc.devapp.assistencia.api.ClienteResponse;
import umc.devapp.assistencia.api.NovoClienteRequest;
import umc.devapp.assistencia.api.NovoOrcamentoRequest;
import umc.devapp.assistencia.api.OrcamentoResponse;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;
import umc.devapp.assistencia.dominio.orcamento.TipoDeAdicional;
import umc.devapp.assistencia.dominio.orcamento.TipoDeDesconto;

/** Executa cada comando pela fábrica, com DAOs em memória (CRUD completo + regra de negócio). */
class ComandosTest {

    private final FabricaDeComandos fabrica = new FabricaDeComandos(new Servicos(
            new OrcamentoService(new OrcamentoDaoEmMemoria(), Clock.systemDefaultZone()),
            new ClienteService(new ClienteDaoEmMemoria())));

    private ClienteResponse cadastrarMaria() {
        NovoClienteRequest dados = new NovoClienteRequest("Maria Silva", "11999990000", "maria@email.com");
        return fabrica.executar("CadastrarCliente", new EntradaDoComando(null, dados), ClienteResponse.class);
    }

    private NovoOrcamentoRequest requisicao(Long clienteId, TipoDeDesconto desconto,
                                            Integer percentual, LocalDate dataLimite) {
        return new NovoOrcamentoRequest(clienteId,
                new NovoOrcamentoRequest.AparelhoDados("Android 14", "128 GB", "356938035643809",
                        null, null, "Tela trincada", null, null, null),
                List.of(new NovoOrcamentoRequest.ItemDados("Troca de tela", new BigDecimal("250.00"),
                                List.of(TipoDeAdicional.PELICULA_PROTETORA, TipoDeAdicional.GARANTIA_ESTENDIDA)),
                        new NovoOrcamentoRequest.ItemDados("Troca de bateria", new BigDecimal("120.00"), null)),
                desconto, percentual, dataLimite, null, null, null, null, null);
    }

    private NovoOrcamentoRequest requisicao(Long clienteId) {
        return requisicao(clienteId, TipoDeDesconto.A_VISTA, null, null);
    }

    private OrcamentoResponse cadastrarOrcamento() {
        Long idDoCliente = cadastrarMaria().id();
        return fabrica.executar("CadastrarOrcamento", new EntradaDoComando(null, requisicao(idDoCliente)), OrcamentoResponse.class);
    }

    @Test
    @DisplayName("CadastrarCliente devolve o cliente com id")
    void cadastraCliente() {
        // Arrange e Act
        ClienteResponse cliente = cadastrarMaria();
        // Assert
        assertEquals(1L, cliente.id());
        assertEquals("Maria Silva", cliente.nome());
    }

    @Test
    @DisplayName("CadastrarOrcamento calcula Decorator + desconto e devolve 396,00")
    void cadastraOrcamento() {
        // Arrange e Act
        OrcamentoResponse orcamento = cadastrarOrcamento();
        // Assert
        assertEquals(new BigDecimal("440.00"), orcamento.subtotal());
        assertEquals(new BigDecimal("44.00"), orcamento.desconto());
        assertEquals(new BigDecimal("396.00"), orcamento.total());
        assertEquals(2, orcamento.itens().size());
        assertEquals(StatusOrcamento.PENDENTE, orcamento.status());
        assertEquals("Android 14", orcamento.aparelho().sistemaOperacional());
        assertEquals("128 GB", orcamento.aparelho().armazenamento());
    }

    @Test
    @DisplayName("CadastrarOrcamento com desconto POR_DATA aplica a promoção dentro do prazo")
    void cadastraOrcamentoComDescontoPorData() {
        // Arrange
        Long idDoCliente = cadastrarMaria().id();
        NovoOrcamentoRequest dados = requisicao(idDoCliente, TipoDeDesconto.POR_DATA, 10, LocalDate.now().plusDays(10));
        // Act
        OrcamentoResponse orcamento = fabrica.executar("CadastrarOrcamento",
                new EntradaDoComando(null, dados), OrcamentoResponse.class);
        // Assert
        assertEquals(new BigDecimal("44.00"), orcamento.desconto());
        assertEquals(new BigDecimal("396.00"), orcamento.total());
    }

    @Test
    @DisplayName("CadastrarOrcamento com POR_DATA sem percentual e data é rejeitado")
    void porDataSemParametros() {
        // Arrange
        Long idDoCliente = cadastrarMaria().id();
        EntradaDoComando entrada = new EntradaDoComando(null,
                requisicao(idDoCliente, TipoDeDesconto.POR_DATA, null, null));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> fabrica.executar("CadastrarOrcamento", entrada));
    }

    @Test
    @DisplayName("CadastrarOrcamento com cliente inexistente lança 'não encontrado'")
    void clienteInexistente() {
        // Arrange
        EntradaDoComando entrada = new EntradaDoComando(null, requisicao(99L));
        // Act e Assert
        assertThrows(ClienteNaoEncontradoException.class, () -> fabrica.executar("CadastrarOrcamento", entrada));
    }

    @Test
    @DisplayName("CadastrarOrcamento sem clienteId é rejeitado")
    void semClienteId() {
        // Arrange
        EntradaDoComando entrada = new EntradaDoComando(null, requisicao(null));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> fabrica.executar("CadastrarOrcamento", entrada));
    }

    @Test
    @DisplayName("ConsultarOrcamento e ListarOrcamentos devolvem o que foi cadastrado")
    void consultaELista() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        // Act
        OrcamentoResponse consultado = fabrica.executar("ConsultarOrcamento",
                new EntradaDoComando(criado.id(), null), OrcamentoResponse.class);
        List<OrcamentoResponse> todos = fabrica.executarLista("ListarOrcamentos",
                new EntradaDoComando(null, null), OrcamentoResponse.class);
        // Assert
        assertEquals(criado.id(), consultado.id());
        assertEquals(1, todos.size());
    }

    @Test
    @DisplayName("ConsultarCliente e ListarClientes")
    void consultaEListaClientes() {
        // Arrange
        ClienteResponse criado = cadastrarMaria();
        // Act
        ClienteResponse consultado = fabrica.executar("ConsultarCliente",
                new EntradaDoComando(criado.id(), null), ClienteResponse.class);
        List<ClienteResponse> todos = fabrica.executarLista("ListarClientes",
                new EntradaDoComando(null, null), ClienteResponse.class);
        // Assert
        assertEquals("Maria Silva", consultado.nome());
        assertEquals(1, todos.size());
    }

    @Test
    @DisplayName("AtualizarCliente troca os dados e mantém o id e a data de cadastro")
    void atualizaCliente() {
        // Arrange
        ClienteResponse criado = cadastrarMaria();
        NovoClienteRequest dados = new NovoClienteRequest("Maria S. Souza", "11988887777", "maria.souza@email.com");
        // Act
        ClienteResponse atualizado = fabrica.executar("AtualizarCliente",
                new EntradaDoComando(criado.id(), dados), ClienteResponse.class);
        // Assert
        assertEquals(criado.id(), atualizado.id());
        assertEquals("Maria S. Souza", atualizado.nome());
        assertEquals("11988887777", atualizado.telefone());
        assertEquals(criado.dataCadastro(), atualizado.dataCadastro());
    }

    @Test
    @DisplayName("RemoverCliente apaga e a consulta seguinte falha")
    void removeCliente() {
        // Arrange
        ClienteResponse criado = cadastrarMaria();
        // Act
        fabrica.executar("RemoverCliente", new EntradaDoComando(criado.id(), null));
        // Assert
        assertThrows(ClienteNaoEncontradoException.class,
                () -> fabrica.executar("ConsultarCliente", new EntradaDoComando(criado.id(), null)));
    }

    @Test
    @DisplayName("ConsultarOrcamento sem id é rejeitado")
    void consultaSemId() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> fabrica.executar("ConsultarOrcamento", new EntradaDoComando(null, null)));
    }

    @Test
    @DisplayName("AtualizarOrcamento substitui as condições (PUT)")
    void atualizaOrcamento() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        AtualizacaoDeOrcamentoRequest dados = new AtualizacaoDeOrcamentoRequest(5, 120, "Carlos", "Cliente avisado");
        // Act
        OrcamentoResponse atualizado = fabrica.executar("AtualizarOrcamento",
                new EntradaDoComando(criado.id(), dados), OrcamentoResponse.class);
        // Assert
        assertEquals("Carlos", atualizado.tecnico());
        assertEquals(5, atualizado.prazoEntregaDias());
        assertEquals(120, atualizado.garantiaDias());
    }

    @Test
    @DisplayName("AtualizarOrcamento exige todos os campos")
    void atualizaExigeCampos() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        EntradaDoComando entrada = new EntradaDoComando(criado.id(),
                new AtualizacaoDeOrcamentoRequest(null, 120, "Carlos", "ok"));
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> fabrica.executar("AtualizarOrcamento", entrada));
    }

    @Test
    @DisplayName("AtualizarOrcamento não altera orçamento já aprovado")
    void naoAtualizaAprovado() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        fabrica.executar("AlterarStatusOrcamento",
                new EntradaDoComando(criado.id(), new AlteracaoDeStatusRequest(StatusOrcamento.APROVADO)));
        EntradaDoComando entrada = new EntradaDoComando(criado.id(),
                new AtualizacaoDeOrcamentoRequest(5, 120, "Carlos", "ok"));
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> fabrica.executar("AtualizarOrcamento", entrada));
    }

    @Test
    @DisplayName("AlterarStatusOrcamento aprova o orçamento")
    void aprovaOrcamento() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        // Act
        OrcamentoResponse aprovado = fabrica.executar("AlterarStatusOrcamento",
                new EntradaDoComando(criado.id(), new AlteracaoDeStatusRequest(StatusOrcamento.APROVADO)),
                OrcamentoResponse.class);
        // Assert
        assertEquals(StatusOrcamento.APROVADO, aprovado.status());
    }

    @Test
    @DisplayName("RemoverOrcamento apaga e a consulta seguinte falha")
    void removeOrcamento() {
        // Arrange
        OrcamentoResponse criado = cadastrarOrcamento();
        // Act
        fabrica.executar("RemoverOrcamento", new EntradaDoComando(criado.id(), null));
        // Assert
        assertThrows(OrcamentoNaoEncontradoException.class,
                () -> fabrica.executar("ConsultarOrcamento", new EntradaDoComando(criado.id(), null)));
    }
}
