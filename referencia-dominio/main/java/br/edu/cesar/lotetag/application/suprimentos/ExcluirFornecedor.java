package br.edu.cesar.lotetag.application.suprimentos;

import br.edu.cesar.lotetag.domain.suprimentos.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class ExcluirFornecedor {
    private final FornecedorRepository fornecedores;
    private final CompraRepository compras;

    public ExcluirFornecedor(FornecedorRepository fornecedores, CompraRepository compras) {
        this.fornecedores = fornecedores;
        this.compras = compras;
    }

    public void executar(FornecedorId id) {
        exigir(fornecedores.buscarPorId(id).isPresent(), "Fornecedor não encontrado");
        exigir(!compras.existePorFornecedor(id), "Fornecedor com compras não pode ser excluído");
        fornecedores.excluir(id);
    }
}
