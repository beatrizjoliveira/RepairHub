package umc.devapp.assistencia.seguranca;

/** O toString omite a senha para ela nunca aparecer em logs. */
public record NovoUsuarioRequest(String login, String senha, Papel papel) {

    @Override
    public String toString() {
        return "NovoUsuarioRequest[login=" + login + ", papel=" + papel + "]";
    }
}
