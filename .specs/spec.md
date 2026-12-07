> **[ESPELHO LEGADO — NÃO EDITAR]**: A especificação canônica e atualizada está em [`.specs/features/ataques-ciberneticos/spec.md`](features/ataques-ciberneticos/spec.md). Este arquivo foi preservado apenas por histórico.

# Ataques Cibernéticos Specification

**Approved**: 2026-12-07 - user: "Aprovada spec"

## Problem Statement

Trabalho de faculdade (Projeto 1): uma aplicação Java que importa o arquivo `cybersecurity_attacks.csv` (25 colunas), valida os registros e os grava no PostgreSQL. A API REST e a aplicação web são do Projeto 2 e não fazem parte desta entrega. A avaliação é por requisitos objetivos, de preferência por testes automatizados.

## Goals

- [ ] Importar o CSV para o PostgreSQL, com uma linha na tabela por registro válido.
- [ ] Rejeitar registros inválidos sem interromper a importação e registrar os erros.
- [ ] Reexecutar a importação sem duplicar registros.
- [ ] Testar o processo completo e documentar a execução.

## Out of Scope

Explicitly excluded. Documented to prevent scope creep.

| Feature | Reason |
| ------- | ------ |
| API REST, autenticação, página web, relatórios, i18n, OpenAPI | São do Projeto 2; o usuário confirmou que o Projeto 1 só importa os dados |
| Exclusão lógica e CRUD | Dependem da API do Projeto 2 |
| Relatório de erros em arquivo | O usuário escolheu os logs; o retorno por API saiu com a API |
| Migrações de banco (Flyway/Liquibase), Docker, deploy | Não constam no enunciado |
| Otimização de desempenho e importação em lote paralela | Não consta no enunciado |

---

## Assumptions & Open Questions

Every ambiguity is resolved or recorded here - nothing is left silently unclear.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Escopo | Só o Projeto 1 (importador) | Correção do usuário | y |
| Chave de duplicidade | Hash SHA-256 dos 25 valores da linha, em coluna única | Escolha do usuário; o CSV não tem ID | y |
| Regra de validação | Rejeita só formato inválido em campos tipados; texto vazio é aceito | Escolha do usuário | y |
| Relatório de erros | Log da aplicação, com linha e motivo de cada rejeição e um resumo final | O usuário escolheu logs; sem API não há retorno por endpoint | n |
| Como a importação é disparada | Ao iniciar a aplicação (`CommandLineRunner`) | Sem API, é a forma mais simples | n |
| Campos tipados | Timestamp (`yyyy-MM-dd HH:mm:ss`), IPs de origem e destino (IPv4), portas (0 a 65535), Packet Length (inteiro) e Anomaly Scores (decimal); os demais 17 são texto. Campo tipado vazio conta como formato inválido | Conferido no CSV enviado (10 registros, 25 colunas); só campos de texto podem ficar vazios | y |
| Colunas de texto longas | `Payload Data` e `Device Information` ficam como `TEXT`; as demais como `varchar` padrão | O Payload tem quebras de linha e pode passar de 255 caracteres | n |
| Contagem de `lidos` | Conta registros CSV, não linhas do arquivo | Campos entre aspas têm quebra de linha: o arquivo de amostra tem 15 linhas e 10 registros | n |
| Local do CSV | Caminho em `application.properties` (`app.csv.path`), padrão `dados/cybersecurity_attacks.csv` na raiz do projeto | Mais simples; o arquivo não vai no Git | n |
| Pacote, banco e credenciais | Pacote `br.fatec.ataques`, banco `ataques`, tabela criada pelo Hibernate (`ddl-auto=update`) | Mais simples; sem migrações | n |
| Campos extras da tabela | `id` (gerado) e `hash` (único), além das 25 colunas | Necessários para a chave e a duplicidade | n |
| Conferência por SQL | Um arquivo `conferencia.sql` com `SELECT COUNT(*)` e uma amostra de linhas | Item 07 pede conferir por SQL | n |
| Testes | JUnit 5 com Spring Boot Test, H2 em memória e um CSV pequeno em `src/test/resources`; a aplicação roda no PostgreSQL | Testes rápidos e independentes de servidor | n |
| Validação em código | Regras atrás de uma interface (`ValidadorRegistro`) com uma implementação | Item 05 cita interfaces e classes abstratas | n |
| Versão do Spring Boot | A mais recente compatível com Java 25 | O enunciado fixa só Java 25 | n |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Importar o CSV para o PostgreSQL ⭐ MVP

