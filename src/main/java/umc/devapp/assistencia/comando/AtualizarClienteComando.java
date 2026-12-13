package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.ClienteResponse;
import umc.devapp.assistencia.api.NovoClienteRequest;

public class AtualizarClienteComando extends ComandoBase {

    public AtualizarClienteComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        NovoClienteRequest dados = entrada.corpo(NovoClienteRequest.class);
        return ClienteResponse.de(servicos.clientes().atualizar(entrada.idObrigatorio(), dados.paraDominio()));
    }
}
