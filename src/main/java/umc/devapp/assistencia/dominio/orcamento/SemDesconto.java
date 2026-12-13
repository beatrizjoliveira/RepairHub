package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

public class SemDesconto implements RegraDeDesconto {

    @Override
    public Dinheiro descontoSobre(Dinheiro subtotal) {
        return Dinheiro.ZERO;
    }
}
