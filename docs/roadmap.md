# Roadmap em PRs pequenas

Cada item é uma branch e uma PR. Marque `[x]` quando for mergeado. A ordem pode mudar, mas cada PR continua com um assunto só.

## Base
- [x] `docs/claude-md-e-design`: `CLAUDE.md`, design, roadmap e CSV de exemplo (esta PR)
- [x] `chore/ci`: workflow do GitHub Actions (Java 21, cache do Maven, `./mvnw -B verify`)
- [x] `chore/config-local`: .env.example e remoção do baseline-on-migrate
- [ ] Regra da `main` no GitHub: exigir PR e CI verde (configuração, sem código)
- [x] `fix/datasource-defaults`: dispensado, o CI passou sem ele
- [x] `chore/open-in-view-false`: desativa o open-in-view do JPA

## Banco e entidades (migrations em partes)
- [x] `feat/modelo-empresa-standard-metrica`: V1 com `tb_empresa`, `tb_standard`, `tb_metrica` (colunas opcionais de energia e consumo) + entidades, repositories e testes
- [x] `feat/modelo-lote`: V2 com `tb_lote` + entidade, repository e testes
- [ ] `feat/modelo-pesagem-mortalidade`: V3 com `tb_pesagem` e `tb_mortalidade` + entidades, repositories e testes

## Regras e API
- [ ] `feat/calculo-lote`: `CalculoLote` puro, só testes unitários
- [ ] `feat/importador-standard-csv`: importador e endpoint (inclui `lombok-mapstruct-binding` se já houver mapper)
- [ ] `feat/lote-criar-finalizar`
- [ ] `feat/pesagens`
- [ ] `feat/mortalidade`
- [ ] `feat/relatorio-semanal`

## Depois do MVP
- Login de admin (`tb_user` entra aqui).
- Tela com tabela e gráfico (Vaadin).
- Lançar consumo real de ração; alerta de troca de ração por peso.
- Financeiro.
