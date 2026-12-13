package umc.devapp.assistencia.comando;

/** Superclasse dos comandos: guarda os serviços recebidos no construtor. */
public abstract class ComandoBase implements Comando {

    protected final Servicos servicos;

    protected ComandoBase(Servicos servicos) {
        this.servicos = servicos;
    }
}
