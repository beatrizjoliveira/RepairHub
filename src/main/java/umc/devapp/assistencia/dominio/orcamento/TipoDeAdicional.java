package umc.devapp.assistencia.dominio.orcamento;

import java.util.function.Function;

/** Catálogo dos adicionais: cada constante sabe criar o seu Decorator (Factory). */
public enum TipoDeAdicional {
    PELICULA_PROTETORA(PeliculaProtetora::new),
    GARANTIA_ESTENDIDA(GarantiaEstendida::new),
    URGENCIA(Urgencia::new);

    private final Function<ItemOrcamento, ItemOrcamento> construtor;

    TipoDeAdicional(Function<ItemOrcamento, ItemOrcamento> construtor) {
        this.construtor = construtor;
    }

    public ItemOrcamento aplicarEm(ItemOrcamento item) {
        return construtor.apply(item);
    }
}
