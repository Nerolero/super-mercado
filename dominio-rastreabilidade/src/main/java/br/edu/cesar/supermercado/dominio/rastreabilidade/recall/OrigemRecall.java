package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;

/** Quem ordenou o recall. A cooperativa não abre recall (docs/dominio.md §4.1). */
public enum OrigemRecall {
	ANVISA, FABRICANTE
}
