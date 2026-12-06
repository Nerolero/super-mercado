package br.edu.cesar.lotetag.application.suprimentos;

import java.util.UUID;

import br.edu.cesar.lotetag.domain.suprimentos.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

public class CadastrarFornecedor {
    private final FornecedorRepository fornecedores;

    public CadastrarFornecedor(FornecedorRepository fornecedores) {
        this.fornecedores = fornecedores;
    }

    public FornecedorId executar(String nome, String cnpj, String contato) {
        Cnpj numero = new Cnpj(cnpj);
        exigir(!fornecedores.existePorCnpj(numero), "CNPJ já cadastrado para outro fornecedor");
        Fornecedor fornecedor = new Fornecedor(new FornecedorId(UUID.randomUUID().toString()), nome, numero, contato);
        return fornecedores.salvar(fornecedor).getId();
    }
}
