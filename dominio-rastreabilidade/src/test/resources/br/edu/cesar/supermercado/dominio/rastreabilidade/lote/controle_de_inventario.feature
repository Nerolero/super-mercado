# language: pt
Funcionalidade: Controle de inventário
  Depois da contagem, o gerente ajusta a quantidade do lote para a quantidade contada.
  Quando unidades se perdem, o gerente dá baixa por perda com a quantidade e o motivo
  (AVARIA, QUEBRA, FURTO ou VENCIMENTO); a baixa não passa da quantidade do lote.
  Toda movimentação fica registrada no lote; o lote que chega a zero fica esgotado.

  Contexto:
    Dado que em 18/11/2026 o SKU "SKU-LEITE" tem os lotes:
      | lote      | validade   | quantidade |
      | L2311-045 | 21/11/2026 | 120        |
      | L2310-900 | 16/11/2026 | 40         |

  Cenário: Ajustar a quantidade após a contagem
    Quando o gerente ajusta a quantidade do lote "L2311-045" para 115
    Então o lote "L2311-045" fica com quantidade 115 e situação "ATIVO"
    E o lote "L2311-045" tem as movimentações:
      | tipo   | quantidade | motivo |
      | AJUSTE | 115        |        |

  Cenário: Ajuste para zero esgota o lote
    Quando o gerente ajusta a quantidade do lote "L2311-045" para 0
    Então o lote "L2311-045" fica com quantidade 0 e situação "ESGOTADO"

  Cenário: Baixa por perda
    Quando o gerente dá baixa por perda de 5 unidades do lote "L2311-045" com motivo "AVARIA"
    Então o lote "L2311-045" fica com quantidade 115 e situação "ATIVO"
    E o lote "L2311-045" tem as movimentações:
      | tipo  | quantidade | motivo |
      | BAIXA | 5          | AVARIA |

  Cenário: Baixa de toda a quantidade esgota o lote
    Quando o gerente dá baixa por perda de 40 unidades do lote "L2310-900" com motivo "VENCIMENTO"
    Então o lote "L2310-900" fica com quantidade 0 e situação "ESGOTADO"

  Cenário: Movimentações ficam registradas na ordem
    Quando o gerente ajusta a quantidade do lote "L2311-045" para 115
    E o gerente dá baixa por perda de 3 unidades do lote "L2311-045" com motivo "QUEBRA"
    Então o lote "L2311-045" fica com quantidade 112 e situação "ATIVO"
    E o lote "L2311-045" tem as movimentações:
      | tipo   | quantidade | motivo |
      | AJUSTE | 115        |        |
      | BAIXA  | 3          | QUEBRA |

  Cenário: Ajuste recusado
    Quando o gerente ajusta a quantidade do lote "L2311-045" para -1
    Então a movimentação é recusada com a mensagem "A quantidade contada não pode ser negativa"
    E o lote "L2311-045" fica com quantidade 120 e nenhuma movimentação

  Esquema do Cenário: Baixa recusada
    Quando o gerente dá baixa por perda de <quantidade> unidades do lote "L2311-045" com motivo "<motivo>"
    Então a movimentação é recusada com a mensagem "<mensagem>"
    E o lote "L2311-045" fica com quantidade 120 e nenhuma movimentação

    Exemplos:
      | quantidade | motivo | mensagem                                                          |
      | 121        | FURTO  | A quantidade da baixa não pode ser maior que a quantidade do lote |
      | 0          | AVARIA | A quantidade da baixa deve ser maior que zero                     |
      | -2         | AVARIA | A quantidade da baixa deve ser maior que zero                     |
      | 5          |        | O motivo da baixa por perda é obrigatório                         |
