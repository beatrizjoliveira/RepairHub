package umc.devapp.assistencia.api;

import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

/** Corpo do PATCH /api/orcamentos/{id}/status. */
public record AlteracaoDeStatusRequest(StatusOrcamento status) {

    public Orcamento aplicarEm(OrcamentoService servico, Long id) {
        if (status == null || status == StatusOrcamento.PENDENTE) {
            throw new IllegalArgumentException("O status deve ser APROVADO ou RECUSADO");
        }
        if (status == StatusOrcamento.APROVADO) {
            return servico.aprovar(id);
        }
        return servico.recusar(id);
    }
}
