package umc.devapp.assistencia.comando;


public class RemoverOrcamentoComando extends ComandoBase {

    public RemoverOrcamentoComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        servicos.orcamentos().remover(entrada.idObrigatorio());
        return null;
    }
}
