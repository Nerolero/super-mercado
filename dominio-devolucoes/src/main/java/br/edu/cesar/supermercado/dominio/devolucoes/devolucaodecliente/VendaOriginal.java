package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDate;
import java.util.List;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/** O que a devolução precisa saber da venda original (contexto Vendas): data, se foi concluída e os itens. */
public record VendaOriginal(VendaId id, LocalDate data, boolean concluida, List<ItemVendido> itens) {
	public VendaOriginal {
		notNull(id, "A venda não pode ser nula");
		notNull(data, "A data da venda não pode ser nula");
		itens = List.copyOf(itens);
	}

	/** Unidades do lote vendidas nesta venda (o lote pode aparecer em mais de um item). */
	public int quantidadeVendida(LoteId lote) {
		return itens.stream().filter(item -> item.lote().equals(lote)).mapToInt(ItemVendido::quantidade).sum();
	}

	public SkuId skuDoLote(LoteId lote) {
		return itens.stream().filter(item -> item.lote().equals(lote)).map(ItemVendido::sku).findFirst()
				.orElseThrow();
	}

	public record ItemVendido(SkuId sku, LoteId lote, int quantidade) {
		public ItemVendido {
			notNull(sku, "O SKU não pode ser nulo");
			notNull(lote, "O lote não pode ser nulo");
			isTrue(quantidade > 0, "A quantidade deve ser maior que zero");
		}
	}
}
