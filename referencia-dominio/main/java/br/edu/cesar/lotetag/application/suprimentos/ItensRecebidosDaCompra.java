package br.edu.cesar.lotetag.application.suprimentos;

import br.edu.cesar.lotetag.application.contratos.ConsultarItensRecebidosDaCompra;
import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.suprimentos.CompraId;
import br.edu.cesar.lotetag.domain.suprimentos.CompraRepository;

public class ItensRecebidosDaCompra implements ConsultarItensRecebidosDaCompra {
    private final CompraRepository compras;

    public ItensRecebidosDaCompra(CompraRepository compras) {
        this.compras = compras;
    }

    @Override
    public int quantidadeRecebida(String compraId, String produtoId) {
        return compras.buscarPorId(new CompraId(compraId))
                .orElseThrow(() -> new RegraDeNegocioException("Compra não encontrada"))
                .quantidadeRecebida(produtoId);
    }
}
