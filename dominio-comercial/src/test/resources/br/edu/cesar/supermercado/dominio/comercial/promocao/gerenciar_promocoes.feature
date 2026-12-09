# language: pt
Funcionalidade: Gerenciar promoções
  O gerente cria promoções com desconto percentual sobre um SKU inteiro ou sobre um lote dele,
  com vigência (início e fim inclusos). O desconto não pode passar do teto de 50% da cooperativa.
  Só pode haver uma promoção ativa por alvo no mesmo período. A promoção pode ser editada
  enquanto ativa e é encerrada (não apagada). O preço final aplica os descontos em camadas:
  preço de venda, depois a promoção do SKU, depois a do lote, arredondando para centavos.

  Contexto:
    Dado que o SKU "7891000100103" tem preço de venda 5.49
    E que o SKU "7891000100103" tem os lotes "L2311-045" e "L2311-046"

  Cenário: Criar promoção para um SKU
    Quando o gerente cria a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    Então a promoção "Semana do Leite" fica "ATIVA" com 5% de 19/11/2026 a 24/11/2026

  Cenário: Criar promoção para um lote
    Quando o gerente cria a promoção "Validade Leite" para o lote "L2311-045" do SKU "7891000100103" com 30% de 18/11/2026 a 20/11/2026
    Então a promoção "Validade Leite" fica "ATIVA" com 30% de 18/11/2026 a 20/11/2026

  Cenário: Desconto igual ao teto da cooperativa é aceito
    Quando o gerente cria a promoção "Queima" para o lote "L2311-045" do SKU "7891000100103" com 50% de 18/11/2026 a 18/11/2026
    Então a promoção "Queima" fica "ATIVA" com 50% de 18/11/2026 a 18/11/2026

  Esquema do Cenário: Criação recusada
    Quando o gerente cria a promoção "<nome>" para o SKU "7891000100103" com <desconto>% de <inicio> a <fim>
    Então a ação na promoção é recusada com a mensagem "<mensagem>"

    Exemplos:
      | nome  | desconto | inicio     | fim        | mensagem                                           |
      | Teste | 0        | 19/11/2026 | 24/11/2026 | O desconto deve ser maior que zero                 |
      | Teste | 50.01    | 19/11/2026 | 24/11/2026 | O desconto não pode passar do teto de 50% da cooperativa |
      | Teste | 60       | 19/11/2026 | 24/11/2026 | O desconto não pode passar do teto de 50% da cooperativa |
      | Teste | 10       | 24/11/2026 | 19/11/2026 | O fim da vigência não pode ser antes do início     |
      |       | 10       | 19/11/2026 | 24/11/2026 | O nome da promoção não pode ser vazio              |

  Cenário: Recusar duas promoções ativas para o mesmo alvo no mesmo período
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    Quando o gerente cria a promoção "Outra" para o SKU "7891000100103" com 10% de 24/11/2026 a 30/11/2026
    Então a ação na promoção é recusada com a mensagem "Já existe uma promoção ativa para este alvo nesse período"

  Cenário: Promoções de alvos diferentes ou de períodos que não se cruzam convivem
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    Quando o gerente cria a promoção "Validade Leite" para o lote "L2311-045" do SKU "7891000100103" com 30% de 19/11/2026 a 20/11/2026
    E o gerente cria a promoção "Dezembro" para o SKU "7891000100103" com 10% de 25/11/2026 a 30/11/2026
    Então a promoção "Validade Leite" fica "ATIVA" com 30% de 19/11/2026 a 20/11/2026
    E a promoção "Dezembro" fica "ATIVA" com 10% de 25/11/2026 a 30/11/2026

  Cenário: Editar uma promoção ativa
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    Quando o gerente edita a promoção "Semana do Leite" para 8% de 19/11/2026 a 26/11/2026
    Então a promoção "Semana do Leite" fica "ATIVA" com 8% de 19/11/2026 a 26/11/2026

  Cenário: Encerrar uma promoção
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    Quando o gerente encerra a promoção "Semana do Leite"
    Então a promoção "Semana do Leite" fica "ENCERRADA" com 5% de 19/11/2026 a 24/11/2026

  Cenário: Promoção encerrada não pode ser editada nem encerrada de novo
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    E que a promoção "Semana do Leite" foi encerrada
    Quando o gerente edita a promoção "Semana do Leite" para 8% de 19/11/2026 a 26/11/2026
    Então a ação na promoção é recusada com a mensagem "Promoção encerrada não pode ser editada"
    Quando o gerente encerra a promoção "Semana do Leite"
    Então a ação na promoção é recusada com a mensagem "A promoção já está encerrada"

  Esquema do Cenário: Preço final com os descontos em camadas
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    E que existe a promoção "Validade Leite" para o lote "L2311-045" do SKU "7891000100103" com 30% de 20/11/2026 a 21/11/2026
    Quando o PDV consulta o preço final do SKU "7891000100103" do lote "<lote>" em <dia>
    Então o preço final é <preco>

    Exemplos:
      | lote      | dia        | preco |
      | L2311-045 | 18/11/2026 | 5.49  |
      | L2311-045 | 19/11/2026 | 5.22  |
      | L2311-045 | 20/11/2026 | 3.65  |
      | L2311-046 | 20/11/2026 | 5.22  |
      | L2311-045 | 25/11/2026 | 5.49  |

  Cenário: Promoção encerrada não entra no preço final
    Dado que existe a promoção "Semana do Leite" para o SKU "7891000100103" com 5% de 19/11/2026 a 24/11/2026
    E que a promoção "Semana do Leite" foi encerrada
    Quando o PDV consulta o preço final do SKU "7891000100103" do lote "L2311-045" em 20/11/2026
    Então o preço final é 5.49
