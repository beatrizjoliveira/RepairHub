package umc.devapp.assistencia.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.assistencia.dominio.cliente.Cliente;

class ClienteServiceTest {

    private Cliente maria() {
        return new Cliente("Maria Silva", "11999990000", "maria@email.com");
    }

    @Test
    @DisplayName("Registrar atribui id e permite buscar")
    void registraEBusca() {
        // Arrange
        ClienteService service = new ClienteService(new ClienteDaoEmMemoria());
        // Act
        Cliente salvo = service.registrar(maria());
        // Assert
        assertEquals(1L, salvo.getId());
        assertEquals("Maria Silva", service.buscar(1L).getNome());
    }

    @Test
    @DisplayName("Buscar cliente inexistente lança exceção de domínio")
    void buscaInexistente() {
        // Arrange
        ClienteService service = new ClienteService(new ClienteDaoEmMemoria());
        // Act e Assert
        assertThrows(ClienteNaoEncontradoException.class, () -> service.buscar(7L));
    }

    @Test
    @DisplayName("Atualizar troca os dados e mantém o id e a data de cadastro originais")
    void atualizaMantendoIdEDataDeCadastro() {
        // Arrange
        ClienteService service = new ClienteService(new ClienteDaoEmMemoria());
        Cliente original = service.registrar(maria());
        // Act
        Cliente atualizado = service.atualizar(original.getId(),
                new Cliente("Maria S. Souza", "11988887777", "maria.souza@email.com"));
        // Assert
        assertEquals(original.getId(), atualizado.getId());
        assertEquals(original.getDataCadastro(), atualizado.getDataCadastro());
        assertEquals("Maria S. Souza", atualizado.getNome());
        assertEquals("11988887777", atualizado.getTelefone());
    }

    @Test
    @DisplayName("Cliente com nome em branco é rejeitado")
    void rejeitaNomeEmBranco() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("  ", "11999990000", "maria@email.com"));
    }

    @Test
    @DisplayName("Cliente com telefone ou e-mail inválido é rejeitado")
    void rejeitaTelefoneOuEmailInvalido() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Maria Silva", "123", "maria@email.com"));
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Maria Silva", "11999990000", "sem-arroba"));
    }
}
