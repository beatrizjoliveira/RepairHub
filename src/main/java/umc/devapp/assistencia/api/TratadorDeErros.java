package umc.devapp.assistencia.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import umc.devapp.assistencia.aplicacao.ClienteNaoEncontradoException;
import umc.devapp.assistencia.aplicacao.OrcamentoNaoEncontradoException;

/** Traduz as exceções do domínio em códigos HTTP. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler({OrcamentoNaoEncontradoException.class, ClienteNaoEncontradoException.class})
    public ResponseEntity<ErroResponse> naoEncontrado(RuntimeException erro) {
        return resposta(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> requisicaoInvalida(IllegalArgumentException erro) {
        return resposta(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErroResponse> conflito(IllegalStateException erro) {
        return resposta(HttpStatus.CONFLICT, erro.getMessage());
    }

    /** JSON malformado, corpo ausente, campo desconhecido, valor de enum ou data inválidos. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> corpoInvalido(HttpMessageNotReadableException erro) {
        // Mensagem fixa: o texto do erro do Jackson revelaria detalhes internos.
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição ausente ou inválido. Confira o JSON, os nomes dos campos, "
                        + "os valores permitidos e as datas (AAAA-MM-DD)");
    }

    /** Ex.: GET /api/clientes/abc (id que não é número). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> parametroInvalido(MethodArgumentTypeMismatchException erro) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro: " + erro.getName());
    }

    /** Ex.: texto maior que a coluna do banco ou valor numérico grande demais. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> violacaoDoBanco(DataIntegrityViolationException erro) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Os dados não puderam ser gravados: algum campo excede o tamanho ou o valor permitido");
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroResponse(mensagem));
    }
}
