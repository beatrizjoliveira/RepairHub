package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** Regra da Lista 3: acima de R$ 300 → 10%; acima de R$ 500 → 15%. */
public class DescontoAVista implements RegraDeDesconto {

    private static final Dinheiro FAIXA_BAIXA = Dinheiro.de("300.00");
    private static final Dinheiro FAIXA_ALTA = Dinheiro.de("500.00");

    @Override
    public Dinheiro descontoSobre(Dinheiro subtotal) {
        if (subtotal.maiorQue(FAIXA_ALTA)) {
            return subtotal.percentual(15);
        }
        if (subtotal.maiorQue(FAIXA_BAIXA)) {
            return subtotal.percentual(10);
        }
        return Dinheiro.ZERO;
    }
}
