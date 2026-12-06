package br.edu.cesar.lotetag.domain.estoque;

import java.time.LocalDate;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Ocorrência gerada por uma tarefa recorrente para um lote. Entidade interna do agregado TarefaRecorrente. */
public class Tarefa {
    private final TarefaId id;
    private final LoteId loteId;
    private final LocalDate prazo;
    private LocalDate feitaEm;

    public Tarefa(TarefaId id, LoteId loteId, LocalDate prazo, LocalDate feitaEm) {
        exigir(id != null && loteId != null && prazo != null, "Tarefa incompleta");
        this.id = id;
        this.loteId = loteId;
        this.prazo = prazo;
        this.feitaEm = feitaEm;
    }

    void concluir(LocalDate hoje) {
        exigir(feitaEm == null, "Tarefa já foi feita");
        feitaEm = hoje;
    }

    public SituacaoTarefa situacao(LocalDate hoje) {
        if (feitaEm != null) return SituacaoTarefa.FEITA;
        return hoje.isAfter(prazo) ? SituacaoTarefa.ATRASADA : SituacaoTarefa.A_FAZER;
    }

    public TarefaId getId() { return id; }
    public LoteId getLoteId() { return loteId; }
    public LocalDate getPrazo() { return prazo; }
    public LocalDate getFeitaEm() { return feitaEm; }
}
