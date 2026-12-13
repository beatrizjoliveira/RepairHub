package umc.devapp.assistencia.api;

import java.time.LocalDate;
import umc.devapp.assistencia.dominio.cliente.Cliente;

public record ClienteResponse(Long id, String nome, String telefone, String email, LocalDate dataCadastro) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getTelefone(),
                cliente.getEmail(), cliente.getDataCadastro());
    }
}
