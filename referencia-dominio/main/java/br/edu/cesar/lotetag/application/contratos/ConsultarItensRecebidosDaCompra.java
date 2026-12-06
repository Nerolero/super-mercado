package br.edu.cesar.lotetag.application.contratos;

/** Contrato Suprimentos → Qualidade: quanto de um produto foi aceito na conferência da compra. */
public interface ConsultarItensRecebidosDaCompra {
    int quantidadeRecebida(String compraId, String produtoId);
}
