package umc.devapp.assistencia.dominio;

/** Classe abstrata: concentra o id, definido uma única vez (ao persistir). */
public abstract class Entidade {

    private Long id;

    public Long getId() {
        return id;
    }

    public void definirId(Long novoId) {
        if (id != null) {
            throw new IllegalStateException("O id já foi definido");
        }
        this.id = Validacao.obrigatorio(novoId, "id");
    }
}
