package umc.devapp.assistencia.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioJpa usuarios;

    @Mock
    private PasswordEncoder codificador;

    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("Cria usuário guardando apenas o hash da senha")
    void criaComHash() {
        // Arrange
        when(codificador.encode("Senha1234")).thenReturn("HASH-BCRYPT");
        when(usuarios.save(any(UsuarioEntity.class))).thenAnswer(chamada -> chamada.getArgument(0));
        // Act
        UsuarioEntity criado = service.criar("maria", "Senha1234", Papel.ATENDENTE);
        // Assert
        assertEquals("HASH-BCRYPT", criado.senhaHash);
        assertNotEquals("Senha1234", criado.senhaHash);
        assertEquals(Papel.ATENDENTE, criado.papel);
        verify(codificador).encode("Senha1234");
    }

    @Test
    @DisplayName("Login repetido é rejeitado e nada é salvo")
    void rejeitaLoginRepetido() {
        // Arrange
        when(usuarios.existsByLogin("maria")).thenReturn(true);
        // Act e Assert
        assertThrows(IllegalStateException.class, () -> service.criar("maria", "Senha1234", Papel.ATENDENTE));
        verify(usuarios, never()).save(any(UsuarioEntity.class));
    }

    @Test
    @DisplayName("Senha fraca é rejeitada antes de qualquer acesso ao banco")
    void rejeitaSenhaFraca() {
        // Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class, () -> service.criar("maria", "123", Papel.ATENDENTE));
        verify(usuarios, never()).save(any(UsuarioEntity.class));
    }

    @Test
    @DisplayName("Não cria administrador se já existem usuários")
    void naoCriaAdminSeJaHaUsuarios() {
        // Arrange
        when(usuarios.count()).thenReturn(1L);
        // Act
        service.garantirAdministrador("admin", "Senha1234");
        // Assert
        verify(usuarios, never()).save(any(UsuarioEntity.class));
    }

    @Test
    @DisplayName("Cria o primeiro administrador quando não há usuários")
    void criaPrimeiroAdmin() {
        // Arrange
        when(usuarios.count()).thenReturn(0L);
        when(codificador.encode("Senha1234")).thenReturn("HASH-BCRYPT");
        when(usuarios.save(any(UsuarioEntity.class))).thenAnswer(chamada -> chamada.getArgument(0));
        // Act
        service.garantirAdministrador("admin", "Senha1234");
        // Assert
        verify(usuarios).save(any(UsuarioEntity.class));
    }
}
