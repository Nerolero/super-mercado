package br.edu.cesar.supermercado.dominio.catalogo.tag;

import java.util.Optional;

public interface TagRepositorio {
	void salvar(Tag tag);

	Optional<Tag> obter(TagId id);

	void apagar(TagId id);

	/** Se algum SKU (ativo ou inativo) guarda esta tag. */
	boolean emUsoPorSku(TagId id);
}
