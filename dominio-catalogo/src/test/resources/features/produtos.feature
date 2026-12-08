# language: pt
# OBSOLETO: descreve o modelo antigo LoteTag (compras, fornecedores). Reescrever a partir de docs/dominio.md na sessão da funcionalidade.
Funcionalidade: Gerenciar produtos
  O gerente cadastra os produtos que a loja vende, cada um com uma só categoria,
  código de barras único, preço de venda maior que zero e estoque mínimo.

  Contexto:
    Dado que existe a categoria "Laticínios"

  Cenário: Cadastrar produto com categoria e estoque mínimo
    Quando o gerente cadastra o produto "Leite Integral 1L" com código "7891000100103", categoria "Laticínios", preço 5.49 e estoque mínimo 60
    Então o produto "Leite Integral 1L" fica ativo na categoria "Laticínios"

  Cenário: Recusar código de barras duplicado
    Dado que existe o produto "Iogurte de Morango 170g" com código "7891000100110" na categoria "Laticínios"
    Quando o gerente cadastra o produto "Leite Integral 1L" com código "7891000100110", categoria "Laticínios", preço 5.49 e estoque mínimo 60
    Então a operação é recusada com a mensagem "Código de barras já cadastrado"

  Esquema do Cenário: Recusar preço menor ou igual a zero
    Quando o gerente cadastra o produto "Leite Integral 1L" com código "7891000100103", categoria "Laticínios", preço <preco> e estoque mínimo 60
    Então a operação é recusada com a mensagem "O preço deve ser maior que zero"

    Exemplos:
      | preco |
      | 0     |
      | -1.00 |

  Cenário: Recusar estoque mínimo negativo
    Quando o gerente cadastra o produto "Leite Integral 1L" com código "7891000100103", categoria "Laticínios", preço 5.49 e estoque mínimo -1
    Então a operação é recusada com a mensagem "O estoque mínimo não pode ser negativo"

  Cenário: Inativar produto com lotes em vez de excluir
    Dado que existe o produto "Leite Integral 1L" com código "7891000100103" na categoria "Laticínios"
    E o produto "Leite Integral 1L" tem um lote ativo
    Quando o gerente tenta excluir o produto "Leite Integral 1L"
    Então a operação é recusada com a mensagem "Produto com lotes não pode ser excluído, apenas inativado"
    Quando o gerente inativa o produto "Leite Integral 1L"
    Então o produto "Leite Integral 1L" fica inativo
