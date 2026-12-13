package umc.devapp.assistencia.dominio.orcamento;

import java.util.Objects;
import umc.devapp.assistencia.dominio.Dinheiro;

/** ConcreteComponent: o serviço original (ex.: troca de tela), sem adicionais. */
public class ServicoBase implements ItemOrcamento {

    private final String descricao;
    private final Dinheiro preco;

    public ServicoBase(String descricao, Dinheiro preco) {
        this.descricao = Objects.requireNonNull(descricao, "A descrição é obrigatória");
        this.preco = Objects.requireNonNull(preco, "O preço é obrigatório");
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    @Override
    public Dinheiro custo() {
        return preco;
    }
}
