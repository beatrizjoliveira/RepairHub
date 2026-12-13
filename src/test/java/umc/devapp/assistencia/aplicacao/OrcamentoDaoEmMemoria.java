package umc.devapp.assistencia.aplicacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.OrcamentoDAO;

/** Implementação falsa do repositório, só para testes (sem banco). */
public class OrcamentoDaoEmMemoria implements OrcamentoDAO {

    private final Map<Long, Orcamento> dados = new LinkedHashMap<>();
    private long proximoId = 1;

    @Override
    public Orcamento salvar(Orcamento orcamento) {
        if (orcamento.getId() == null) {
            orcamento.definirId(proximoId++);
        }
        dados.put(orcamento.getId(), orcamento);
        return orcamento;
    }

    @Override
    public Optional<Orcamento> buscarPorId(Long id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<Orcamento> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public void remover(Long id) {
        dados.remove(id);
    }
}
