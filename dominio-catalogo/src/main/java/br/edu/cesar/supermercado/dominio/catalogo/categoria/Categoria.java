package br.edu.cesar.supermercado.dominio.catalogo.categoria;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

/** Classificação mercadológica do SKU. Lista fixa carregada por migração SQL, só leitura (D41/D79). */
public class Categoria {
	private final CategoriaId id;
	private final String nome;

	public Categoria(CategoriaId id, String nome) {
		notNull(id, "O id da categoria não pode ser nulo");
		notBlank(nome, "O nome da categoria não pode ser vazio");
		this.id = id;
		this.nome = nome;
	}

	public CategoriaId getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}
}
