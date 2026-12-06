# language: pt
Funcionalidade: Gerenciar tarefas recorrentes e a lista de tarefas
  Uma tarefa recorrente gera, para cada lote da categoria, uma tarefa no dia do
  gatilho. Ao marcar a tarefa como feita, a ação é executada.

  Contexto:
    Dado que hoje é 18/11/2026
    E que existe a tarefa recorrente "Desconto de laticínios" da categoria "Laticínios" com gatilho de 3 dias e ação "Aplicar desconto" de 30%
    E que existe a tarefa recorrente "Revisão de congelados" da categoria "Congelados" com gatilho de 7 dias e ação "Revisar o lote"
    E que existem os lotes:
      | lote      | produto                       | categoria  | validade   |
      | L2311-045 | Leite Integral 1L             | Laticínios | 21/11/2026 |
      | L2311-020 | Queijo Prato 500g             | Laticínios | 28/11/2026 |
      | L2310-112 | Peito de Frango Congelado 1kg | Congelados | 25/11/2026 |

  Cenário: Criar tarefa recorrente
    Quando o gerente cria a tarefa recorrente "Retirar laticínios da prateleira" da categoria "Laticínios" com gatilho de 1 dia e ação "Retirar da prateleira"
    Então a tarefa recorrente "Retirar laticínios da prateleira" fica ligada

  Cenário: Gerar tarefas para os lotes que atingiram o gatilho
    Quando o sistema gera as tarefas do dia
    Então existe a tarefa "Aplicar desconto de 30%" para o lote "L2311-045" com prazo 18/11/2026
    E existe a tarefa "Revisar o lote" para o lote "L2310-112" com prazo 18/11/2026
    E não existe tarefa para o lote "L2311-020"

  Cenário: Não gerar tarefa duplicada para o mesmo lote
    Dado que as tarefas do dia já foram geradas
    Quando o sistema gera as tarefas do dia
    Então o lote "L2311-045" tem 1 tarefa de "Desconto de laticínios"

  Cenário: Lote em recall não gera tarefa
    Dado que o lote "L2311-045" está em recall
    Quando o sistema gera as tarefas do dia
    Então não existe tarefa para o lote "L2311-045"

  Cenário: Marcar tarefa de desconto como feita cria a promoção do lote
    Dado que as tarefas do dia já foram geradas
    Quando o gerente marca como feita a tarefa do lote "L2311-045"
    Então a tarefa do lote "L2311-045" fica "Feita"
    E existe uma promoção ativa de 30% para o lote "L2311-045" com origem "Tarefa recorrente"

  Cenário: Desligar tarefa recorrente
    Quando o gerente desliga a tarefa recorrente "Revisão de congelados"
    E o sistema gera as tarefas do dia
    Então não existe tarefa para o lote "L2310-112"
