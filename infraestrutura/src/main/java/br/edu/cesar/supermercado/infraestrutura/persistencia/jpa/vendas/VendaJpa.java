package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.vendas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

/** Tabela da Venda, separada do agregado do domínio (decisoes D54). */
@Entity
@Table(name = "VENDA")
class VendaJpa {
	@Id
	@Column(name = "ID")
	String id;

	@Column(name = "OPERADOR")
	String operador;

	@Column(name = "ABERTURA")
	LocalDateTime abertura;

	@Column(name = "SITUACAO")
	String situacao;

	@Column(name = "FORMA_PAGAMENTO")
	String formaPagamento;

	@Column(name = "CUPOM_EMITIDO_EM")
	LocalDateTime cupomEmitidoEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ITEM_VENDA", joinColumns = @JoinColumn(name = "VENDA_ID"))
	@OrderColumn(name = "ORDEM")
	List<ItemVendaJpa> itens = new ArrayList<>();
}

@Embeddable
class ItemVendaJpa {
	@Column(name = "SKU")
	String sku;

	@Column(name = "LOTE")
	String lote;

	@Column(name = "DESCRICAO")
	String descricao;

	@Column(name = "QUANTIDADE")
	int quantidade;

	@Column(name = "PRECO_FINAL", precision = 12, scale = 2)
	BigDecimal precoFinal;
}
