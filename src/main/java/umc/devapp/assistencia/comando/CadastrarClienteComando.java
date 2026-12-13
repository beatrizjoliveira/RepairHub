package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.ClienteResponse;
import umc.devapp.assistencia.api.NovoClienteRequest;

public class CadastrarClienteComando extends ComandoBase {

    public CadastrarClienteComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        NovoClienteRequest requisicao = entrada.corpo(NovoClienteRequest.class);
        return ClienteResponse.de(servicos.clientes().registrar(requisicao.paraDominio()));
    }
}
