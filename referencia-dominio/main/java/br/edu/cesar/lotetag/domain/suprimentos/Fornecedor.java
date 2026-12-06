package br.edu.cesar.lotetag.domain.suprimentos;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** Raiz do agregado Fornecedor. A unicidade do CNPJ é verificada no caso de uso, pelo repositório. */
public class Fornecedor {
    private final FornecedorId id;
    private String nome;
    private final Cnpj cnpj;
    private String contato;

    public Fornecedor(FornecedorId id, String nome, Cnpj cnpj, String contato) {
        exigir(id != null, "Identificador do fornecedor obrigatório");
        exigir(preenchido(nome), "Informe o nome do fornecedor");
        exigir(cnpj != null, "Informe o CNPJ");
        this.id = id;
        this.nome = nome.trim();
        this.cnpj = cnpj;
        this.contato = contato;
    }

    public void alterarDados(String nome, String contato) {
        exigir(preenchido(nome), "Informe o nome do fornecedor");
        this.nome = nome.trim();
        this.contato = contato;
    }

    public FornecedorId getId() { return id; }
    public String getNome() { return nome; }
    public Cnpj getCnpj() { return cnpj; }
    public String getContato() { return contato; }
}
