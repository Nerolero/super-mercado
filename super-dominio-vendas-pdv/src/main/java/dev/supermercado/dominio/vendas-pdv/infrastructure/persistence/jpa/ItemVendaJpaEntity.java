package dev.supermercado.dominio.vendas_pdv.infrastructure.persistence.jpa;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidade JPA para Item de Venda.
 * skuId e loteId são apenas Strings (referências a outros contextos).
 */
@Entity
@Table(name = "item_venda")
public class ItemVendaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venda_id", nullable = false)
    private VendaJpaEntity venda;

    @Column(nullable = false)
    private String skuId;

    @Column(nullable = false)
    private String loteId;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false)
    private BigDecimal precoCobrado;

    // Construtor vazio exigido pelo JPA
    public ItemVendaJpaEntity() {}

    public ItemVendaJpaEntity(VendaJpaEntity venda, String skuId, String loteId,
                              int quantidade, BigDecimal precoCobrado) {
        this.venda = venda;
        this.skuId = skuId;
        this.loteId = loteId;
        this.quantidade = quantidade;
        this.precoCobrado = precoCobrado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VendaJpaEntity getVenda() { return venda; }
    public void setVenda(VendaJpaEntity venda) { this.venda = venda; }

    public String getSkuId() { return skuId; }
    public void setSkuId(String skuId) { this.skuId = skuId; }

    public String getLoteId() { return loteId; }
    public void setLoteId(String loteId) { this.loteId = loteId; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoCobrado() { return precoCobrado; }
    public void setPrecoCobrado(BigDecimal precoCobrado) { this.precoCobrado = precoCobrado; }
}
