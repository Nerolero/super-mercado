package br.edu.cesar.supermercado.dominio.comercial.preco;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.edu.cesar.supermercado.dominio.comercial.promocao.Promocao;

/**
 * Aplica o desconto de uma promoção sobre o preço que embrulha. Os descontos se acumulam: cada camada desconta
 * sobre o valor já descontado da anterior, arredondando para centavos (meio para cima) em cada camada (D91).
 */
// Pattern: Decorator — decorador concreto
public class PrecoComPromocao implements Preco {
	private static final BigDecimal CEM = new BigDecimal("100");
	private final Preco embrulhado;
	private final Promocao promocao;

	public PrecoComPromocao(Preco embrulhado, Promocao promocao) {
		notNull(embrulhado, "O preço embrulhado não pode ser nulo");
		notNull(promocao, "A promoção não pode ser nula");
		this.embrulhado = embrulhado;
		this.promocao = promocao;
	}

	@Override
	public BigDecimal getValor() {
		var fator = CEM.subtract(promocao.getPercentual()).divide(CEM);
		return embrulhado.getValor().multiply(fator).setScale(2, RoundingMode.HALF_UP);
	}

	@Override
	public String getDescricao() {
		return embrulhado.getDescricao() + " − " + promocao.getPercentual().stripTrailingZeros().toPlainString() + "% ("
				+ promocao.getNome() + ")";
	}
}
