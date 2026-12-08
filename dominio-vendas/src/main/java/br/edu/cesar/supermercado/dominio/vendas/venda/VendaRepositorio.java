package br.edu.cesar.supermercado.dominio.vendas.venda;

import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

public interface VendaRepositorio {
	void salvar(Venda venda);

	Optional<Venda> obter(VendaId id);
}
