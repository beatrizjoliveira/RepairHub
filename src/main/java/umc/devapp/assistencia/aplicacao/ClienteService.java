package umc.devapp.assistencia.aplicacao;

import java.util.List;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.cliente.ClienteDAO;

public class ClienteService {

    private final ClienteDAO dao;

    public ClienteService(ClienteDAO dao) {
        this.dao = dao;
    }

    public Cliente registrar(Cliente cliente) {
        return dao.salvar(cliente);
    }

    public Cliente buscar(Long id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
    }

    /** Mantém o id e a data de cadastro originais. */
    public Cliente atualizar(Long id, Cliente dados) {
        Cliente atual = buscar(id);
        Cliente atualizado = new Cliente(dados.getNome(), dados.getTelefone(), dados.getEmail(),
                atual.getDataCadastro());
        atualizado.definirId(id);
        return dao.salvar(atualizado);
    }

    /** Cliente com orçamento não pode ser excluído, para não perder o histórico. */
    public void remover(Long id) {
        buscar(id);
        if (dao.possuiOrcamentos(id)) {
            throw new IllegalStateException("Cliente possui orçamentos. Exclua os orçamentos primeiro");
        }
        dao.remover(id);
    }

    public List<Cliente> listar() {
        return dao.listarTodos();
    }
}
