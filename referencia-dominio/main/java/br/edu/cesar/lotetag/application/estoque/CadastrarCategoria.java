package br.edu.cesar.lotetag.application.estoque;

import java.util.UUID;

import br.edu.cesar.lotetag.domain.estoque.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class CadastrarCategoria {
    private final CategoriaRepository categorias;

    public CadastrarCategoria(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    public CategoriaId executar(String nome, String descricao) {
        exigir(nome == null || !categorias.existePorNome(nome.trim()), "Já existe uma categoria com este nome");
        Categoria categoria = new Categoria(new CategoriaId(UUID.randomUUID().toString()), nome, descricao);
        return categorias.salvar(categoria).getId();
    }
}
