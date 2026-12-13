package umc.devapp.assistencia.dominio.orcamento;

import java.util.Objects;
import umc.devapp.assistencia.dominio.Dinheiro;

/**
 * Decorator: guarda um ItemOrcamento e segue a mesma interface dele.
 * Cada adicional só informa o nome e o valor (Template Method).
 */
public abstract class AdicionalDecorator implements ItemOrcamento {

    private final ItemOrcamento item;

    protected AdicionalDecorator(ItemOrcamento item) {
        this.item = Objects.requireNonNull(item, "O item decorado não pode ser nulo");
    }

    protected abstract String nomeDoAdicional();

    protected abstract Dinheiro valorDoAdicional(Dinheiro subtotal);

    @Override
    public String getDescricao() {
        return item.getDescricao() + ", " + nomeDoAdicional();
    }

    @Override
    public Dinheiro custo() {
        Dinheiro subtotal = item.custo();
        return subtotal.somar(valorDoAdicional(subtotal));
    }
}
