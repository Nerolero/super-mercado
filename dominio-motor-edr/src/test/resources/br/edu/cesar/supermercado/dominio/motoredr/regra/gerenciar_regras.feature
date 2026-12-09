# language: pt
Funcionalidade: Gerenciar regras EDR
  O gerente cria Regras EDR: um gatilho (o tipo de evento), condições com campos fixos
  (Tag do produto, Estoque disponível, Dias para vencer), todas ligadas por E, e uma consequência
  (Notificar o gerente, Sugerir promoção ou Criar sugestão de reposição). Cada campo só vale para
  alguns gatilhos. A regra nasce ativa, pode ser editada, desativada e reativada, e pode ser testada
  com um evento de exemplo sem executar nada. Quando um evento real chega, o Motor dispara as regras
  ativas atendidas, executa a consequência e registra a execução.

  Contexto:
    Dado que agora é 18/11/2026 às 10:00

  Cenário: Criar uma regra
    Quando o gerente cria a regra "Perecível acabando" com gatilho "SELL_OUT_REGISTRADO", consequência "NOTIFICAR_GERENTE" e as condições:
      | campo              | operador       | valor     |
      | TAG                | IGUAL          | PERECIVEL |
      | ESTOQUE_DISPONIVEL | MENOR_OU_IGUAL | 20        |
    Então a regra "Perecível acabando" fica "ATIVA" com gatilho "SELL_OUT_REGISTRADO", consequência "NOTIFICAR_GERENTE" e 2 condições

  Esquema do Cenário: Criação recusada
    Quando o gerente cria a regra "<nome>" com gatilho "<gatilho>", consequência "NOTIFICAR_GERENTE" e as condições:
      | campo   | operador   | valor   |
      | <campo> | <operador> | <valor> |
    Então a ação na regra é recusada com a mensagem "<mensagem>"

    Exemplos:
      | nome  | gatilho             | campo              | operador | valor     | mensagem                                                          |
      |       | SELL_OUT_REGISTRADO | TAG                | IGUAL    | PERECIVEL | O nome da regra não pode ser vazio                                |
      | Teste | SELL_OUT_REGISTRADO | DIAS_PARA_VENCER   | MENOR    | 3         | A condição Dias para vencer não vale para o gatilho Venda registrada |
      | Teste | VALIDADE_PROXIMA    | ESTOQUE_DISPONIVEL | MENOR    | 10        | A condição Estoque disponível não vale para o gatilho Validade próxima |
      | Teste | ESTOQUE_BAIXO       | TAG                | MENOR    | PERECIVEL | A condição Tag do produto não aceita o operador <                 |
      | Teste | ESTOQUE_BAIXO       | ESTOQUE_DISPONIVEL | MENOR    | dez       | O valor de Estoque disponível deve ser um número inteiro          |

  Cenário: Editar uma regra
    Dado que existe a regra "Vencendo" com gatilho "VALIDADE_PROXIMA", consequência "NOTIFICAR_GERENTE" e a condição "DIAS_PARA_VENCER" "MENOR_OU_IGUAL" "3"
    Quando o gerente edita a regra "Vencendo" para consequência "SUGERIR_PROMOCAO" e a condição "DIAS_PARA_VENCER" "MENOR_OU_IGUAL" "5"
    Então a regra "Vencendo" fica "ATIVA" com gatilho "VALIDADE_PROXIMA", consequência "SUGERIR_PROMOCAO" e 1 condições

  Cenário: Desativar e reativar uma regra
    Dado que existe a regra "Vencendo" com gatilho "VALIDADE_PROXIMA", consequência "NOTIFICAR_GERENTE" e a condição "DIAS_PARA_VENCER" "MENOR_OU_IGUAL" "3"
    Quando o gerente desativa a regra "Vencendo"
    Então a regra "Vencendo" fica "INATIVA" com gatilho "VALIDADE_PROXIMA", consequência "NOTIFICAR_GERENTE" e 1 condições
    Quando o gerente desativa a regra "Vencendo"
    Então a ação na regra é recusada com a mensagem "A regra já está inativa"
    Quando o gerente ativa a regra "Vencendo"
    Então a regra "Vencendo" fica "ATIVA" com gatilho "VALIDADE_PROXIMA", consequência "NOTIFICAR_GERENTE" e 1 condições

  Esquema do Cenário: Testar a regra com um evento de exemplo
    Dado que existe a regra "Vencendo" com gatilho "VALIDADE_PROXIMA", consequência "SUGERIR_PROMOCAO" e a condição "DIAS_PARA_VENCER" "MENOR_OU_IGUAL" "3"
    Quando o gerente testa a regra "Vencendo" com o lote "L2311-045" do SKU "7891000100103", tags "PERECIVEL" e <dias> dias para vencer
    Então o teste diz que a regra <resultado> com a consequência "<consequencia>"
    E nenhuma notificação foi criada

    Exemplos:
      | dias | resultado      | consequencia                                                                      |
      | 3    | dispararia     | Sugestão: criar promoção para o lote L2311-045 do SKU 7891000100103 (regra 'Vencendo') |
      | 4    | não dispararia |                                                                                   |

  Esquema do Cenário: O Motor executa a consequência de cada regra (Strategy)
    Dado que existe a regra "Regra" com gatilho "SELL_OUT_REGISTRADO", consequência "<consequencia>" e a condição "TAG" "IGUAL" "PERECIVEL"
    Quando chega o evento "SELL_OUT_REGISTRADO" do lote "L2311-045" do SKU "7891000100103" com tags "PERECIVEL, ALTO_GIRO" e estoque 18
    Então o gerente recebe a notificação "<tipo>" com o texto "<texto>"
    E fica registrada a execução da regra "Regra" em 18/11/2026 às 10:00 com o evento "Venda registrada: SKU 7891000100103, lote L2311-045, estoque 18"

    Exemplos:
      | consequencia                | tipo                  | texto                                                                                   |
      | NOTIFICAR_GERENTE           | AVISO                 | Regra 'Regra': Venda registrada: SKU 7891000100103, lote L2311-045, estoque 18           |
      | SUGERIR_PROMOCAO            | SUGESTAO_DE_PROMOCAO  | Sugestão: criar promoção para o lote L2311-045 do SKU 7891000100103 (regra 'Regra')      |
      | CRIAR_SUGESTAO_DE_REPOSICAO | SUGESTAO_DE_REPOSICAO | Sugestão: requisitar ao CD o SKU 7891000100103 (estoque 18) (regra 'Regra')              |

  Esquema do Cenário: O Motor não dispara regra inativa, de outro gatilho ou com condição falsa
    Dado que existe a regra "Perecível acabando" com gatilho "<gatilho>", consequência "NOTIFICAR_GERENTE" e a condição "ESTOQUE_DISPONIVEL" "MENOR_OU_IGUAL" "20"
    E que a regra "Perecível acabando" está "<situacao>"
    Quando chega o evento "SELL_OUT_REGISTRADO" do lote "L2311-045" do SKU "7891000100103" com tags "PERECIVEL" e estoque <estoque>
    Então nenhuma notificação foi criada
    E nenhuma execução foi registrada

    Exemplos:
      | gatilho             | situacao | estoque |
      | SELL_OUT_REGISTRADO | INATIVA  | 18      |
      | ESTOQUE_BAIXO       | ATIVA    | 18      |
      | SELL_OUT_REGISTRADO | ATIVA    | 21      |
