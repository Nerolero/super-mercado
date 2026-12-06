package br.edu.cesar.lotetag.domain.qualidade;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DevolucaoRepository {
    Devolucao salvar(Devolucao devolucao);
    Optional<Devolucao> buscarPorId(DevolucaoId id);
    int quantidadeJaDevolvida(String compraId, String produtoId);
    List<Devolucao> buscarPorPeriodo(LocalDate inicio, LocalDate fim);
    /** Próximo número livre, no formato DV-008. */
    DevolucaoId proximoNumero();
}
