package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa.recall;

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
@Table(name = "RECALL")
class RecallJpa {
	@Id
	@Column(name = "ID")
	String id;

	@Column(name = "ORIGEM")
	String origem;

	@Column(name = "SKU")
	String sku;

	@Column(name = "MOTIVO")
	String motivo;

	@Column(name = "ABERTURA")
	LocalDateTime abertura;

	@Column(name = "ETAPA")
	String etapa;

	@Column(name = "DESTINO_FINAL")
	String destinoFinal;

	@Column(name = "ENCERRAMENTO")
	LocalDateTime encerramento;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "TAREFA_DE_RECOLHIMENTO", joinColumns = @JoinColumn(name = "RECALL_ID"))
	@OrderColumn(name = "ORDEM")
	List<TarefaDeRecolhimentoJpa> tarefas = new ArrayList<>();
}

@Embeddable
class TarefaDeRecolhimentoJpa {
	@Column(name = "LOTE")
	String lote;

	@Column(name = "QUANTIDADE_A_RECOLHER")
	int quantidadeARecolher;

	@Column(name = "QUANTIDADE_RECOLHIDA")
	int quantidadeRecolhida;
}
