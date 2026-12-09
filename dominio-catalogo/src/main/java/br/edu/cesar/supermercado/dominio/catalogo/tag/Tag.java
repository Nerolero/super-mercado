package br.edu.cesar.supermercado.dominio.catalogo.tag;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

/**
 * Rótulo semântico de SKU, usado pelas Regras EDR (raiz do agregado Tags). O id é o próprio nome (ex.: PERECIVEL),
 * que é o que o SKU guarda (D78) e não muda depois de criado. Tag base é do sistema: não pode ser editada nem apagada.
 */
public class Tag {
	private final TagId id;
	private String descricao;
	private final boolean base;

	public Tag(TagId id, String descricao, boolean base) {
		notNull(id, "O nome da tag não pode ser vazio");
		this.id = id;
		this.base = base;
		alterarDescricao(descricao);
	}

	/** Regra 5 (docs/dominio.md §4.2): tag base não pode ser editada. */
	public void editar(String descricao) {
		if (base) {
			throw new IllegalStateException("Tag base não pode ser editada");
		}
		alterarDescricao(descricao);
	}

	/** Regra 5 (docs/dominio.md §4.2): tag base não pode ser apagada. */
	public void verificarSePodeApagar() {
		if (base) {
			throw new IllegalStateException("Tag base não pode ser apagada");
		}
	}

	private void alterarDescricao(String descricao) {
		notBlank(descricao, "A descrição da tag não pode ser vazia");
		isTrue(descricao.length() <= 120, "A descrição da tag deve ter no máximo 120 caracteres");
		this.descricao = descricao.trim();
	}

	public TagId getId() {
		return id;
	}

	public String getDescricao() {
		return descricao;
	}

	public boolean isBase() {
		return base;
	}
}
