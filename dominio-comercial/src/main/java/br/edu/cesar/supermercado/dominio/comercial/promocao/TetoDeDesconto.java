package br.edu.cesar.supermercado.dominio.comercial.promocao;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;

/**
 * Percentual máximo de desconto permitido pela cooperativa (regra 3, docs/dominio.md §4.2). Valor decidido pelo
 * William: 50% (D89).
 */
public final class TetoDeDesconto {
	public static final BigDecimal DA_COOPERATIVA = new BigDecimal("50");

	private TetoDeDesconto() {
	}

	public static void verificar(BigDecimal percentual) {
		notNull(percentual, "O desconto não pode ser nulo");
		isTrue(percentual.signum() > 0, "O desconto deve ser maior que zero");
		isTrue(percentual.compareTo(DA_COOPERATIVA) <= 0,
				"O desconto não pode passar do teto de " + DA_COOPERATIVA.toPlainString() + "% da cooperativa");
	}
}
