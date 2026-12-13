package umc.devapp.assistencia.dominio.orcamento;

import java.util.List;
import umc.devapp.assistencia.dominio.Dinheiro;

/** Factory: monta a cadeia de Decorators (na ordem recebida) a partir dos tipos pedidos. */
public final class FabricaDeItens {

    private FabricaDeItens() {
    }

    public static ItemOrcamento criar(String descricao, Dinheiro preco, List<TipoDeAdicional> adicionais) {
        ItemOrcamento item = new ServicoBase(descricao, preco);
        for (TipoDeAdicional adicional : adicionais) {
            item = adicional.aplicarEm(item);
        }
        return item;
    }
}
