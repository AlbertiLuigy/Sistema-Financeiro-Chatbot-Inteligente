# Manual do Sistema Financeiro Inteligente (PF e PJ)

## 1. Perfis de Usuário (PF e PJ)
- O sistema atende Pessoa Física (`PF`) com CPF e Pessoa Jurídica (`PJ`) com CNPJ.
- Cada usuário possui dados isolados: categorias, lançamentos e mensagens de chat pertencem exclusivamente ao seu `userId`.

## 2. Categorias
- Toda categoria possui `nome` e `tipo` (`RECEITA` ou `DESPESA`).
- Não é permitido cadastrar duas categorias com o mesmo nome (ignorando maiúsculas/minúsculas) para o mesmo usuário.

## 3. Lançamentos Financeiros
- Cada lançamento pertence a um usuário e a uma categoria do mesmo usuário.
- Tipos (`TipoLancamento`): `RECEITA` ou `DESPESA`.
- Status (`StatusLancamento`):
  - `PENDENTE`: lançamento ainda não pago/recebido.
  - `PAGO`: lançamento concluído (se não informada `dataPagamento` ao marcar como `PAGO`, o sistema preenche com a data atual).
  - `CANCELADO`: lançamento cancelado; é desconsiderado no cálculo de resumo de receitas, despesas e saldo previsto.
- Recorrência (`recorrente`): indica se o lançamento tem caráter recorrente (`true`/`false`).

## 4. Resumo e Isolamento de Dados
- O resumo financeiro de um período calcula `totalReceitas`, `totalDespesas`, `pendenteDespesas` e `saldoPrevisto` (`totalReceitas - totalDespesas`), ignorando lançamentos `CANCELADO`.
- O assistente nunca deve acessar ou divulgar dados de outro usuário.