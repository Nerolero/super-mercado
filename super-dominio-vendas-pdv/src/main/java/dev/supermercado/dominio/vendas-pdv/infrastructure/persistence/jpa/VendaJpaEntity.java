package dev.supermercado.dominio.vendas_pdv.infrastructure.persistence.jpa;

import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.FormaPagamento;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.SituacaoVenda;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA separada do domínio.
 * O domínio não conhece JPA — esta entidade vive apenas na infraestrutura.
 * Mapeamento 1:N com ItemVendaJpaEntity.
 */
@Entity
@Table(name = "venda")
public class VendaJpaEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String caixa;

    @Column(nullable = false)
    private LocalDateTime abertura;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoVenda situacao;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento")
    private FormaPagamento formaPagamento;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVendaJpaEntity> itens = new ArrayList<>();

    // Construtor vazio exigido pelo JPA
    public VendaJpaEntity() {}

    public VendaJpaEntity(String id, String caixa, LocalDateTime abertura,
                          SituacaoVenda situacao, BigDecimal total,
                          FormaPagamento formaPagamento) {
        this.id = id;
        this.caixa = caixa;
        this.abertura = abertura;
        this.situacao = situacao;
        this.total = total;
        this.formaPagamento = formaPagamento;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCaixa() { return caixa; }
    public void setCaixa(String caixa) { this.caixa = caixa; }

    public LocalDateTime getAbertura() { return abertura; }
    public void setAbertura(LocalDateTime abertura) { this.abertura = abertura; }

    public SituacaoVenda getSituacao() { return situacao; }
    public void setSituacao(SituacaoVenda situacao) { this.situacao = situacao; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }

    public List<ItemVendaJpaEntity> getItens() { return itens; }
    public void setItens(List<ItemVendaJpaEntity> itens) { this.itens = itens; }
}
