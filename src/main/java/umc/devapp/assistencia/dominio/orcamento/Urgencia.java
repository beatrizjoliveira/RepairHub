package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** ConcreteDecorator: percentual sobre o subtotal (a ordem dos decorators importa). */
public class Urgencia extends AdicionalDecorator {

    private static final int PERCENTUAL = 30;

    public Urgencia(ItemOrcamento item) {
        super(item);
    }

    @Override
    protected String nomeDoAdicional() {
        return "Urgência";
    }

    @Override
    protected Dinheiro valorDoAdicional(Dinheiro subtotal) {
        return subtotal.percentual(PERCENTUAL);
    }
}
