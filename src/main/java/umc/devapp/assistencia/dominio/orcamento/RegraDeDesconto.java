package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;

/** Strategy: o Orcamento depende desta interface (DIP), não de uma regra concreta. */
public interface RegraDeDesconto {

    Dinheiro descontoSobre(Dinheiro subtotal);
}
