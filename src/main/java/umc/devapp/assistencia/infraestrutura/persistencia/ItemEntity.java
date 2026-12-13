package umc.devapp.assistencia.infraestrutura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Guarda o item já decorado: descrição final e custo final (foto do preço na data do orçamento). */
@Entity
@Table(name = "itens_orcamento")
public class ItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal custo;

    protected ItemEntity() {
    }

    static ItemEntity de(String descricao, BigDecimal custo) {
        ItemEntity item = new ItemEntity();
        item.descricao = descricao;
        item.custo = custo;
        return item;
    }
}
