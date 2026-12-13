package umc.devapp.assistencia.comando;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.aplicacao.ClienteDaoEmMemoria;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoDaoEmMemoria;
import umc.devapp.assistencia.aplicacao.OrcamentoService;

class FabricaDeComandosTest {

    private static final List<String> OPERACOES = List.of(
            "CadastrarOrcamento", "ConsultarOrcamento", "ListarOrcamentos",
            "AtualizarOrcamento", "AlterarStatusOrcamento", "RemoverOrcamento",
            "CadastrarCliente", "ConsultarCliente", "ListarClientes");

    private FabricaDeComandos fabrica() {
        Servicos servicos = new Servicos(
                new OrcamentoService(new OrcamentoDaoEmMemoria(), Clock.systemDefaultZone()),
                new ClienteService(new ClienteDaoEmMemoria()));
        return new FabricaDeComandos(servicos);
    }

    @Test
    @DisplayName("Cria o comando pelo nome da operação (reflexão)")
    void criaPeloNome() {
        // Arrange
        FabricaDeComandos fabrica = fabrica();
        // Act
        Comando comando = fabrica.criar("CadastrarCliente");
        // Assert
        assertEquals(CadastrarClienteComando.class, comando.getClass());
    }

    @Test
    @DisplayName("Toda operação permitida resolve para a classe <Operacao>Comando")
    void todasAsOperacoesSaoCriaveis() {
        // Arrange
        FabricaDeComandos fabrica = fabrica();
        // Act e Assert
        for (String operacao : OPERACOES) {
            assertEquals(operacao + "Comando", fabrica.criar(operacao).getClass().getSimpleName());
        }
    }

    @Test
    @DisplayName("Operação desconhecida ou nula é rejeitada")
    void rejeitaOperacaoDesconhecida() {
        // Arrange
        FabricaDeComandos fabrica = fabrica();
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar("ApagarTudo"));
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar(null));
    }

    @Test
    @DisplayName("Nome vindo de fora nunca carrega classe arbitrária (lista de permitidos)")
    void naoCarregaClasseArbitraria() {
        // Arrange
        FabricaDeComandos fabrica = fabrica();
        // Act e Assert
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar("java.lang.Runtime"));
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar("../CadastrarCliente"));
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar("cadastrarcliente"));
    }
}
