package br.edu.cesar.lotetag.application.contratos;

import java.time.LocalDate;

import br.edu.cesar.lotetag.domain.estoque.LoteId;

/** Contrato Suprimentos → Estoque (Pessoa 1 chama, Pessoa 2 implementa): a conferência cria lotes. */
public interface CriarLote {
    LoteId criar(NovoLote novoLote);

    record NovoLote(String numero, String produtoId, String compraId, LocalDate dataEntrega, LocalDate validade,
                    int quantidade, String local) {
    }
}
