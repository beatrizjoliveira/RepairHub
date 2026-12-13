package umc.devapp.assistencia.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoNaoEncontradoException;
import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.ServicoBase;
import umc.devapp.assistencia.seguranca.ConfiguracaoDeSeguranca;

@WebMvcTest(OrcamentoController.class)
@Import({ConfiguracaoDeSeguranca.class, ConfiguracaoDeTeste.class})
@WithMockUser(roles = "ATENDENTE")
class OrcamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrcamentoService orcamentoService;

    @MockBean
    private ClienteService clienteService;

    private Orcamento orcamentoDeExemplo() {
        Cliente cliente = new Cliente("Maria Silva", "11999990000", "maria@email.com");
        Aparelho aparelho = Aparelho.builder().sistemaOperacional("Android 14").armazenamento("128 GB")
                .imei(new Imei("356938035643809")).defeitoRelatado("Tela trincada").constroi();
        return Orcamento.builder().paraCliente(cliente).doAparelho(aparelho)
                .comItem(new ServicoBase("Troca de tela", Dinheiro.de("250.00"))).constroi();
    }

    @Test
    @DisplayName("GET /api/orcamentos/{id} devolve 200 com o total calculado")
    void buscaPorId() throws Exception {
        // Arrange
        when(orcamentoService.buscar(1L)).thenReturn(orcamentoDeExemplo());
        // Act e Assert
        mockMvc.perform(get("/api/orcamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(250.00))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.cliente.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.cliente.cpf").doesNotExist())
                .andExpect(jsonPath("$.aparelho.sistemaOperacional").value("Android 14"))
                .andExpect(jsonPath("$.aparelho.armazenamento").value("128 GB"))
                .andExpect(jsonPath("$.aparelho.marca").doesNotExist())
                .andExpect(jsonPath("$.aparelho.modelo").doesNotExist());
    }

    @Test
    @DisplayName("GET de id inexistente devolve 404 com mensagem")
    void buscaInexistente() throws Exception {
        // Arrange
        when(orcamentoService.buscar(99L)).thenThrow(new OrcamentoNaoEncontradoException(99L));
        // Act e Assert
        mockMvc.perform(get("/api/orcamentos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Orçamento não encontrado: 99"));
    }

    @Test
    @DisplayName("PATCH status APROVADO devolve 200 com o orçamento aprovado")
    void aprova() throws Exception {
        // Arrange
        Orcamento aprovado = orcamentoDeExemplo();
        aprovado.aprovar(LocalDate.now());
        when(orcamentoService.aprovar(1L)).thenReturn(aprovado);
        // Act e Assert
        mockMvc.perform(patch("/api/orcamentos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APROVADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADO"));
    }

    @Test
    @DisplayName("PATCH com status PENDENTE devolve 400")
    void rejeitaStatusPendente() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(patch("/api/orcamentos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDENTE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH em orçamento já aprovado devolve 409")
    void conflitoDeEstado() throws Exception {
        // Arrange
        when(orcamentoService.aprovar(1L)).thenThrow(new IllegalStateException("Só é possível aprovar um orçamento pendente"));
        // Act e Assert
        mockMvc.perform(patch("/api/orcamentos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APROVADO\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PUT atualiza as condições e devolve 200")
    void atualiza() throws Exception {
        // Arrange
        Orcamento atualizado = orcamentoDeExemplo();
        atualizado.atualizarCondicoes(5, 120, "Carlos", "ok");
        when(orcamentoService.atualizar(1L, 5, 120, "Carlos", "ok")).thenReturn(atualizado);
        // Act e Assert
        mockMvc.perform(put("/api/orcamentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prazoEntregaDias\":5,\"garantiaDias\":120,\"tecnico\":\"Carlos\",\"observacoes\":\"ok\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tecnico").value("Carlos"));
    }

    @Test
    @DisplayName("POST com JSON malformado devolve 400 com mensagem")
    void corpoMalformadoDevolve400() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(post("/api/orcamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ isto não é json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
    }
}
