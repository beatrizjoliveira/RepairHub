package umc.devapp.assistencia.dominio.orcamento;

import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.Validacao;

/** Valor já calculado e guardado no orçamento (usado ao reconstituir do banco). */
public class DescontoFixo implements RegraDeDesconto {

    private final Dinheiro valor;

    public DescontoFixo(Dinheiro valor) {
        this.valor = Validacao.obrigatorio(valor, "valor do desconto");
    }

    @Override
    public Dinheiro descontoSobre(Dinheiro subtotal) {
        return valor;
    }
}
