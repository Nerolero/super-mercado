# language: pt
Funcionalidade: Gerenciar promoções
  Promoções aplicam um desconto de 1% a 90% a uma categoria, um produto ou um lote.
  Lotes vencidos, bloqueados ou em recall ficam fora.

  Contexto:
    Dado que hoje é 18/11/2026

  Esquema do Cenário: Criar promoção para categoria, produto ou lote
    Quando o gerente cria a promoção "<nome>" para <tipo> "<alvo>" com 10% de 19/11/2026 a 24/11/2026
    Então a promoção "<nome>" fica "Agendada"

    Exemplos:
      | nome               | tipo      | alvo             |
      | Mês dos Laticínios | categoria | Laticínios       |
      | Semana do Arroz    | produto   | Arroz Branco 5kg |
      | Validade Frango    | lote      | L2310-112        |

  Esquema do Cenário: Recusar desconto fora de 1% a 90%
    Quando o gerente cria a promoção "Teste" para lote "L2310-112" com <desconto>% de 19/11/2026 a 24/11/2026
    Então a operação é recusada com a mensagem "O desconto deve estar entre 1% e 90%"

    Exemplos:
      | desconto |
      | 0        |
      | 95       |

  Cenário: Recusar fim antes do início
    Quando o gerente cria a promoção "Teste" para lote "L2310-112" com 20% de 21/11/2026 a 18/11/2026
    Então a operação é recusada com a mensagem "O fim deve ser depois do início"

  Cenário: Lote bloqueado ou em recall fica fora
    Dado que o lote "L2311-051" está em recall
    Quando o gerente cria a promoção "Teste" para lote "L2311-051" com 20% de 19/11/2026 a 24/11/2026
    Então a operação é recusada com a mensagem "Lote vencido, bloqueado ou em recall não recebe promoção"

  Cenário: Recusar duas promoções ativas no mesmo lote
    Dado que existe a promoção "Validade Leite Integral" ativa para o lote "L2311-045" de 18/11/2026 a 19/11/2026
    Quando o gerente cria a promoção "Outra" para lote "L2311-045" com 20% de 19/11/2026 a 20/11/2026
    Então a operação é recusada com a mensagem "Já existe uma promoção ativa para este lote"

  Cenário: Descontos se acumulam no preço final
    Dado que existe a promoção "Validade Leite Integral" de 30% ativa para o lote "L2311-045"
    E que existe a promoção "Mês dos Laticínios" de 5% ativa para a categoria "Laticínios"
    Quando o gerente consulta o preço final do lote "L2311-045" de "Leite Integral 1L" a R$ 5,49
    Então o preço final é R$ 3,65
