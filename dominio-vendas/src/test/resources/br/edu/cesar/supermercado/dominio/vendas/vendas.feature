# language: pt
Funcionalidade: PDV Frente de Caixa
  O operador de caixa (ou o gerente) registra a venda do que o cliente leva. Cada item sai do lote
  da ordem de saída FEFO, pelo preço final daquele lote (Comercial). Lote vencido, esgotado ou em
  quarentena não é vendido; o saldo do SKU é a soma dos lotes ativos. Ao fechar a venda com a forma
  de pagamento, o sistema emite o cupom e publica o sell-out (SellOutRegistrado), que dá baixa nos lotes.

  Contexto:
    Dado que agora é 18/11/2026 10:30
    E que o catálogo tem os SKUs:
      | GTIN          | SKU      | descrição                     | situação |
      | 7891000100103 | SKU-0001 | Leite Integral 1L             | ATIVO    |
      | 7891000100110 | SKU-0002 | Iogurte de Morango 170g       | ATIVO    |
      | 7891000400401 | SKU-0003 | Peito de Frango Congelado 1kg | ATIVO    |
      | 7891000300305 | SKU-0004 | Requeijão Cremoso 200g        | INATIVO  |
    E que Rastreabilidade tem os lotes, na ordem de saída:
      | lote      | SKU      | validade   | quantidade | situação      |
      | L2311-045 | SKU-0001 | 21/11/2026 | 120        | ATIVO         |
      | L2311-060 | SKU-0001 | 28/11/2026 | 80         | ATIVO         |
      | L2311-051 | SKU-0002 | 23/11/2026 | 72         | EM_QUARENTENA |
      | L2310-112 | SKU-0003 | 25/11/2026 | 60         | ATIVO         |
      | L2311-090 | SKU-0004 | 30/11/2026 | 10         | ATIVO         |
    E que o Comercial informa os preços finais:
      | lote      | preço final |
      | L2311-045 | R$ 3,84     |
      | L2311-060 | R$ 5,49     |
      | L2311-051 | R$ 6,90     |
      | L2310-112 | R$ 21,90    |
      | L2311-090 | R$ 8,99     |
    E que o operador de caixa "U-0002" abriu a venda "V-0001"

  Cenário: Item sai do lote FEFO com o preço final
    Quando o caixa lê o GTIN "7891000100103" com quantidade 2
    Então a venda tem os itens:
      | descrição         | lote      | quantidade | preço final |
      | Leite Integral 1L | L2311-045 | 2          | R$ 3,84     |
    E o total da venda é R$ 7,68

  Cenário: Quantidade maior que o primeiro lote sai também do próximo lote da ordem de saída
    Quando o caixa lê o GTIN "7891000100103" com quantidade 125
    Então a venda tem os itens:
      | descrição         | lote      | quantidade | preço final |
      | Leite Integral 1L | L2311-045 | 120        | R$ 3,84     |
      | Leite Integral 1L | L2311-060 | 5          | R$ 5,49     |
    E o total da venda é R$ 488,25

  Esquema do Cenário: Lote vencido, esgotado ou em quarentena não é vendido
    Dado que o lote "L2310-112" tem validade "<validade>", quantidade <quantidade> e situação "<situação>"
    Quando o caixa lê o GTIN "7891000400401" com quantidade 1
    Então a operação é recusada com a mensagem "Peito de Frango Congelado 1kg: nenhum lote disponível para venda"

    Exemplos:
      | validade   | quantidade | situação      |
      | 17/11/2026 | 60         | VENCIDO       |
      | 17/11/2026 | 60         | ATIVO         |
      | 25/11/2026 | 0          | ESGOTADO      |
      | 25/11/2026 | 60         | EM_QUARENTENA |

  Cenário: Lote em quarentena por recall não é vendido
    Quando o caixa lê o GTIN "7891000100110" com quantidade 1
    Então a operação é recusada com a mensagem "Iogurte de Morango 170g: nenhum lote disponível para venda"

  Cenário: Quantidade acima do saldo do SKU é recusada
    Quando o caixa lê o GTIN "7891000100103" com quantidade 201
    Então a operação é recusada com a mensagem "Estoque disponível insuficiente"

  Cenário: Unidades que já estão na venda contam no saldo
    Dado que o caixa leu o GTIN "7891000100103" com quantidade 150
    Quando o caixa lê o GTIN "7891000100103" com quantidade 51
    Então a operação é recusada com a mensagem "Estoque disponível insuficiente"

  Cenário: SKU inativo não é vendido
    Quando o caixa lê o GTIN "7891000300305" com quantidade 1
    Então a operação é recusada com a mensagem "SKU inativo não é vendido"

  Cenário: GTIN fora do catálogo é recusado
    Quando o caixa lê o GTIN "7891000999998" com quantidade 1
    Então a operação é recusada com a mensagem "Nenhum SKU com o GTIN 7891000999998"

  Cenário: Cancelar item antes de fechar
    Dado que o caixa leu o GTIN "7891000100103" com quantidade 2
    Quando o caixa cancela o item 1
    Então a venda fica sem itens
    E nenhum sell-out é publicado

  Cenário: Fechar a venda emite o cupom e publica o sell-out
    Dado que o caixa leu o GTIN "7891000100103" com quantidade 2
    E que o caixa leu o GTIN "7891000400401" com quantidade 1
    Quando o caixa fecha a venda com "PIX"
    Então a venda "V-0001" fica "CONCLUIDA" com forma de pagamento "PIX"
    E o cupom da venda é emitido em 18/11/2026 10:30
    E é publicado o sell-out da venda "V-0001" com os itens:
      | SKU      | lote      | quantidade |
      | SKU-0001 | L2311-045 | 2          |
      | SKU-0003 | L2310-112 | 1          |

  Cenário: Não fechar sem forma de pagamento
    Dado que o caixa leu o GTIN "7891000100103" com quantidade 2
    Quando o caixa fecha a venda sem forma de pagamento
    Então a operação é recusada com a mensagem "Escolha a forma de pagamento para fechar a venda"
    E nenhum sell-out é publicado

  Cenário: Não fechar venda sem itens
    Quando o caixa fecha a venda com "DINHEIRO"
    Então a operação é recusada com a mensagem "A venda não tem itens"

  Cenário: Venda concluída não recebe itens
    Dado que o caixa leu o GTIN "7891000100103" com quantidade 2
    E que o caixa fechou a venda com "CARTAO_DE_DEBITO"
    Quando o caixa lê o GTIN "7891000400401" com quantidade 1
    Então a operação é recusada com a mensagem "A venda não está aberta"

  Cenário: Consultar preço sem vender
    Quando o caixa consulta o preço do GTIN "7891000100103"
    Então o preço informado é R$ 3,84
    E a venda fica sem itens
