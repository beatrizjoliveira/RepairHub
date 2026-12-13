package umc.devapp.assistencia.infraestrutura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteJpa extends JpaRepository<ClienteEntity, Long> {
}
