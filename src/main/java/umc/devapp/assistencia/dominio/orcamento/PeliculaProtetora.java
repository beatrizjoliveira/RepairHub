package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** ConcreteDecorator: valor fixo. */
public class PeliculaProtetora extends AdicionalDecorator {

    private static final Dinheiro VALOR = Dinheiro.de("25.00");

    public PeliculaProtetora(ItemOrcamento item) {
        super(item);
    }

    @Override
    protected String nomeDoAdicional() {
        return "Película protetora";
    }

    @Override
    protected Dinheiro valorDoAdicional(Dinheiro subtotal) {
        return VALOR;
    }
}
