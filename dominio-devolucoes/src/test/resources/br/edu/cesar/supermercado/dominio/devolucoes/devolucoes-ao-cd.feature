# language: pt
Funcionalidade: Gerenciar Devoluções ao CD (B2B)
  Lotes em quarentena (por recall ou avaria) voltam ao CD da cooperativa. O gerente abre a devolução
  ao CD com os lotes e as quantidades. Ao enviar, o sistema gera a Guia de Devolução e publica o envio;
  Rastreabilidade tira as unidades dos lotes e marca os lotes como devolvidos. Quando o CD confirma o
  recebimento, o gerente conclui a devolução. A situação só avança: aberta, enviada ao CD, concluída.

  Contexto:
    Dado que a data da devolução é 18/11/2026 16:00
    E que Rastreabilidade tem os lotes:
      | lote      | SKU      | quantidade | situação      |
      | L2311-051 | SKU-0002 | 72         | EM_QUARENTENA |
      | L2311-077 | SKU-0002 | 40         | EM_QUARENTENA |
      | L2311-045 | SKU-0001 | 120        | ATIVO         |

  Cenário: Abrir a devolução ao CD com lotes em quarentena
    Quando o gerente abre a devolução ao CD "DV-0001" pelo motivo "Recall RC-2026-0412" com os lotes:
      | lote      | quantidade |
      | L2311-051 | 72         |
      | L2311-077 | 40         |
    Então a devolução ao CD "DV-0001" fica "ABERTA" com 112 unidades

  Cenário: Lote fora de quarentena não vai para o CD
    Quando o gerente abre a devolução ao CD "DV-0001" pelo motivo "Avaria no transporte" com os lotes:
      | lote      | quantidade |
      | L2311-045 | 10         |
    Então a devolução é recusada com a mensagem "O lote L2311-045 não está em quarentena"

  Cenário: Quantidade acima da quantidade do lote é recusada
    Quando o gerente abre a devolução ao CD "DV-0001" pelo motivo "Recall RC-2026-0412" com os lotes:
      | lote      | quantidade |
      | L2311-051 | 73         |
    Então a devolução é recusada com a mensagem "A quantidade passa da quantidade do lote L2311-051 (72)"

  Cenário: Devolução ao CD sem lote é recusada
    Quando o gerente abre a devolução ao CD "DV-0001" pelo motivo "Recall RC-2026-0412" sem lotes
    Então a devolução é recusada com a mensagem "Escolha ao menos um lote"

  Cenário: Um lote não fica em duas devoluções ao CD abertas
    Dado que existe a devolução ao CD "DV-0001" com 72 unidades do lote "L2311-051"
    Quando o gerente abre a devolução ao CD "DV-0002" pelo motivo "Recall RC-2026-0412" com os lotes:
      | lote      | quantidade |
      | L2311-051 | 72         |
    Então a devolução é recusada com a mensagem "O lote L2311-051 já está na devolução ao CD DV-0001"

  Cenário: Enviar gera a guia de devolução e publica o envio
    Dado que existe a devolução ao CD "DV-0001" com 72 unidades do lote "L2311-051"
    Quando o gerente envia a devolução ao CD "DV-0001"
    Então a devolução ao CD "DV-0001" fica "ENVIADA_AO_CD" com a guia "GD-DV-0001" de 18/11/2026
    E é publicado o envio ao CD da guia "GD-DV-0001" com os itens:
      | lote      | quantidade |
      | L2311-051 | 72         |

  Cenário: A situação da devolução ao CD só avança
    Dado que existe a devolução ao CD "DV-0001" com 72 unidades do lote "L2311-051"
    Quando o gerente conclui a devolução ao CD "DV-0001"
    Então a devolução é recusada com a mensagem "Envie a devolução ao CD antes de concluir"
    Quando o gerente envia a devolução ao CD "DV-0001"
    E o gerente conclui a devolução ao CD "DV-0001"
    Então a devolução ao CD "DV-0001" fica "CONCLUIDA" com 72 unidades
    Quando o gerente envia a devolução ao CD "DV-0001"
    Então a devolução é recusada com a mensagem "A devolução ao CD já foi enviada"
