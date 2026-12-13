package umc.devapp.assistencia.infraestrutura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoJpa extends JpaRepository<OrcamentoEntity, Long> {

    boolean existsByClienteId(Long clienteId);
}
