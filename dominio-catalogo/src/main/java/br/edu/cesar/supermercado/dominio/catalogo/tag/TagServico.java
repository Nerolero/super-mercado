package br.edu.cesar.supermercado.dominio.catalogo.tag;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

/** Gerenciar Tags (William): criar, editar e apagar tags customizadas. As tags base vêm da migração V200. */
public class TagServico {
	private final TagRepositorio repositorio;

	public TagServico(TagRepositorio repositorio) {
		notNull(repositorio, "O repositório de tags não pode ser nulo");
		this.repositorio = repositorio;
	}

	/** Cria uma tag customizada (base = false). O nome vira o id e não muda depois. */
	public TagId criar(String nome, String descricao) {
		notBlank(nome, "O nome da tag não pode ser vazio");
		var nomeLimpo = nome.trim();
		// D87: mesmo formato das tags que o SKU já usa (PERECIVEL, ALTO_GIRO), até 30 caracteres
		isTrue(nomeLimpo.matches("[A-Z0-9_]{1,30}"),
				"O nome da tag deve ter até 30 letras maiúsculas, números ou _ (ex.: ALTO_LUCRO)");
		var id = new TagId(nomeLimpo);
		if (repositorio.obter(id).isPresent()) {
			throw new IllegalStateException("Já existe uma tag com este nome");
		}
		repositorio.salvar(new Tag(id, descricao, false));
		return id;
	}

	public void editar(TagId id, String descricao) {
		var tag = obter(id);
		tag.editar(descricao);
		repositorio.salvar(tag);
	}

	public void apagar(TagId id) {
		var tag = obter(id);
		tag.verificarSePodeApagar();
		// D88: o SKU guarda o id da tag sem verificar (D78); apagar deixaria o produto com uma tag que não existe
		if (repositorio.emUsoPorSku(id)) {
			throw new IllegalStateException("Tag usada por produto não pode ser apagada");
		}
		repositorio.apagar(id);
	}

	private Tag obter(TagId id) {
		notNull(id, "O nome da tag não pode ser vazio");
		return repositorio.obter(id).orElseThrow(() -> new IllegalStateException("Tag não encontrada"));
	}
}
