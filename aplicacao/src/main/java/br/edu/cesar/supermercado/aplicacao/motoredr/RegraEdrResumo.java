package br.edu.cesar.supermercado.aplicacao.motoredr;

import java.util.List;

/** Regra EDR para a tela, com as condições já como campos simples. */
public record RegraEdrResumo(String id, String nome, String gatilho, List<CondicaoResumo> condicoes,
		String consequencia, String situacao) {

	public record CondicaoResumo(String campo, String operador, String valor) {
	}
}
