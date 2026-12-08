package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import java.util.List;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

public interface DevolucaoDeClienteRepositorio {
	void salvar(DevolucaoDeCliente devolucao);

	Optional<DevolucaoDeCliente> obter(DevolucaoDeClienteId id);

	List<DevolucaoDeCliente> pesquisarPorVenda(VendaId venda);
}
