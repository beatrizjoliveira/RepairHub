package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** ConcreteDecorator: valor fixo. */
public class GarantiaEstendida extends AdicionalDecorator {

    private static final Dinheiro VALOR = Dinheiro.de("45.00");

    public GarantiaEstendida(ItemOrcamento item) {
        super(item);
    }

    @Override
    protected String nomeDoAdicional() {
        return "Garantia estendida";
    }

    @Override
    protected Dinheiro valorDoAdicional(Dinheiro subtotal) {
        return VALOR;
    }
}
