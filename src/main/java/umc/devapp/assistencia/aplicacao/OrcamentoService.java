package umc.devapp.assistencia.aplicacao;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.OrcamentoDAO;

/** Depende da INTERFACE do repositório, injetada pelo construtor (DIP). */
public class OrcamentoService {

    private final OrcamentoDAO dao;
    private final Clock relogio;

    public OrcamentoService(OrcamentoDAO dao, Clock relogio) {
        this.dao = dao;
        this.relogio = relogio;
    }

    /** Relógio do sistema, para regras que dependem de "hoje" (aprovação e desconto por data). */
    public Clock relogio() {
        return relogio;
    }

    public Orcamento registrar(Orcamento orcamento) {
        return dao.salvar(orcamento);
    }

    public Orcamento buscar(Long id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new OrcamentoNaoEncontradoException(id));
    }

    public List<Orcamento> listar() {
        return dao.listarTodos();
    }

    public Orcamento aprovar(Long id) {
        Orcamento orcamento = buscar(id);
        orcamento.aprovar(LocalDate.now(relogio));
        return dao.salvar(orcamento);
    }

    public Orcamento atualizar(Long id, int prazoEntregaDias, int garantiaDias,
                               String tecnico, String observacoes) {
        Orcamento orcamento = buscar(id);
        orcamento.atualizarCondicoes(prazoEntregaDias, garantiaDias, tecnico, observacoes);
        return dao.salvar(orcamento);
    }

    public Orcamento recusar(Long id) {
        Orcamento orcamento = buscar(id);
        orcamento.recusar();
        return dao.salvar(orcamento);
    }

    public void remover(Long id) {
        buscar(id);
        dao.remover(id);
    }
}
