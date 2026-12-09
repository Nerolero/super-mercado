package br.edu.cesar.supermercado.dominio.comercial.preco;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Preço de venda do SKU cadastrado no Catálogo, sem desconto. */
// Pattern: Decorator — componente concreto
public class PrecoBase implements Preco {
	private final BigDecimal precoDeVenda;

	public PrecoBase(BigDecimal precoDeVenda) {
		notNull(precoDeVenda, "O preço de venda não pode ser nulo");
		isTrue(precoDeVenda.signum() > 0, "O preço de venda deve ser maior que zero");
		this.precoDeVenda = precoDeVenda.setScale(2, RoundingMode.HALF_UP);
	}

	@Override
	public BigDecimal getValor() {
		return precoDeVenda;
	}

	@Override
	public String getDescricao() {
		return "R$ " + precoDeVenda.toPlainString();
	}
}
