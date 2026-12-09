package br.edu.cesar.supermercado.dominio.comercial.promocao;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

public interface PromocaoRepositorio {
	void salvar(Promocao promocao);

	Optional<Promocao> obter(PromocaoId id);

	/** Promoções ativas do SKU, de SKU e de lote. */
	List<Promocao> pesquisarAtivas(SkuId sku);
}
