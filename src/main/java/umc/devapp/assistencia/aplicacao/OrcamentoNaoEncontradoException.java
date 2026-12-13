package umc.devapp.assistencia.aplicacao;

public class OrcamentoNaoEncontradoException extends RuntimeException {

    public OrcamentoNaoEncontradoException(Long id) {
        super("Orçamento não encontrado: " + id);
    }
}
