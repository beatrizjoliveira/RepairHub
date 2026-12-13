package umc.devapp.assistencia.aplicacao;

public class ClienteNaoEncontradoException extends RuntimeException {

    public ClienteNaoEncontradoException(Long id) {
        super("Cliente não encontrado: " + id);
    }
}
