package br.edu.cesar.lotetag.application.contratos;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import br.edu.cesar.lotetag.domain.estoque.StatusLote;

/** Contrato Estoque → Qualidade: lista de lotes comprados do produto (inclusive esgotados) para o recall. */
public interface ConsultarLotesRecebidosDoProduto {
    List<LoteRecebido> consultar(String produtoId);

    record LoteRecebido(String loteId, String numero, String compraId, LocalDate dataEntrega, LocalDate validade,
                        int quantidade, StatusLote status, Map<String, Integer> locais) {
    }
}
