package br.edu.cesar.lotetag.domain.estoque;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Raiz do agregado Categoria. Nome único (verificado no caso de uso) e exclusão só sem produtos. */
public class Categoria {
    private final CategoriaId id;
    private String nome;
    private String descricao;

    public Categoria(CategoriaId id, String nome, String descricao) {
        exigir(id != null, "Identificador da categoria obrigatório");
        this.id = id;
        alterar(nome, descricao);
    }

    public void alterar(String nome, String descricao) {
        exigir(preenchido(nome), "Informe o nome da categoria");
        this.nome = nome.trim();
        this.descricao = descricao;
    }

    public CategoriaId getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
}
