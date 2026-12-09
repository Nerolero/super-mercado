package br.edu.cesar.supermercado.dominio.motoredr.regra;

import java.util.Set;

/**
 * Campos fixos que a condição pode testar (D92, P9b): cada campo vale para certos gatilhos e aceita certos
 * operadores. A tag só se compara por igualdade (o SKU tem a tag); os números aceitam =, < e ≤.
 */
public enum CampoCondicao {
	TAG("Tag do produto", Set.of(Gatilho.values()), Set.of(Operador.IGUAL)),
	ESTOQUE_DISPONIVEL("Estoque disponível", Set.of(Gatilho.SELL_OUT_REGISTRADO, Gatilho.ESTOQUE_BAIXO),
			Set.of(Operador.values())),
	DIAS_PARA_VENCER("Dias para vencer", Set.of(Gatilho.VALIDADE_PROXIMA), Set.of(Operador.values()));

	private final String nome;
	private final Set<Gatilho> gatilhos;
	private final Set<Operador> operadores;

	CampoCondicao(String nome, Set<Gatilho> gatilhos, Set<Operador> operadores) {
		this.nome = nome;
		this.gatilhos = gatilhos;
		this.operadores = operadores;
	}

	public String getNome() {
		return nome;
	}

	public boolean valePara(Gatilho gatilho) {
		return gatilhos.contains(gatilho);
	}

	public boolean aceita(Operador operador) {
		return operadores.contains(operador);
	}

	public boolean isNumerico() {
		return this != TAG;
	}
}
