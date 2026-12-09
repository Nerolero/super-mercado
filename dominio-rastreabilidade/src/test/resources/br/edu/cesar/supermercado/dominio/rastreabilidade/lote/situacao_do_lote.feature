# language: pt
Funcionalidade: Situação do lote nas vendas, recalls e devoluções
  A venda no PDV dá baixa no lote vendido. O recall põe o lote em quarentena (fora da venda) e, na destruição,
  o descarta. A devolução ao CD tira as unidades do lote, que fica devolvido ao zerar. A devolução de cliente
  com destinação "retornar ao estoque" devolve as unidades ao lote. Toda mudança de quantidade fica registrada
  nas movimentações do lote.

  Contexto:
    Dado que em 18/11/2026 o SKU "SKU-LEITE" tem os lotes:
      | lote      | validade   | quantidade |
      | L2311-045 | 21/11/2026 | 120        |
      | L2311-077 | 30/11/2026 | 40         |
      | L2310-900 | 16/11/2026 | 10         |

  Cenário: A venda dá baixa no lote vendido
    Quando o PDV vende 20 unidades do lote "L2311-045"
    Então o lote "L2311-045" fica com quantidade 100 e situação "ATIVO"
    E o lote "L2311-045" tem as movimentações:
      | tipo  | quantidade | motivo |
      | VENDA | 20         |        |

  Cenário: Vender todas as unidades esgota o lote
    Quando o PDV vende 40 unidades do lote "L2311-077"
    Então o lote "L2311-077" fica com quantidade 0 e situação "ESGOTADO"

  Cenário: Venda maior que o lote é recusada
    Quando o PDV vende 41 unidades do lote "L2311-077"
    Então a movimentação é recusada com a mensagem "A quantidade da baixa não pode ser maior que a quantidade do lote"
    E o lote "L2311-077" fica com quantidade 40 e nenhuma movimentação

  Cenário: Lote em quarentena sai da ordem de saída
    Quando o lote "L2311-045" entra em quarentena
    Então o lote "L2311-045" fica com quantidade 120 e situação "EM_QUARENTENA"
    E o lote "L2311-045" não está disponível para venda
    E a ordem de saída do SKU "SKU-LEITE" tem só os lotes "L2311-077"

  Cenário: Lote já em quarentena não entra de novo
    Dado que o lote "L2311-045" está em quarentena
    Quando o lote "L2311-045" entra em quarentena
    Então a movimentação é recusada com a mensagem "O lote já está em quarentena"

  Cenário: Retirar da quarentena devolve o lote à venda
    Dado que o lote "L2311-045" está em quarentena
    Quando o lote "L2311-045" sai da quarentena
    Então o lote "L2311-045" fica com quantidade 120 e situação "ATIVO"
    E o lote "L2311-045" está disponível para venda

  Cenário: Só lote em quarentena sai da quarentena
    Quando o lote "L2311-045" sai da quarentena
    Então a movimentação é recusada com a mensagem "O lote não está em quarentena"

  Cenário: Lote vencido não está disponível para venda
    Então o lote "L2310-900" não está disponível para venda

  Cenário: Destruição descarta o lote em quarentena
    Dado que o lote "L2311-045" está em quarentena
    Quando o lote "L2311-045" é descartado
    Então o lote "L2311-045" fica com quantidade 0 e situação "DESCARTADO"
    E o lote "L2311-045" tem as movimentações:
      | tipo     | quantidade | motivo |
      | DESCARTE | 120        |        |

  Cenário: Só lote em quarentena é descartado
    Quando o lote "L2311-077" é descartado
    Então a movimentação é recusada com a mensagem "Só lote em quarentena é descartado"

  Cenário: Devolução ao CD tira as unidades e o lote fica devolvido ao zerar
    Dado que o lote "L2311-045" está em quarentena
    Quando 70 unidades do lote "L2311-045" são devolvidas ao CD
    Então o lote "L2311-045" fica com quantidade 50 e situação "EM_QUARENTENA"
    Quando 50 unidades do lote "L2311-045" são devolvidas ao CD
    Então o lote "L2311-045" fica com quantidade 0 e situação "DEVOLVIDO"
    E o lote "L2311-045" tem as movimentações:
      | tipo            | quantidade | motivo |
      | DEVOLUCAO_AO_CD | 70         |        |
      | DEVOLUCAO_AO_CD | 50         |        |

  Cenário: Devolução de cliente para o estoque volta ao lote
    Quando o PDV vende 40 unidades do lote "L2311-077"
    E o cliente devolve 2 unidades do lote "L2311-077" ao estoque
    Então o lote "L2311-077" fica com quantidade 2 e situação "ATIVO"
    E o lote "L2311-077" tem as movimentações:
      | tipo               | quantidade | motivo |
      | VENDA              | 40         |        |
      | RETORNO_DE_CLIENTE | 2          |        |
