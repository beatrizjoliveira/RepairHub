package umc.devapp.assistencia.dominio.cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    Cliente salvar(Cliente cliente);

    Optional<Cliente> buscarPorId(Long id);

    List<Cliente> listarTodos();

    boolean possuiOrcamentos(Long id);

    void remover(Long id);
}
