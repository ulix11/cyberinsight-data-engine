# Ataques Cibernéticos Context

**Gathered:** 2026-12-06 (revisado em 2026-12-07)
**Spec:** `.specs/features/ataques-ciberneticos/spec.md`
**Tasks:** `.specs/features/ataques-ciberneticos/tasks.md`
**Status:** Documentação revisada e fechada; pronta para orientar a etapa de ajustes no código-fonte e testes

---

## Feature Boundary

Aplicação Java (Spring Boot) de **trabalho universitário (atividade acadêmica de faculdade)** que importa `cybersecurity_attacks.csv` (25 colunas) para o PostgreSQL, valida os registros e não duplica ao reexecutar (Projeto 1). A solução deve ser simples, funcional e organizada, sem arquitetura elaborada ou recursos extras. A API REST e a aplicação web são do Projeto 2 e ficam fora.

---

## Implementation Decisions

### Escopo
- user: "a api fica pro próximo projeto mesmo o 1 só importa os dados". Substitui a escolha anterior "Importador + API REST".

### Pacote e Classe Principal
- user: "Aprovado. Use o pacote existente, matenha a classe principal e não use subagentes". Pacote oficial: `com.ulix11.cyberinsight_data_engine`.

### Duplicidade (item 09)
- user: "Hash das 25 colunas". Um hash SHA-256 dos 25 valores separados por `\u001f` é a chave de unicidade; reimportar não insere de novo.

### Validação (item 05)
- user: "Só formato nos campos tipados" e "2. Rejeitar valores negativos." (2026-12-07). As 7 colunas tipadas (`Timestamp`, `Source IP Address`, `Destination IP Address`, `Source Port`, `Destination Port`, `Packet Length >= 0`, `Anomaly Scores >= 0` finito) são obrigatórias e validadas; as 18 colunas de texto podem ficar vazias.

### Ambiente de Banco de Dados (GitHub Codespaces)
- user: "1. Alinhe tudo para que seja executável no github Codespaces" (2026-12-07). `application.properties` alinhado a `compose.yaml` (`cyberinsight`/`cyberinsight`/`cyberinsight`) com `spring-boot-docker-compose`.

### Relatório de erros (item 08)
- user: "Logs + retornos na API". Sem API, fica só o log (número do registro CSV `recordNumber` e motivo de cada rejeição + resumo final).

### Agent's Discretion
Nenhuma área foi delegada com "você decide".

### Falha de persistência por registro (IMP-07)
- user: "opção A" (2026-12-07). Sem `@Transactional` único englobando toda a importação em `ImportadorCsv.importar`; cada `save` ocorre isoladamente e erros de persistência em um registro são registrados no log sem interromper os próximos registros, cobertos por `C17`.

### Open Questions / Assumptions Pending Human Confirmation
Nenhuma questão aberta — todas as decisões humanas pendentes foram resolvidas em 2026-12-07.

---

## Specific References

`.devtemp/Descricao_Projeto01.md`, `.devtemp/encurtado-cybersecurity_attacks.csv`, `.devtemp/archive.zip`. Pedido do usuário: solução simples de trabalho universitário, sem requisitos nem funcionalidades além do enunciado.

---

## Deferred Ideas

API REST, CRUD com exclusão lógica, filtros, paginação, estatísticas, Spring Security, relatórios assíncronos, i18n, página web e OpenAPI: pertencem ao Projeto 2 (`.devtemp/Descricao_Projeto02.md`).
