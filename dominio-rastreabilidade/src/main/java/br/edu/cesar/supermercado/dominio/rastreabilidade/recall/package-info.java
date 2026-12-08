/**
 * Gerenciar Recall (dono: Tomás), dentro do contexto Rastreabilidade (Luís). O recall não altera o Lote
 * diretamente: publica {@link br.edu.cesar.supermercado.dominio.compartilhado.RecallRegistrado} e
 * {@link br.edu.cesar.supermercado.dominio.compartilhado.RecallEncerrado}, e o Lote reage (Observer).
 */
package br.edu.cesar.supermercado.dominio.rastreabilidade.recall;
