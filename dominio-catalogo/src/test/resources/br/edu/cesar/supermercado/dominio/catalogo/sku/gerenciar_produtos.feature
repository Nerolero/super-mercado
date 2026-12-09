# language: pt
Funcionalidade: Gerenciar produtos
  O gerente cadastra os SKUs que a loja vende: GTIN (código de barras com dígito verificador
  pela regra pública GS1), descrição, NCM, CEST, unidade de medida, uma categoria da lista fixa,
  tags e preço de venda. O GTIN não se repete. O SKU não é excluído: é inativado, para
  preservar o histórico de vendas e movimentações.

  Contexto:
    Dado que existem as categorias:
      | id         | nome       |
      | LATICINIOS | Laticínios |
      | GRAOS      | Grãos      |
    E que existe o SKU com GTIN "7891000100110", descrição "Iogurte de Morango 170g", categoria "LATICINIOS", tags "PERECIVEL" e preço 3.99

  Cenário: Cadastrar um SKU
    Quando o gerente cadastra o SKU:
      | gtin          | descricao         | ncm      | cest    | unidade | categoria  | tags                 | preco |
      | 7891000100103 | Leite Integral 1L | 04011010 | 1701600 | UN      | LATICINIOS | PERECIVEL, ALTO_GIRO | 5.49  |
    Então o SKU com GTIN "7891000100103" fica cadastrado com:
      | descricao         | ncm      | cest    | unidade | categoria  | tags                 | preco | situacao |
      | Leite Integral 1L | 04011010 | 1701600 | UN      | LATICINIOS | PERECIVEL, ALTO_GIRO | 5.49  | ATIVO    |

  Esquema do Cenário: GTIN aceito (GTIN-8, GTIN-12, GTIN-13 e GTIN-14)
    Quando o gerente cadastra o SKU:
      | gtin   | descricao | ncm      | cest | unidade | categoria | tags | preco |
      | <gtin> | Arroz 1kg | 10063021 |      | KG      | GRAOS     |      | 6.90  |
    Então o SKU com GTIN "<gtin>" tem situação "ATIVO"

    Exemplos:
      | gtin           |
      | 96385074       |
      | 036000291452   |
      | 7891000100103  |
      | 17891000100100 |

  Esquema do Cenário: Cadastro recusado
    Quando o gerente cadastra o SKU:
      | gtin   | descricao   | ncm   | cest   | unidade | categoria   | tags      | preco   |
      | <gtin> | <descricao> | <ncm> | <cest> | UN      | <categoria> | PERECIVEL | <preco> |
    Então a operação é recusada com a mensagem "<mensagem>"

    Exemplos:
      | gtin          | descricao         | ncm      | cest    | categoria  | preco | mensagem                                      |
      | 7891000100104 | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | 5.49  | O GTIN tem dígito verificador inválido        |
      | 78910001001   | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | 5.49  | O GTIN deve ter 8, 12, 13 ou 14 dígitos       |
      | 78910001001AB | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | 5.49  | O GTIN deve ter 8, 12, 13 ou 14 dígitos       |
      | 7891000100110 | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | 5.49  | Já existe um SKU com este GTIN                |
      | 7891000100103 |                   | 04011010 | 1701600 | LATICINIOS | 5.49  | A descrição do SKU não pode ser vazia         |
      | 7891000100103 | Leite Integral 1L | 0401101  | 1701600 | LATICINIOS | 5.49  | O NCM deve ter 8 dígitos                      |
      | 7891000100103 | Leite Integral 1L | 04011010 | 170160  | LATICINIOS | 5.49  | O CEST deve ter 7 dígitos                     |
      | 7891000100103 | Leite Integral 1L | 04011010 | 1701600 | BRINQUEDOS | 5.49  | Categoria não encontrada                      |
      | 7891000100103 | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | 0     | O preço de venda deve ser maior que zero      |
      | 7891000100103 | Leite Integral 1L | 04011010 | 1701600 | LATICINIOS | -1.00 | O preço de venda deve ser maior que zero      |

  Cenário: Editar um SKU
    Quando o gerente edita o SKU com GTIN "7891000100110":
      | descricao               | ncm      | cest    | unidade | categoria  | tags                  | preco |
      | Iogurte de Morango 160g | 04032000 | 1701900 | UN      | LATICINIOS | PERECIVEL, ALTO_LUCRO | 4.29  |
    Então o SKU com GTIN "7891000100110" fica cadastrado com:
      | descricao               | ncm      | cest    | unidade | categoria  | tags                  | preco | situacao |
      | Iogurte de Morango 160g | 04032000 | 1701900 | UN      | LATICINIOS | PERECIVEL, ALTO_LUCRO | 4.29  | ATIVO    |

  Cenário: Edição recusada
    Quando o gerente edita o SKU com GTIN "7891000100110":
      | descricao               | ncm      | cest    | unidade | categoria  | tags      | preco |
      | Iogurte de Morango 160g | 04032000 | 1701900 | UN      | LATICINIOS | PERECIVEL | 0     |
    Então a operação é recusada com a mensagem "O preço de venda deve ser maior que zero"

  Cenário: Inativar um SKU em vez de excluir
    Quando o gerente inativa o SKU com GTIN "7891000100110"
    Então o SKU com GTIN "7891000100110" tem situação "INATIVO"

  Cenário: Inativar um SKU já inativo
    Dado que o SKU com GTIN "7891000100110" está inativo
    Quando o gerente inativa o SKU com GTIN "7891000100110"
    Então a operação é recusada com a mensagem "O SKU já está inativo"

  Cenário: SKU inativo não é editado
    Dado que o SKU com GTIN "7891000100110" está inativo
    Quando o gerente edita o SKU com GTIN "7891000100110":
      | descricao               | ncm      | cest    | unidade | categoria  | tags      | preco |
      | Iogurte de Morango 160g | 04032000 | 1701900 | UN      | LATICINIOS | PERECIVEL | 4.29  |
    Então a operação é recusada com a mensagem "SKU inativo não pode ser editado"

  Cenário: Reativar um SKU inativo
    Dado que o SKU com GTIN "7891000100110" está inativo
    Quando o gerente reativa o SKU com GTIN "7891000100110"
    Então o SKU com GTIN "7891000100110" tem situação "ATIVO"

  Cenário: Reativar um SKU ativo
    Quando o gerente reativa o SKU com GTIN "7891000100110"
    Então a operação é recusada com a mensagem "O SKU já está ativo"
