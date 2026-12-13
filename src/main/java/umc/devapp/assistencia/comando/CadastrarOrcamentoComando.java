package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.NovoOrcamentoRequest;
import umc.devapp.assistencia.api.OrcamentoResponse;
import umc.devapp.assistencia.dominio.Validacao;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;

public class CadastrarOrcamentoComando extends ComandoBase {

    public CadastrarOrcamentoComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        NovoOrcamentoRequest requisicao = entrada.corpo(NovoOrcamentoRequest.class);
        Cliente cliente = servicos.clientes().buscar(Validacao.obrigatorio(requisicao.clienteId(), "clienteId"));
        Orcamento novo = requisicao.paraDominio(cliente, servicos.orcamentos().relogio());
        return OrcamentoResponse.de(servicos.orcamentos().registrar(novo));
    }
}
