package umc.devapp.assistencia.comando;

/** Erro de configuração (a operação existe na lista, mas a classe não pôde ser criada). */
public class ComandoIndisponivelException extends RuntimeException {

    public ComandoIndisponivelException(String operacao, Throwable causa) {
        super("Não foi possível criar o comando " + operacao, causa);
    }
}
