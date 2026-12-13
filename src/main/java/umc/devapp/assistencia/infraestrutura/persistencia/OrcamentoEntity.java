package umc.devapp.assistencia.infraestrutura.persistencia;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

@Entity
@Table(name = "orcamentos")
public class OrcamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    ClienteEntity cliente;

    @OneToOne(cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
    @JoinColumn(name = "aparelho_id")
    AparelhoEntity aparelho;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "orcamento_id")
    @OrderBy("id ASC")
    List<ItemEntity> itens = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal desconto;

    @Column(nullable = false)
    LocalDate dataCriacao;

    @Column(nullable = false)
    LocalDate validadeAte;

    int prazoEntregaDias;
    int garantiaDias;
    String tecnicoResponsavel;
    String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    StatusOrcamento status;

    protected OrcamentoEntity() {
    }
}
