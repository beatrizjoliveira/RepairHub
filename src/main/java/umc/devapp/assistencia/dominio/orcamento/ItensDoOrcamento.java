package umc.devapp.assistencia.dominio.orcamento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.Validacao;

/** Coleção de primeira classe (Calistenia): guarda os itens e expõe só leitura. */
public final class ItensDoOrcamento {

    private final List<ItemOrcamento> itens;

    public ItensDoOrcamento(List<ItemOrcamento> itens) {
        Validacao.obrigatorio(itens, "itens");
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("O orçamento precisa de pelo menos um item");
        }
        this.itens = new ArrayList<>(itens);
    }

    public Dinheiro subtotal() {
        Dinheiro soma = Dinheiro.ZERO;
        for (ItemOrcamento item : itens) {
            soma = soma.somar(item.custo());
        }
        return soma;
    }

    public List<ItemOrcamento> comoLista() {
        return Collections.unmodifiableList(itens);
    }
}
