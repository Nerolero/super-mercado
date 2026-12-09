package br.edu.cesar.supermercado.dominio.motoredr.regra;

/** Tipo de evento que inicia a avaliação da regra (docs/dominio.md §4.1 e §4.3). */
public enum Gatilho {
	SELL_OUT_REGISTRADO("Venda registrada"), VALIDADE_PROXIMA("Validade próxima"), ESTOQUE_BAIXO("Estoque baixo");

	private final String nome;

	Gatilho(String nome) {
		this.nome = nome;
	}

	public String getNome() {
		return nome;
	}
}
