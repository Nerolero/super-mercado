package br.edu.cesar.lotetag.application.suprimentos;

import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.suprimentos.*;

public class CancelarCompra {
    private final CompraRepository compras;

    public CancelarCompra(CompraRepository compras) {
        this.compras = compras;
    }

    public void executar(CompraId id) {
        Compra compra = compras.buscarPorId(id).orElseThrow(() -> new RegraDeNegocioException("Compra não encontrada"));
        compra.cancelar();
        compras.salvar(compra);
    }
}
