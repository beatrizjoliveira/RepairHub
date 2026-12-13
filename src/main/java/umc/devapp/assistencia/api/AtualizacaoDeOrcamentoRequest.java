package umc.devapp.assistencia.api;

import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.dominio.Validacao;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;

/** Corpo do PUT /api/orcamentos/{id}: substitui as condições do orçamento (todos os campos são obrigatórios). */
public record AtualizacaoDeOrcamentoRequest(Integer prazoEntregaDias, Integer garantiaDias,
                                            String tecnico, String observacoes) {

    public Orcamento aplicarEm(OrcamentoService servico, Long id) {
        return servico.atualizar(id,
                Validacao.obrigatorio(prazoEntregaDias, "prazoEntregaDias"),
                Validacao.obrigatorio(garantiaDias, "garantiaDias"),
                tecnico, observacoes);
    }
}
