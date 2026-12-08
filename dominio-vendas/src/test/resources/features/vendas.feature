# language: pt
Funcionalidade: Registrar vendas no caixa
  O caixa (ou o gerente) registra o que o cliente leva. Cada item sai do lote
  da ordem de saída FEFO, pelo preço final daquele lote. Ao fechar a venda,
  com a forma de pagamento, as unidades saem dos lotes.

  Contexto:
    Dado que hoje é 18/11/2026
    E que existem os lotes disponíveis:
      | lote      | produto                       | código        | preço | quantidade | validade   |
      | L2311-045 | Leite Integral 1L             | 7891000100103 | 5.49  | 120        | 21/11/2026 |
      | L2310-112 | Peito de Frango Congelado 1kg | 7891000400408 | 21.90 | 60         | 25/11/2026 |
    E que o lote "L2311-051" de "Iogurte de Morango 170g" com código "7891000100110" está em recall
    E que existe a promoção de 30% ativa para o lote "L2311-045"
    E que existe a promoção de 5% ativa para a categoria "Laticínios"
    E que o caixa abriu a venda "V-0001"

  Cenário: Item sai do lote FEFO com o preço final
    Quando o caixa lê o código "7891000100103" com quantidade 2
    Então a venda tem o item "Leite Integral 1L" do lote "L2311-045" com 2 unidades a R$ 3,65
    E o total da venda é R$ 7,30

  Cenário: Lote em recall não é vendido
    Quando o caixa lê o código "7891000100110" com quantidade 1
    Então a operação é recusada com a mensagem "Iogurte de Morango 170g: nenhum lote disponível para venda"

  Cenário: Quantidade acima do estoque disponível é recusada
    Quando o caixa lê o código "7891000400408" com quantidade 61
    Então a operação é recusada com a mensagem "Estoque disponível insuficiente"

  Cenário: Cancelar item antes de fechar
    Dado que a venda tem 2 unidades de "Leite Integral 1L"
    Quando o caixa cancela o item "Leite Integral 1L"
    Então a venda fica sem itens
    E o lote "L2311-045" continua com 120 unidades

  Cenário: Fechar a venda com a forma de pagamento dá baixa nos lotes
    Dado que a venda tem 2 unidades de "Leite Integral 1L"
    Quando o caixa fecha a venda com "Pix"
    Então a venda "V-0001" fica "Concluída" com forma de pagamento "Pix"
    E o lote "L2311-045" fica com 118 unidades

  Cenário: Não fechar sem forma de pagamento
    Dado que a venda tem 2 unidades de "Leite Integral 1L"
    Quando o caixa fecha a venda sem forma de pagamento
    Então a operação é recusada com a mensagem "Escolha a forma de pagamento para fechar a venda"

  Cenário: Consultar preço sem vender
    Quando o caixa consulta o preço do código "7891000100103"
    Então o preço informado é R$ 3,65
    E a venda continua sem itens
