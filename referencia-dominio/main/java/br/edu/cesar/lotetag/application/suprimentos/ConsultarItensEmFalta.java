package br.edu.cesar.lotetag.application.suprimentos;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

import br.edu.cesar.lotetag.domain.estoque.*;
import br.edu.cesar.lotetag.domain.suprimentos.Compra;
import br.edu.cesar.lotetag.domain.suprimentos.CompraRepository;

/** Produtos ativos com estoque disponível abaixo do mínimo, com a compra pendente que os repõe. */
public class ConsultarItensEmFalta {
    private final ProdutoRepository produtos;
    private final LoteRepository lotes;
    private final CompraRepository compras;
    private final Clock relogio;

    public ConsultarItensEmFalta(ProdutoRepository produtos, LoteRepository lotes, CompraRepository compras, Clock relogio) {
        this.produtos = produtos;
        this.lotes = lotes;
        this.compras = compras;
        this.relogio = relogio;
    }

    public List<ItemEmFalta> executar() {
        LocalDate hoje = LocalDate.now(relogio);
        List<Compra> pendentes = compras.buscarPendentes();
        List<ItemEmFalta> resultado = new ArrayList<>();
        for (Produto p : produtos.buscarTodos()) {
            int disponivel = CalculoDeEstoque.estoqueDisponivel(lotes.buscarPorProduto(p.getId()), hoje);
            if (p.emFalta(disponivel)) {
                Optional<String> compra = pendentes.stream().filter(c -> c.item(p.getId().valor()).isPresent())
                        .map(c -> c.getId().valor()).findFirst();
                resultado.add(new ItemEmFalta(p.getId().valor(), p.getNome(), disponivel, p.getEstoqueMinimo(),
                        p.getEstoqueMinimo() - disponivel, compra.orElse(null)));
            }
        }
        return resultado;
    }

    public record ItemEmFalta(String produtoId, String nome, int estoqueDisponivel, int estoqueMinimo, int falta,
                              String compraPendente) {
    }
}
