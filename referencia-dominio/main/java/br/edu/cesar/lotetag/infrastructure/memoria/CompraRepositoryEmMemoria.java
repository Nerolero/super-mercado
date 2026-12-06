package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.lotetag.domain.suprimentos.*;

public class CompraRepositoryEmMemoria extends RepositorioEmMemoria<CompraId, Compra> implements CompraRepository {
    private int ultimoNumero = 0;

    public CompraRepositoryEmMemoria() { super(Compra::getId); }

    @Override public Optional<Compra> buscarPorId(CompraId id) { return porId(id); }
    @Override public List<Compra> buscarPendentes() { return onde(c -> c.getSituacao() == SituacaoCompra.PENDENTE); }
    @Override public boolean existePorFornecedor(FornecedorId fornecedorId) { return !onde(c -> c.getFornecedorId().equals(fornecedorId)).isEmpty(); }
    @Override public CompraId proximoNumero() { return new CompraId(String.format("C-%03d", ++ultimoNumero)); }
}
