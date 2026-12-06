package br.edu.cesar.lotetag.application.contratos;

/** Contrato Estoque → Qualidade e Tarefas: bloqueio manual e bloqueio por recall. */
public interface BloquearLote {
    void bloquear(String loteId, String motivo);

    void colocarEmRecall(String loteId);
}
