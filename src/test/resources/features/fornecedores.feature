# language: pt
Funcionalidade: Gerenciar fornecedores
  Os fornecedores da loja são os centros de distribuição (CDs) da cooperativa,
  identificados por CNPJ único.

  Cenário: Cadastrar fornecedor com CNPJ único
    Quando o gerente cadastra o fornecedor "CD Recife" com CNPJ "12.345.678/0001-90"
    Então o fornecedor "CD Recife" fica cadastrado

  Cenário: Recusar CNPJ duplicado
    Dado que existe o fornecedor "CD Caruaru" com CNPJ "98.765.432/0001-10"
    Quando o gerente cadastra o fornecedor "CD Recife" com CNPJ "98.765.432/0001-10"
    Então a operação é recusada com a mensagem "CNPJ já cadastrado para outro fornecedor"

  Cenário: Não excluir fornecedor com compras
    Dado que existe o fornecedor "CD Caruaru" com CNPJ "98.765.432/0001-10"
    E existe uma compra pendente do fornecedor "CD Caruaru"
    Quando o gerente tenta excluir o fornecedor "CD Caruaru"
    Então a operação é recusada com a mensagem "Fornecedor com compras não pode ser excluído"

  Cenário: Excluir fornecedor sem compras
    Dado que existe o fornecedor "CD Petrolina" com CNPJ "45.678.901/0001-22"
    Quando o gerente exclui o fornecedor "CD Petrolina"
    Então o fornecedor "CD Petrolina" não existe mais
