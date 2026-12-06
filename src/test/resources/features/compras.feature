# language: pt
Funcionalidade: Gerenciar compras e conferir o recebimento
  O gerente registra compras a fornecedores e, quando a mercadoria chega,
  confere item por item. A conferência cria os lotes dos itens aceitos.

  Contexto:
    Dado que hoje é 18/11/2026
    E que existe o fornecedor "CD Recife" com CNPJ "12.345.678/0001-90"
    E que existem os produtos:
      | produto               | código        | categoria  | preço | estoque mínimo |
      | Leite Integral 1L     | 7891000100103 | Laticínios | 5.49  | 60             |
      | Queijo Mussarela 500g | 7891000100127 | Laticínios | 24.90 | 30             |
      | Queijo Prato 500g     | 7891000100134 | Laticínios | 27.90 | 10             |

  Cenário: Criar compra com itens e entrega prevista
    Quando o gerente cria a compra "C-005" do fornecedor "CD Recife" com entrega prevista em 18/11/2026 e os itens:
      | produto               | quantidade | custo unitário |
      | Leite Integral 1L     | 60         | 3.80           |
      | Queijo Mussarela 500g | 30         | 11.70          |
      | Queijo Prato 500g     | 20         | 14.00          |
    Então a compra "C-005" fica "Pendente" com custo total 859.00

  Cenário: Recusar compra sem itens
    Quando o gerente cria a compra "C-009" do fornecedor "CD Recife" com entrega prevista em 25/11/2026 e os itens:
      | produto | quantidade | custo unitário |
    Então a operação é recusada com a mensagem "A compra precisa ter ao menos um item"

  Cenário: Recusar item com quantidade zero
    Quando o gerente cria a compra "C-009" do fornecedor "CD Recife" com entrega prevista em 25/11/2026 e os itens:
      | produto           | quantidade | custo unitário |
      | Leite Integral 1L | 0          | 3.80           |
    Então a operação é recusada com a mensagem "A quantidade deve ser maior que zero"

  Cenário: Cancelar compra pendente
    Dado que existe a compra pendente "C-006" com 100 unidades de "Leite Integral 1L"
    Quando o gerente cancela a compra "C-006"
    Então a compra "C-006" fica "Cancelada"

  Cenário: Compra recebida não pode ser cancelada
    Dado que existe a compra pendente "C-006" com 100 unidades de "Leite Integral 1L"
    E a compra "C-006" foi conferida com tudo OK
    Quando o gerente cancela a compra "C-006"
    Então a operação é recusada com a mensagem "Só compra pendente pode ser cancelada"

  Cenário: Conferência cria os lotes dos itens aceitos e gera devolução do item avariado
    Dado que existe a compra pendente "C-005" com os itens:
      | produto               | quantidade | custo unitário |
      | Leite Integral 1L     | 60         | 3.80           |
      | Queijo Mussarela 500g | 30         | 11.70          |
      | Queijo Prato 500g     | 20         | 14.00          |
    Quando o gerente conclui a conferência da compra "C-005" com:
      | produto               | recebida | lote      | validade   | local          | estado      |
      | Leite Integral 1L     | 60       | L2311-090 | 05/12/2026 | Depósito       | OK          |
      | Queijo Mussarela 500g | 26       | L2311-077 | 12/12/2026 | Câmara fria    | Divergência |
      | Queijo Prato 500g     | 0        |           |            |                | Avariado    |
    Então é criado o lote "L2311-090" de "Leite Integral 1L" com 60 unidades
    E é criado o lote "L2311-077" de "Queijo Mussarela 500g" com 26 unidades
    E nenhum lote é criado para "Queijo Prato 500g"
    E é registrada uma devolução de 20 unidades de "Queijo Prato 500g" com motivo "Avariado"
    E a compra "C-005" fica "Recebida" com falta de 4 unidades

  Cenário: Item recusado não vira lote e gera devolução
    Dado que existe a compra pendente "C-004" com 40 unidades de "Queijo Mussarela 500g"
    Quando o gerente conclui a conferência da compra "C-004" com:
      | produto               | recebida | lote | validade | local | estado   |
      | Queijo Mussarela 500g | 0        |      |          |       | Recusado |
    Então nenhum lote é criado para "Queijo Mussarela 500g"
    E é registrada uma devolução de 40 unidades de "Queijo Mussarela 500g" com motivo "Recusado na conferência"

  Cenário: Listar itens em falta
    Dado que o produto "Leite Integral 1L" tem um lote com 120 unidades e validade 21/11/2026
    E que o produto "Queijo Prato 500g" tem um lote com 30 unidades e validade 28/11/2026
    Quando o gerente consulta os itens em falta
    Então o produto "Queijo Mussarela 500g" aparece em falta com estoque disponível 0 e mínimo 30
    E o produto "Leite Integral 1L" não aparece em falta
