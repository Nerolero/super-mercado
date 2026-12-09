package br.edu.cesar.supermercado.dominio.motoredr.regra;

/** Resposta do teste da regra: se dispararia e o que a consequência faria. Nada é executado nem gravado. */
public record ResultadoDoTeste(boolean dispararia, String evento, String consequencia) {
}
