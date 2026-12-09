package br.edu.cesar.supermercado.dominio.motoredr.regra;

/** Lista de consequências decidida pelo William (D93, P9b). Cada tipo tem uma estratégia {@link Consequencia}. */
public enum TipoConsequencia {
	NOTIFICAR_GERENTE("Notificar o gerente"), SUGERIR_PROMOCAO("Sugerir promoção"),
	CRIAR_SUGESTAO_DE_REPOSICAO("Criar sugestão de reposição");

	private final String nome;

	TipoConsequencia(String nome) {
		this.nome = nome;
	}

	public String getNome() {
		return nome;
	}
}
