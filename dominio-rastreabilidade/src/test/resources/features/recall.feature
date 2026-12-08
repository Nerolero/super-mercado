# language: pt
Funcionalidade: Gerenciar recall
  A partir de um comunicado, o gerente escolhe os lotes comprados afetados,
  que são bloqueados em cascata, recolhe as unidades e encerra com destino.

  Contexto:
    Dado que hoje é 18/11/2026
    E que o produto "Iogurte de Morango 170g" tem os lotes comprados:
      | lote      | compra | quantidade | validade   |
      | L2311-051 | C-004  | 72         | 23/11/2026 |
      | L2310-033 | C-001  | 0          | 16/11/2026 |
    E existe a promoção de categoria "Mês dos Laticínios" ativa

  Cenário: Registrar recall com número único
    Dado que existe o recall "RC-2026-0412"
    Quando o gerente registra o recall "RC-2026-0412" da Anvisa para "Iogurte de Morango 170g"
    Então a operação é recusada com a mensagem "Já existe um recall com este número"

  Esquema do Cenário: Recall pode vir da Anvisa, do fabricante ou da cooperativa
    Quando o gerente registra o recall "RC-2026-0500" com origem "<origem>" para "Iogurte de Morango 170g" com o lote "L2311-051"
    Então o recall "RC-2026-0500" fica na etapa "Bloqueado"

    Exemplos:
      | origem      |
      | Anvisa      |
      | Fabricante  |
      | Cooperativa |

  Cenário: Listar os lotes comprados do produto para seleção
    Quando o gerente registra o recall "RC-2026-0412" da Anvisa para "Iogurte de Morango 170g"
    Então são listados os lotes comprados "L2311-051" e "L2310-033"

  Cenário: Bloquear lotes em cascata
    Quando o gerente registra o recall "RC-2026-0412" da Anvisa para "Iogurte de Morango 170g" com o lote "L2311-051"
    Então o lote "L2311-051" tem status "Em recall"
    E o lote "L2311-051" fica fora da ordem de saída
    E o lote "L2311-051" fica fora da promoção "Mês dos Laticínios"
    E o recall "RC-2026-0412" fica na etapa "Bloqueado"

  Cenário: Recolhido maior que o a recolher é recusado
    Dado que existe o recall "RC-2026-0412" com 48 unidades a recolher na "Câmara fria"
    Quando o gerente registra 50 unidades recolhidas na "Câmara fria"
    Então a operação é recusada com a mensagem "O recolhido não pode passar do a recolher"

  Cenário: Encerrar só com tudo recolhido e destino definido
    Dado que existe o recall "RC-2026-0412" com 72 unidades a recolher e 58 recolhidas
    Quando o gerente tenta encerrar o recall "RC-2026-0412"
    Então a operação é recusada com a mensagem "Para encerrar, recolha todas as unidades e escolha o destino final"
    Quando o gerente registra 14 unidades recolhidas
    E o gerente escolhe o destino "Devolução ao fornecedor"
    E o gerente encerra o recall "RC-2026-0412"
    Então o recall "RC-2026-0412" fica na etapa "Encerrado"
