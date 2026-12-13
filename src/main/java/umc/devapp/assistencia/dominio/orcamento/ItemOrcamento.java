package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** Component do padrão Decorator: contrato comum a serviços e adicionais. */
public interface ItemOrcamento {

    String getDescricao();

    Dinheiro custo();
}
