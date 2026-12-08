# language: pt
Funcionalidade: Gerenciar Recall
  Por ordem da ANVISA ou do fabricante, o gerente registra o recall de um SKU e escolhe os lotes
  afetados, recebidos do CD. Os lotes entram em quarentena (ficam fora da venda) e cada lote ganha uma
  tarefa de recolhimento, com a quantidade que o lote tem na loja. O gerente registra o que recolheu
  da prateleira e encerra o recall com o destino final: devolução ao CD ou destruição.

  Contexto:
    Dado que a data do recall é 18/11/2026 09:00
    E que os lotes do SKU "SKU-0002" recebidos do CD são:
      | lote      | validade   | quantidade |
      | L2311-051 | 23/11/2026 | 72         |
      | L2311-077 | 30/11/2026 | 40         |
      | L2310-033 | 16/11/2026 | 0          |
    E que os lotes do SKU "SKU-0001" recebidos do CD são:
      | lote      | validade   | quantidade |
      | L2311-045 | 21/11/2026 | 120        |

  Cenário: Registrar recall coloca os lotes em quarentena e cria as tarefas de recolhimento
    Quando o gerente registra o recall "RC-2026-0412" da origem "ANVISA" para o SKU "SKU-0002" com o motivo "Contaminação por Listeria" e os lotes "L2311-051, L2311-077"
    Então o recall "RC-2026-0412" fica na etapa "EM_QUARENTENA"
    E o recall "RC-2026-0412" tem as tarefas de recolhimento:
      | lote      | a recolher | recolhida |
      | L2311-051 | 72         | 0         |
      | L2311-077 | 40         | 0         |
    E é publicado que os lotes "L2311-051, L2311-077" entram em quarentena pelo recall "RC-2026-0412"

  Esquema do Cenário: O recall vem da ANVISA ou do fabricante
    Quando o gerente registra o recall "RC-2026-0500" da origem "<origem>" para o SKU "SKU-0002" com o motivo "Embalagem violada" e os lotes "L2311-051"
    Então o recall "RC-2026-0500" fica na etapa "EM_QUARENTENA" com a origem "<origem>"

    Exemplos:
      | origem     |
      | ANVISA     |
      | FABRICANTE |

  Cenário: O número do recall é único
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2311-051"
    Quando o gerente registra o recall "RC-2026-0412" da origem "FABRICANTE" para o SKU "SKU-0002" com o motivo "Embalagem violada" e os lotes "L2311-077"
    Então o recall é recusado com a mensagem "Já existe um recall com este número"

  Cenário: Recall sem lote é recusado
    Quando o gerente registra o recall "RC-2026-0412" da origem "ANVISA" para o SKU "SKU-0002" com o motivo "Contaminação por Listeria" sem lotes
    Então o recall é recusado com a mensagem "Escolha ao menos um lote do SKU"
    E nenhum lote entra em quarentena

  Cenário: Lote de outro SKU é recusado
    Quando o gerente registra o recall "RC-2026-0412" da origem "ANVISA" para o SKU "SKU-0002" com o motivo "Contaminação por Listeria" e os lotes "L2311-051, L2311-045"
    Então o recall é recusado com a mensagem "O lote L2311-045 não é do SKU do recall"
    E nenhum lote entra em quarentena

  Cenário: Recall sem motivo é recusado
    Quando o gerente registra o recall "RC-2026-0412" da origem "ANVISA" para o SKU "SKU-0002" com o motivo " " e os lotes "L2311-051"
    Então o recall é recusado com a mensagem "Informe o motivo do recall"

  Cenário: Registrar o recolhimento avança o recall
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2311-051, L2311-077"
    Quando o gerente registra 48 unidades recolhidas do lote "L2311-051" no recall "RC-2026-0412"
    Então o recall "RC-2026-0412" fica na etapa "RECOLHENDO"
    E o recall "RC-2026-0412" tem as tarefas de recolhimento:
      | lote      | a recolher | recolhida |
      | L2311-051 | 72         | 48        |
      | L2311-077 | 40         | 0         |

  Cenário: Recolhido maior que o a recolher é recusado
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2311-051"
    E que o gerente recolheu 48 unidades do lote "L2311-051" no recall "RC-2026-0412"
    Quando o gerente registra 25 unidades recolhidas do lote "L2311-051" no recall "RC-2026-0412"
    Então o recall é recusado com a mensagem "O recolhido não pode passar do a recolher"

  Cenário: Encerrar só com tudo recolhido e destino final escolhido
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2311-051"
    E que o gerente recolheu 58 unidades do lote "L2311-051" no recall "RC-2026-0412"
    Quando o gerente encerra o recall "RC-2026-0412"
    Então o recall é recusado com a mensagem "Para encerrar, recolha todas as unidades e escolha o destino final"
    Quando o gerente registra 14 unidades recolhidas do lote "L2311-051" no recall "RC-2026-0412"
    E o gerente encerra o recall "RC-2026-0412"
    Então o recall é recusado com a mensagem "Para encerrar, recolha todas as unidades e escolha o destino final"
    Quando o gerente escolhe o destino final "DESTRUICAO" para o recall "RC-2026-0412"
    E o gerente encerra o recall "RC-2026-0412"
    Então o recall "RC-2026-0412" fica na etapa "ENCERRADO"
    E é publicado o encerramento do recall "RC-2026-0412" com o destino "DESTRUICAO" para os lotes "L2311-051"

  Cenário: Lote esgotado não tem unidades a recolher
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2310-033"
    Quando o gerente escolhe o destino final "DEVOLUCAO_AO_CD" para o recall "RC-2026-0412"
    E o gerente encerra o recall "RC-2026-0412"
    Então o recall "RC-2026-0412" fica na etapa "ENCERRADO"

  Cenário: Recall encerrado não muda
    Dado que existe o recall "RC-2026-0412" do SKU "SKU-0002" com os lotes "L2310-033"
    E que o recall "RC-2026-0412" foi encerrado com o destino "DESTRUICAO"
    Quando o gerente escolhe o destino final "DEVOLUCAO_AO_CD" para o recall "RC-2026-0412"
    Então o recall é recusado com a mensagem "O recall está encerrado"
