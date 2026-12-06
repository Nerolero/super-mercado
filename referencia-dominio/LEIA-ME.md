# Código de referência (não é o projeto oficial)

Implementação em Java puro da lógica de domínio das funcionalidades, escrita antes da escolha da base do projeto.
Não segue a estrutura de módulos oficial e ainda usa o nome antigo "suprimentos" para o pacote de compras e fornecedores,
que no projeto oficial pertencem ao subdomínio Estoque. Também não tem a Venda.

Use como fonte das regras de negócio e dos padrões (veja `docs/padroes.md`) ao implementar cada agregado no projeto oficial.
Compila com Java 21 sem nenhuma biblioteca: `javac -d out $(find main -name "*.java")`.
