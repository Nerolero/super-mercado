package br.edu.cesar.lotetag.domain.suprimentos;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository {
    Fornecedor salvar(Fornecedor fornecedor);
    Optional<Fornecedor> buscarPorId(FornecedorId id);
    boolean existePorCnpj(Cnpj cnpj);
    List<Fornecedor> buscarTodos();
    void excluir(FornecedorId id);
}
