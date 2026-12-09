package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.Objects;

/** Uma comparação "campo operador valor" (ex.: Dias para vencer ≤ 3). As condições da regra se juntam com E. */
public class Condicao {
	private final CampoCondicao campo;
	private final Operador operador;
	private final String valor;

	public Condicao(CampoCondicao campo, Operador operador, String valor) {
		notNull(campo, "Informe o campo da condição");
		notNull(operador, "Informe o operador da condição");
		notBlank(valor, "Informe o valor da condição");
		isTrue(campo.aceita(operador), "A condição " + campo.getNome() + " não aceita o operador " + operador.getSimbolo());
		if (campo.isNumerico()) {
			isTrue(valor.trim().matches("\\d{1,6}"), "O valor de " + campo.getNome() + " deve ser um número inteiro");
		}
		this.campo = campo;
		this.operador = operador;
		this.valor = valor.trim();
	}

	/** Falsa quando o fato não traz o dado que o campo testa. */
	public boolean avaliar(Fato fato) {
		return switch (campo) {
		case TAG -> fato.getTags().contains(valor);
		case ESTOQUE_DISPONIVEL -> fato.getEstoqueDisponivel() != null
				&& operador.comparar(fato.getEstoqueDisponivel(), Integer.parseInt(valor));
		case DIAS_PARA_VENCER -> fato.getDiasParaVencer() != null
				&& operador.comparar(fato.getDiasParaVencer(), Integer.parseInt(valor));
		};
	}

	public CampoCondicao getCampo() {
		return campo;
	}

	public Operador getOperador() {
		return operador;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Condicao outra && campo == outra.campo && operador == outra.operador
				&& valor.equals(outra.valor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(campo, operador, valor);
	}

	@Override
	public String toString() {
		return campo.getNome() + " " + operador.getSimbolo() + " " + valor;
	}
}
