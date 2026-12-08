package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/**
 * Tarefa de recolhimento: afazer do gerente para retirar um lote da prateleira. Pertence ao agregado Recall
 * e é identificada pelo lote dentro do recall.
 * INV-RECALL-2 O recolhido não passa do a recolher.
 */
public class TarefaDeRecolhimento {
	private final LoteId lote;
	private final int quantidadeARecolher;
	private int quantidadeRecolhida;

	public TarefaDeRecolhimento(LoteId lote, int quantidadeARecolher) {
		this(lote, quantidadeARecolher, 0);
	}

	public TarefaDeRecolhimento(LoteId lote, int quantidadeARecolher, int quantidadeRecolhida) {
		notNull(lote, "O lote da tarefa não pode ser nulo");
		isTrue(quantidadeARecolher >= 0, "A quantidade a recolher não pode ser negativa");
		isTrue(quantidadeRecolhida >= 0, "A quantidade recolhida não pode ser negativa");
		isTrue(quantidadeRecolhida <= quantidadeARecolher, "O recolhido não pode passar do a recolher");
		this.lote = lote;
		this.quantidadeARecolher = quantidadeARecolher;
		this.quantidadeRecolhida = quantidadeRecolhida;
	}

	void registrarRecolhimento(int quantidade) {
		isTrue(quantidade > 0, "A quantidade recolhida deve ser maior que zero");
		isTrue(quantidadeRecolhida + quantidade <= quantidadeARecolher, "O recolhido não pode passar do a recolher");
		quantidadeRecolhida += quantidade;
	}

	public boolean concluida() {
		return quantidadeRecolhida == quantidadeARecolher;
	}

	public LoteId getLote() {
		return lote;
	}

	public int getQuantidadeARecolher() {
		return quantidadeARecolher;
	}

	public int getQuantidadeRecolhida() {
		return quantidadeRecolhida;
	}

	@Override
	public String toString() {
		return lote + " " + quantidadeRecolhida + "/" + quantidadeARecolher;
	}
}
