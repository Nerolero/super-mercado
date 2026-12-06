package br.edu.cesar.lotetag.application.suprimentos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.cesar.lotetag.domain.estoque.ProdutoId;
import br.edu.cesar.lotetag.domain.estoque.ProdutoRepository;
import br.edu.cesar.lotetag.domain.suprimentos.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class CriarCompra {
    private final CompraRepository compras;
    private final FornecedorRepository fornecedores;
    private final ProdutoRepository produtos;

    public CriarCompra(CompraRepository compras, FornecedorRepository fornecedores, ProdutoRepository produtos) {
        this.compras = compras;
        this.fornecedores = fornecedores;
        this.produtos = produtos;
    }

    public CompraId executar(NovaCompra nova) {
        FornecedorId fornecedorId = new FornecedorId(nova.fornecedorId());
        exigir(fornecedores.buscarPorId(fornecedorId).isPresent(), "Fornecedor não encontrado");
        List<ItemCompra> itens = nova.itens() == null ? List.of() : nova.itens().stream()
                .map(i -> new ItemCompra(i.produtoId(), i.quantidade(), i.custoUnitario())).toList();
        for (ItemCompra item : itens) {
            exigir(produtos.buscarPorId(new ProdutoId(item.produtoId())).isPresent(), "Produto não encontrado");
        }
        Compra compra = Compra.criar(compras.proximoNumero(), fornecedorId, nova.entregaPrevista(), itens);
        return compras.salvar(compra).getId();
    }

    public record NovaCompra(String fornecedorId, LocalDateTime entregaPrevista, List<NovoItem> itens) {
    }

    public record NovoItem(String produtoId, int quantidade, BigDecimal custoUnitario) {
    }
}
