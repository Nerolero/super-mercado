package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/** Base dos repositórios em memória: usados pelos cenários Cucumber e como implementação provisória dos contratos. */
abstract class RepositorioEmMemoria<ID, T> {
    protected final Map<ID, T> dados = new LinkedHashMap<>();
    private final Function<T, ID> chave;

    RepositorioEmMemoria(Function<T, ID> chave) {
        this.chave = chave;
    }

    public T salvar(T objeto) {
        dados.put(chave.apply(objeto), objeto);
        return objeto;
    }

    protected Optional<T> porId(ID id) {
        return Optional.ofNullable(dados.get(id));
    }

    protected List<T> onde(Predicate<T> filtro) {
        return dados.values().stream().filter(filtro).toList();
    }

    protected List<T> todos() {
        return List.copyOf(dados.values());
    }

    protected void remover(ID id) {
        dados.remove(id);
    }
}
