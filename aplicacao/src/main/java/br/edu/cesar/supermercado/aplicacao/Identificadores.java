package br.edu.cesar.supermercado.aplicacao;

import java.util.UUID;

/** Gera os ids das entidades novas (decisoes D48: quem gera o id é o serviço). */
public final class Identificadores {
	private Identificadores() {
	}

	/** Prefixo + 8 caracteres aleatórios, ex.: V-3F9A12BC. */
	public static String novo(String prefixo) {
		return prefixo + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
	}
}
