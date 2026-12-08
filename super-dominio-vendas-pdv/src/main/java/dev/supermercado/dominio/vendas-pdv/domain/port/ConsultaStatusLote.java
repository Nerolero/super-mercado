package dev.supermercado.dominio.vendas_pdv.domain.port;

/**
 * Porta de saída (outgoing port) para consultar status de um lote no contexto Rastreabilidade.
 * O domínio de Vendas PDV não conhece a classe Lote de outro contexto — recebe apenas loteId (String).
 */
public interface ConsultaStatusLote {
    boolean estaEmQuarentena(String loteId);
    boolean estaBloqueado(String loteId);
    boolean estaEmRecall(String loteId);
}
