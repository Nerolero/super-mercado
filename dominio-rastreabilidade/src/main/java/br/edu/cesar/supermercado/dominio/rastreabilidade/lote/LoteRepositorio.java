package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

public interface LoteRepositorio {
	void salvar(Lote lote);

	Optional<Lote> obter(LoteId id);

	boolean existePorNumero(String numero, SkuId sku);

	List<Lote> pesquisarPorSku(SkuId sku);

	List<Lote> pesquisarEmQuarentena();
}
