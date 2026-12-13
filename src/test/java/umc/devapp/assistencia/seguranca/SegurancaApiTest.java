package umc.devapp.assistencia.seguranca;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import umc.devapp.assistencia.api.ConfiguracaoDeTeste;
import umc.devapp.assistencia.api.OrcamentoController;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoService;

@WebMvcTest({OrcamentoController.class, UsuarioController.class})
@Import({ConfiguracaoDeSeguranca.class, ConfiguracaoDeTeste.class})
class SegurancaApiTest {

    private static final String NOVO_USUARIO = "{\"login\":\"maria\",\"senha\":\"Senha1234\",\"papel\":\"ATENDENTE\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrcamentoService orcamentoService;

    @MockBean
    private ClienteService clienteService;

    @MockBean
    private UsuarioService usuarioService;

    @Test
    @DisplayName("Sem credenciais, a API devolve 401")
    void semCredenciais() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(get("/api/orcamentos")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ATENDENTE")
    @DisplayName("ATENDENTE consegue listar orçamentos")
    void atendenteLista() throws Exception {
        // Arrange
        when(orcamentoService.listar()).thenReturn(List.of());
        // Act e Assert
        mockMvc.perform(get("/api/orcamentos")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ATENDENTE")
    @DisplayName("ATENDENTE não pode remover (403)")
    void atendenteNaoRemove() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(delete("/api/orcamentos/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("ADMIN pode remover (204)")
    void adminRemove() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(delete("/api/orcamentos/1")).andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ATENDENTE")
    @DisplayName("ATENDENTE não pode criar usuários (403)")
    void atendenteNaoCriaUsuario() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(NOVO_USUARIO))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("ADMIN cria usuário e a resposta não expõe senha")
    void adminCriaUsuario() throws Exception {
        // Arrange
        when(usuarioService.criar("maria", "Senha1234", Papel.ATENDENTE))
                .thenReturn(UsuarioEntity.novo("maria", "HASH", Papel.ATENDENTE));
        // Act e Assert
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(NOVO_USUARIO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("maria"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    @DisplayName("Rotas fora de /api são negadas")
    void rotasForaDaApi() throws Exception {
        // Arrange, Act e Assert
        mockMvc.perform(get("/qualquer-coisa")).andExpect(status().isUnauthorized());
    }
}
