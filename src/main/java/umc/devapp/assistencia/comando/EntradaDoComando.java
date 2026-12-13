package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.dominio.Validacao;

/** Dados da requisição que o comando recebe: o id da rota (se houver) e o corpo (se houver). */
public record EntradaDoComando(Long id, Object corpo) {

    public Long idObrigatorio() {
        return Validacao.obrigatorio(id, "id");
    }

    public <T> T corpo(Class<T> tipo) {
        return tipo.cast(Validacao.obrigatorio(corpo, "corpo da requisição"));
    }
}
