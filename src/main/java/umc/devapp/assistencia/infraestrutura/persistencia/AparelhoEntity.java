package umc.devapp.assistencia.infraestrutura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "aparelhos")
public class AparelhoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String sistemaOperacional;

    @Column(nullable = false)
    String armazenamento;

    @Column(nullable = false, length = 15)
    String imei;

    String cor;
    String numeroDeSerie;

    @Column(nullable = false)
    String defeitoRelatado;

    String estadoFisico;
    String acessoriosEntregues;

    @Column(nullable = false)
    LocalDate dataEntrada;

    String observacoes;

    protected AparelhoEntity() {
    }
}
