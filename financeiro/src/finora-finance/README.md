# Finora — controle financeiro PF/PJ

Frontend em Svelte 5 + TypeScript para controle financeiro pessoal e empresarial, estruturado para consumir uma API REST Spring Boot.

## Executar

```bash
npm install
npm run dev
```

O Vite encaminha `/api/*` para `http://localhost:8080`. Configure `VITE_API_BASE_URL` caso queira apontar para outra origem (a variável deve estar definida antes de iniciar o Vite). Para conferir tipos e gerar o pacote:

```bash
npm run check
npm run build
```

## Integração REST

Os caminhos ficam centralizados em `src/lib/api.ts` (`API_ROUTES`). O contrato de dados está em `src/lib/types.ts`; respostas de listagem podem ser arrays ou envelopes com `content`, `data`, `items` ou `resultados`.

Rotas esperadas pelo frontend:

- `GET /api/users`, `POST /api/users`, `PUT /api/users/{id}`
- `GET|POST /api/users/{userId}/transactions`, `PUT|DELETE /api/users/{userId}/transactions/{id}`
- `GET|POST /api/users/{userId}/categories`, `PUT /api/users/{userId}/categories/{id}`
- `GET /api/users/{userId}/statistics/monthly?year={year}`
- `GET /api/users/{userId}/statistics/yearly`
- `GET /api/users/{userId}/cashflow?inicio={date}&fim={date}&saldoInicial={amount}`
- `GET /api/users/{userId}/chat/sessions/{sessaoId}/messages`
- `POST /api/users/{userId}/chat` com `{ "sessaoId": "...", "mensagem": "..." }`

Ajuste os caminhos, os nomes dos campos da resposta e os payloads em `src/lib/api.ts` para refletir os controllers/DTOs reais do backend. Erros HTTP incluem mensagem amigável e, quando fornecidos em JSON, status e detalhe técnico.

## Funcionalidades

- Dashboard PF/PJ, cartões de resumo, gráficos mensal/anual e lançamentos recentes.
- Gestão de lançamentos, filtros, pagamento, cancelamento, edição e exclusão.
- Categorias e perfis de usuário PF/PJ com formulários adaptativos.
- Fluxo de caixa diário com filtros, saldo inicial e exportação CSV.
- Chat com histórico por sessão, sugestões rápidas, indicador de origem e isolamento pelo usuário ativo.
- Navegação responsiva, estados de carregamento, estados vazios e tratamento de erros.
