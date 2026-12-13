package umc.devapp.assistencia.infraestrutura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.cliente.ClienteDAO;

@Repository
@Transactional
public class ClienteDAOJpa implements ClienteDAO {

    private final ClienteJpa jpa;

    private final OrcamentoJpa orcamentos;

    public ClienteDAOJpa(ClienteJpa jpa, OrcamentoJpa orcamentos) {
        this.jpa = jpa;
        this.orcamentos = orcamentos;
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        ClienteEntity salvo = jpa.save(ClienteMapeador.paraEntity(cliente));
        return ClienteMapeador.paraDominio(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorId(Long id) {
        return jpa.findById(id).map(ClienteMapeador::paraDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return jpa.findAll().stream().map(ClienteMapeador::paraDominio).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean possuiOrcamentos(Long id) {
        return orcamentos.existsByClienteId(id);
    }

    @Override
    public void remover(Long id) {
        jpa.deleteById(id);
    }
}
