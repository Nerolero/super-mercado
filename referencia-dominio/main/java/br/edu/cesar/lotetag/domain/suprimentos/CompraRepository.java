package br.edu.cesar.lotetag.domain.suprimentos;

import java.util.List;
import java.util.Optional;

public interface CompraRepository {
    Compra salvar(Compra compra);
    Optional<Compra> buscarPorId(CompraId id);
    List<Compra> buscarPendentes();
    boolean existePorFornecedor(FornecedorId fornecedorId);
    /** Próximo número livre, no formato C-005. */
    CompraId proximoNumero();
}
