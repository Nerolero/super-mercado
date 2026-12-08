package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.devolucoes;

import java.time.LocalDate;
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

@Entity
@Table(name = "DEVOLUCAO_DE_CLIENTE")
class DevolucaoDeClienteJpa {
	@Id
	@Column(name = "ID")
	String id;

	@Column(name = "VENDA")
	String venda;

	@Column(name = "SKU")
	String sku;

	@Column(name = "LOTE")
	String lote;

	@Column(name = "QUANTIDADE")
	int quantidade;

	@Column(name = "MOTIVO")
	String motivo;

	@Column(name = "REGISTRADA_EM")
	LocalDateTime registradaEm;

	@Column(name = "DESTINACAO")
	String destinacao;

	@Column(name = "DESTINADA_EM")
	LocalDateTime destinadaEm;
}

@Entity
@Table(name = "DEVOLUCAO_AO_CD")
class DevolucaoAoCdJpa {
	@Id
	@Column(name = "ID")
	String id;

	@Column(name = "MOTIVO")
	String motivo;

	@Column(name = "ABERTURA")
	LocalDateTime abertura;

	@Column(name = "SITUACAO")
	String situacao;

	@Column(name = "GUIA_NUMERO")
	String guiaNumero;

	@Column(name = "GUIA_DATA")
	LocalDate guiaData;

	@Column(name = "CONCLUSAO")
	LocalDateTime conclusao;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ITEM_DEVOLUCAO_AO_CD", joinColumns = @JoinColumn(name = "DEVOLUCAO_ID"))
	@OrderColumn(name = "ORDEM")
	List<ItemDevolucaoAoCdJpa> itens = new ArrayList<>();
}

@Embeddable
class ItemDevolucaoAoCdJpa {
	@Column(name = "LOTE")
	String lote;

	@Column(name = "SKU")
	String sku;

	@Column(name = "QUANTIDADE")
	int quantidade;
}
