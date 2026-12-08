# language: pt
Funcionalidade: Gerenciar Devoluções de Cliente (B2C)
  O cliente volta ao caixa com um item que levou, por defeito ou arrependimento. O gerente registra a
  devolução ligada à venda e ao lote do item, em até 7 dias depois da venda, sem passar do que foi
  vendido menos o que já foi devolvido. Depois decide a destinação: o item volta ao estoque do lote
  (Rastreabilidade devolve as unidades ao lote) ou é tratado como avaria.

  Contexto:
    Dado que a data da devolução é 18/11/2026 14:00
    E que existem as vendas:
      | venda  | data       | situação  |
      | V-0001 | 15/11/2026 | CONCLUIDA |
      | V-0002 | 10/11/2026 | CONCLUIDA |
      | V-0003 | 11/11/2026 | CONCLUIDA |
      | V-0004 | 18/11/2026 | ABERTA    |
    E que as vendas têm os itens:
      | venda  | SKU      | lote      | quantidade |
      | V-0001 | SKU-0001 | L2311-045 | 6          |
      | V-0001 | SKU-0002 | L2311-051 | 2          |
      | V-0002 | SKU-0001 | L2311-045 | 1          |
      | V-0003 | SKU-0001 | L2311-045 | 1          |
      | V-0004 | SKU-0001 | L2311-045 | 1          |

  Cenário: Registrar a devolução de um item da venda
    Quando o gerente registra a devolução "DC-0001" de 2 unidades do lote "L2311-045" da venda "V-0001" por "DEFEITO"
    Então a devolução "DC-0001" fica registrada com 2 unidades do SKU "SKU-0001" aguardando a destinação

  Cenário: Venda de 7 dias atrás ainda aceita devolução
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-045" da venda "V-0003" por "ARREPENDIMENTO"
    Então a devolução "DC-0001" fica registrada com 1 unidades do SKU "SKU-0001" aguardando a destinação

  Cenário: Venda de 8 dias atrás passou do prazo
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-045" da venda "V-0002" por "ARREPENDIMENTO"
    Então a devolução é recusada com a mensagem "O prazo de devolução é de 7 dias após a venda"

  Cenário: Quantidade acima do vendido menos o já devolvido é recusada
    Dado que a devolução "DC-0001" de 2 unidades do lote "L2311-045" da venda "V-0001" foi registrada
    Quando o gerente registra a devolução "DC-0002" de 5 unidades do lote "L2311-045" da venda "V-0001" por "DEFEITO"
    Então a devolução é recusada com a mensagem "A quantidade passa do vendido menos o já devolvido (4)"

  Cenário: Lote que não está na venda é recusado
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-060" da venda "V-0001" por "DEFEITO"
    Então a devolução é recusada com a mensagem "O lote L2311-060 não está na venda V-0001"

  Cenário: Venda aberta não tem devolução
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-045" da venda "V-0004" por "DEFEITO"
    Então a devolução é recusada com a mensagem "Só venda concluída tem devolução"

  Cenário: Venda inexistente é recusada
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-045" da venda "V-9999" por "DEFEITO"
    Então a devolução é recusada com a mensagem "Venda não encontrada"

  Cenário: Devolução sem motivo é recusada
    Quando o gerente registra a devolução "DC-0001" de 1 unidades do lote "L2311-045" da venda "V-0001" sem motivo
    Então a devolução é recusada com a mensagem "Informe o motivo da devolução"

  Esquema do Cenário: Definir a destinação publica a devolução para Rastreabilidade
    Dado que a devolução "DC-0001" de 2 unidades do lote "L2311-045" da venda "V-0001" foi registrada
    Quando o gerente define a destinação "<destinação>" para a devolução "DC-0001"
    Então a devolução "DC-0001" fica com a destinação "<destinação>"
    E é publicado que 2 unidades do lote "L2311-045" da venda "V-0001" têm a destinação "<destinação>"

    Exemplos:
      | destinação          |
      | RETORNAR_AO_ESTOQUE |
      | AVARIA              |

  Cenário: A destinação é definida uma única vez
    Dado que a devolução "DC-0001" de 2 unidades do lote "L2311-045" da venda "V-0001" foi registrada
    E que a destinação da devolução "DC-0001" foi "AVARIA"
    Quando o gerente define a destinação "RETORNAR_AO_ESTOQUE" para a devolução "DC-0001"
    Então a devolução é recusada com a mensagem "A destinação da devolução já foi definida"
