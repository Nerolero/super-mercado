package br.edu.cesar.supermercado.aplicacao.catalogo.sku;

import java.util.List;
import java.util.Optional;

public interface SkuRepositorioAplicacao {
	/** SKUs por descrição, na ordem alfabética; filtros nulos não filtram. {@code texto} busca na descrição ou no GTIN. */
	List<SkuResumo> pesquisarResumos(String texto, String categoria, String situacao);

	Optional<SkuResumo> obterResumo(String id);

	/** Ids das tags do SKU, na ordem em que foram informadas. */
	List<String> pesquisarTags(String id);
}
