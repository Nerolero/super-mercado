package br.edu.cesar.supermercado.aplicacao.auditoria;

import java.time.LocalDateTime;

/** Execução de regra do Motor EDR (William), só para leitura na Auditoria do EDR. */
public record ExecucaoDeRegraResumo(LocalDateTime dataHora, String regra, String gatilho, String evento,
		String consequencia) {
}
