package br.edu.cesar.supermercado.dominio.motoredr.regra;

public enum Operador {
	IGUAL("="), MENOR("<"), MENOR_OU_IGUAL("≤");

	private final String simbolo;

	Operador(String simbolo) {
		this.simbolo = simbolo;
	}

	public String getSimbolo() {
		return simbolo;
	}

	boolean comparar(int valorDoFato, int valorDaCondicao) {
		return switch (this) {
		case IGUAL -> valorDoFato == valorDaCondicao;
		case MENOR -> valorDoFato < valorDaCondicao;
		case MENOR_OU_IGUAL -> valorDoFato <= valorDaCondicao;
		};
	}
}
