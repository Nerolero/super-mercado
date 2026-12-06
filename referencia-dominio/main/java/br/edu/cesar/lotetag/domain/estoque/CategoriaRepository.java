package br.edu.cesar.lotetag.domain.estoque;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    Categoria salvar(Categoria categoria);
    Optional<Categoria> buscarPorId(CategoriaId id);
    boolean existePorNome(String nome);
    List<Categoria> buscarTodas();
    void excluir(CategoriaId id);
}
