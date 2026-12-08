package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/** Porta para Vendas: a venda original da devolução, referenciada só pelo VendaId. */
public interface ConsultaDeVendaOriginal {
	Optional<VendaOriginal> obter(VendaId venda);
}
