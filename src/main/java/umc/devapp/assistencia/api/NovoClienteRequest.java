package umc.devapp.assistencia.api;

import umc.devapp.assistencia.dominio.cliente.Cliente;

public record NovoClienteRequest(String nome, String telefone, String email) {

    public Cliente paraDominio() {
        return new Cliente(nome, telefone, email);
    }
}
