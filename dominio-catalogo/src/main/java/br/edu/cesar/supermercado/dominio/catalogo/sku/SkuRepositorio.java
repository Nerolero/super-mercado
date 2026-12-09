package br.edu.cesar.supermercado.dominio.catalogo.sku;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

public interface SkuRepositorio {
	void salvar(Sku sku);

	Optional<Sku> obter(SkuId id);
}
