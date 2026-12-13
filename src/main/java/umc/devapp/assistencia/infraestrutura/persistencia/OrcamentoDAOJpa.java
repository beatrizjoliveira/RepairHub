package umc.devapp.assistencia.infraestrutura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import umc.devapp.assistencia.aplicacao.ClienteNaoEncontradoException;
import umc.devapp.assistencia.dominio.Validacao;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.OrcamentoDAO;

@Repository
@Transactional
public class OrcamentoDAOJpa implements OrcamentoDAO {

    private final OrcamentoJpa orcamentos;
    private final ClienteJpa clientes;

    public OrcamentoDAOJpa(OrcamentoJpa orcamentos, ClienteJpa clientes) {
        this.orcamentos = orcamentos;
        this.clientes = clientes;
    }

    @Override
    public Orcamento salvar(Orcamento orcamento) {
        Long idDoCliente = Validacao.obrigatorio(orcamento.getCliente().getId(), "id do cliente");
        ClienteEntity cliente = clientes.findById(idDoCliente)
                .orElseThrow(() -> new ClienteNaoEncontradoException(idDoCliente));
        OrcamentoEntity salvo = orcamentos.save(OrcamentoMapeador.paraEntity(orcamento, cliente));
        return OrcamentoMapeador.paraDominio(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Orcamento> buscarPorId(Long id) {
        return orcamentos.findById(id).map(OrcamentoMapeador::paraDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orcamento> listarTodos() {
        return orcamentos.findAll().stream().map(OrcamentoMapeador::paraDominio).toList();
    }

    @Override
    public void remover(Long id) {
        orcamentos.deleteById(id);
    }
}
