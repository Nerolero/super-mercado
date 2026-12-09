/**
 * Implementações simples das portas que o Tomás usa de contextos que ainda não terminaram: Comercial (William, preço
 * final) e Motor EDR (William, auditoria). Catálogo e Rastreabilidade (Luís) já usam os adaptadores reais da camada de
 * aplicação (D81). Regra do grupo: "enquanto o outro não terminou, use uma implementação simples da interface dele; a
 * versão real entra depois". Quando a versão real existir, basta apagar a classe daqui que implementa a mesma porta.
 */
package br.edu.cesar.supermercado.infraestrutura.provisorio;
