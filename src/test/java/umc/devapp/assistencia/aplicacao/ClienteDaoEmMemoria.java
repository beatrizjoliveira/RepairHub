package umc.devapp.assistencia.aplicacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.cliente.ClienteDAO;

/** Implementação falsa do repositório de clientes, só para testes. */
public class ClienteDaoEmMemoria implements ClienteDAO {

    private final Map<Long, Cliente> dados = new LinkedHashMap<>();
    private long proximoId = 1;

    @Override
    public Cliente salvar(Cliente cliente) {
        if (cliente.getId() == null) {
            cliente.definirId(proximoId++);
        }
        dados.put(cliente.getId(), cliente);
        return cliente;
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public boolean possuiOrcamentos(Long id) {
        return false;
    }

    @Override
    public void remover(Long id) {
        dados.remove(id);
    }
}
