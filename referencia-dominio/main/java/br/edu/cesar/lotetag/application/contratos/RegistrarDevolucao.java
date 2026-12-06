package br.edu.cesar.lotetag.application.contratos;

import br.edu.cesar.lotetag.domain.qualidade.DevolucaoId;
import br.edu.cesar.lotetag.domain.qualidade.MotivoDevolucao;

/** Contrato Suprimentos → Qualidade (Pessoa 1 chama, Pessoa 3 implementa): item avariado ou recusado. */
public interface RegistrarDevolucao {
    DevolucaoId registrarDaConferencia(String compraId, String produtoId, int quantidade, MotivoDevolucao motivo);
}
