package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.suprimentos.*;

public class FornecedorRepositoryEmMemoria extends RepositorioEmMemoria<FornecedorId, Fornecedor> implements FornecedorRepository {
    public FornecedorRepositoryEmMemoria() { super(Fornecedor::getId); }

    @Override public Optional<Fornecedor> buscarPorId(FornecedorId id) { return porId(id); }
    @Override public boolean existePorCnpj(Cnpj cnpj) { return !onde(f -> f.getCnpj().equals(cnpj)).isEmpty(); }
    @Override public List<Fornecedor> buscarTodos() { return todos(); }
    @Override public void excluir(FornecedorId id) { remover(id); }
}
