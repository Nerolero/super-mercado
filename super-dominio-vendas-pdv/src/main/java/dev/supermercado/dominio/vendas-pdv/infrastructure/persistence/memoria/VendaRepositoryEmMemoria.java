package dev.supermercado.dominio.vendas_pdv.infrastructure.persistence.memoria;

import dev.supermercado.dominio.vendas_pdv.domain.model.aggregate.Venda;
import dev.supermercado.dominio.vendas_pdv.domain.model.valueobject.VendaId;
import dev.supermercado.dominio.vendas_pdv.domain.repository.VendaRepository;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação em memória do VendaRepository.
 * Usada enquanto a versão real (JPA) não está pronta ou enquanto outros contextos
 * não terminaram suas interfaces (regra de trabalho isolado).
 */
public class VendaRepositoryEmMemoria implements VendaRepository {

    private final Map<VendaId, Venda> vendas = new ConcurrentHashMap<>();

    @Override
    public Venda salvar(Venda venda) {
        vendas.put(venda.getId(), venda);
        return venda;
    }

    @Override
    public Optional<Venda> buscarPorId(VendaId id) {
        return Optional.ofNullable(vendas.get(id));
    }

    @Override
    public List<Venda> pesquisarPorDia(LocalDate dia) {
        return vendas.values().stream()
                .filter(v -> v.getAbertura().toLocalDate().equals(dia))
                .toList();
    }

    @Override
    public List<Venda> buscarAbertas() {
        return vendas.values().stream()
                .filter(Venda::estaAberta)
                .toList();
    }

    @Override
    public void excluir(VendaId id) {
        vendas.remove(id);
    }

    public List<Venda> listarTodas() {
        return new ArrayList<>(vendas.values());
    }
}
