package dev.supermercado.dominio.vendas_pdv.domain.repository;

import dev.supermercado.dominio.vendas_pdv.domain.model.aggregate.Venda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositório de Vendas. Interface do domínio - não depende de Spring nem JPA.
 * Implementação em memória fica na infraestrutura até que outra versão seja definida.
 */
public interface VendaRepository {
    Venda salvar(Venda venda);
    Optional<Venda> buscarPorId(VendaId id);
    List<Venda> pesquisarPorDia(LocalDate dia);
    List<Venda> buscarAbertas();
    void excluir(VendaId id);
}