**User Story**: As a aluno, I want importar `cybersecurity_attacks.csv` para o PostgreSQL so that os registros válidos fiquem armazenados sem duplicidade.

**Why P1**: É a entrega inteira do Projeto 1.

**Acceptance Criteria** (each line is one EARS pattern):

1. WHEN `mvn clean package` runs on a clean checkout THEN the system SHALL compile and pass every automated test  <!-- IMP-01 -->
2. The system SHALL model each CSV row as `AtaqueCibernetico` with one field per each of the 25 CSV columns  <!-- IMP-02 -->
3. WHEN the import runs THEN the system SHALL read the CSV with Apache Commons CSV and count `lidos` as the number of data rows, excluding the header  <!-- IMP-03 -->
4. WHEN a row is read THEN the system SHALL convert it into an `AtaqueCibernetico` with the typed fields parsed to their types  <!-- IMP-04 -->
5. IF a typed field has an invalid format THEN the system SHALL reject the row, not persist it and log its line number and reason  <!-- IMP-05 -->
6. WHERE a text field is empty the system SHALL accept the row  <!-- IMP-05 -->
7. IF a row has a different number of columns than the header THEN the system SHALL reject it and log its line number and reason  <!-- IMP-05 -->
8. WHEN a row is valid THEN the system SHALL persist it in the PostgreSQL table of `AtaqueCibernetico`, so that `SELECT COUNT(*)` on that table equals `importados` after the first import into an empty table  <!-- IMP-06 -->
9. IF a row is rejected or fails to persist THEN the system SHALL continue with the next rows  <!-- IMP-07 -->
10. WHEN the import finishes THEN the system SHALL log a summary with `lidos`, `importados`, `duplicados` and `rejeitados`  <!-- IMP-07 -->
11. WHEN the import runs again with the same CSV THEN the system SHALL insert zero new rows and count the existing ones as `duplicados`  <!-- IMP-08 -->
12. IF two rows of the same CSV are identical THEN the system SHALL insert one and count the other as `duplicados`  <!-- IMP-08 -->
13. WHEN the application starts THEN the system SHALL run the import of the CSV at the configured path  <!-- IMP-09 -->
14. IF the CSV file does not exist at the configured path THEN the system SHALL log an error message and persist nothing  <!-- IMP-09 -->

**Independent Test**: Com o banco vazio, iniciar a aplicação e conferir `SELECT COUNT(*)` igual a `importados`; iniciar de novo e ver `importados` 0 e a contagem inalterada.

---

### P2: Testes e documentação

**User Story**: As a aluno, I want testes automatizados e documentação so that a avaliação e a demonstração sigam o enunciado.

**Why P2**: Item 10 do enunciado; não bloqueia a importação.

**Acceptance Criteria**:

1. WHEN `mvn test` runs THEN the system SHALL execute automated tests for the full import: the first run, the rejection of an invalid row and the second run with zero inserts  <!-- DOC-01 -->
2. The system SHALL provide a `README.md` with the requirements, the steps to create the database, to set `app.csv.path` and to run the import, and how to check the result with `conferencia.sql`  <!-- DOC-02 -->

**Independent Test**: Rodar `mvn test` e seguir o README do zero.

---

## Requirement Traceability

Each requirement gets a unique ID for tracking across design, tasks, and validation.

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| IMP-01 | P1: Importar o CSV | Design | Pending |
| IMP-02 | P1: Importar o CSV | Design | Pending |
| IMP-03 | P1: Importar o CSV | Design | Pending |
| IMP-04 | P1: Importar o CSV | Design | Pending |
| IMP-05 | P1: Importar o CSV | Design | Pending |
| IMP-06 | P1: Importar o CSV | Design | Pending |
| IMP-07 | P1: Importar o CSV | Design | Pending |
| IMP-08 | P1: Importar o CSV | Design | Pending |
| IMP-09 | P1: Importar o CSV | Design | Pending |
| DOC-01 | P2: Testes e documentação | - | Pending |
| DOC-02 | P2: Testes e documentação | - | Pending |

**Coverage:** 11 total, 0 mapped to tasks, 11 unmapped ⚠️

---

## Sources

- `.devtemp/Descricao_Projeto01.md` - os 10 itens do Projeto 1 e a entrega do importador
- `.devtemp/Descricao_Projeto02.md` - só para separar o que é do Projeto 2 (fora desta entrega)
- Respostas do usuário em `context.md`

---

## Success Criteria

- [ ] A segunda execução da importação insere zero registros.
- [ ] `mvn clean package` termina verde, com os testes da importação.
- [ ] O README permite repetir a importação e a conferência por SQL do zero.