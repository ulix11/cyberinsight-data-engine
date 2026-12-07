# Ataques Cibernéticos Specification

**Approved**: 2026-12-07 - user: "Aprovada spec" *(revisão documental pré-código concluída em 2026-12-07 com todas as dúvidas resolvidas pelo usuário)*

## Problem Statement

Aplicação Java (Projeto 1) que importa o arquivo `cybersecurity_attacks.csv` (25 colunas), valida os registros e os grava no PostgreSQL sem duplicidade. A API REST e a aplicação web pertencem ao Projeto 2 (`.devtemp/Descricao_Projeto02.md`) e não fazem parte desta entrega. A avaliação será baseada em requisitos objetivos de funcionamento, preferencialmente por testes automatizados.

## Natureza Acadêmica e Diretriz de Simplicidade

Este projeto faz parte de uma **atividade acadêmica de faculdade** (Projeto 1 descrito em `.devtemp/Descricao_Projeto01.md`) e deve ser tratado como um **trabalho universitário**.

- A solução esperada deve ser **simples, funcional e organizada**, atendendo rigorosamente aos requisitos do enunciado original.
- **Não** usar arquitetura excessivamente elaborada, padrões avançados, otimizações desnecessárias ou funcionalidades adicionais fora do enunciado.
- Em caso de diferentes alternativas técnicas, deve-se **priorizar a implementação mais simples** que satisfaça integralmente o requisito.
- O material anexado (`.devtemp/Descricao_Projeto01.md` e o CSV de amostra `.devtemp/encurtado-cybersecurity_attacks.csv` / `archive.zip`) é a principal referência e determina os limites do escopo e as decisões técnicas.

## Goals

- [ ] Importar o CSV para o PostgreSQL, com uma linha na tabela por registro válido.
- [ ] Rejeitar registros inválidos sem interromper a importação e registrar os erros em log.
- [ ] Reexecutar a importação sem duplicar registros.
- [ ] Testar o processo completo e documentar a execução.

## Out of Scope

Explicitly excluded. Documented to prevent scope creep.

| Feature | Reason |
| ------- | ------ |
| API REST, autenticação, página web, relatórios, i18n, OpenAPI | São do Projeto 2; o usuário confirmou que o Projeto 1 só importa os dados |
| Exclusão lógica e CRUD | Dependem da API do Projeto 2 |
| Relatório de erros em arquivo | O usuário escolheu os logs; o retorno por API saiu com a API |
| Migrações de banco (Flyway/Liquibase), deploy em nuvem | Não constam no enunciado |
| Otimização de desempenho e importação em lote paralela | Não consta no enunciado; contraria a simplicidade do trabalho universitário |

---

## Assumptions & Open Questions

Every ambiguity is resolved or recorded here - nothing is left silently unclear.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Escopo | Só o Projeto 1 (importador CSV para PostgreSQL) | Correção do usuário | y |
| Chave de duplicidade | Hash SHA-256 dos 25 valores da linha (separados por `\u001f`) em coluna única `hash` | Escolha do usuário; o CSV não tem ID | y |
| Regra de validação | Rejeita só formato inválido em campos tipados (7 colunas); as demais 18 colunas de texto aceitam valor vazio | Escolha do usuário; corrigida contagem de 17 para 18 colunas de texto | y |
| Relatório de erros | Log da aplicação, com número do registro CSV (`recordNumber`) e motivo de cada rejeição, mais um resumo final | O usuário escolheu logs; sem API não há retorno por endpoint | n |
| Como a importação é disparada | Ao iniciar a aplicação (`CommandLineRunner`) | Sem API, é a forma mais simples | n |
| Campos tipados (7 de 25) | `Timestamp` (`yyyy-MM-dd HH:mm:ss`), `Source IP Address` e `Destination IP Address` (IPv4), `Source Port` e `Destination Port` (0 a 65535), `Packet Length` (inteiro `>= 0`) e `Anomaly Scores` (decimal finito `>= 0`; rejeitar `NaN`/`Infinity`); os demais 18 são texto. Campo tipado vazio conta como formato inválido | Conferido na amostra (10 registros, 25 colunas) e nos 40.000 registros de `archive.zip`; usuário decidiu rejeitar negativos ("2. Rejeitar valores negativos.") | y |
| Limites numéricos de `Packet Length` e `Anomaly Scores` | Rejeitar valores negativos (`Packet Length < 0` ou `Anomaly Scores < 0`); sem limite superior artificial além do tipo (`Integer` e `Double` finito) | Usuário confirmou em 2026-12-07: `"2. Rejeitar valores negativos."` | y |
| Colunas de texto longas | `Payload Data` e `Device Information` ficam como `TEXT`; as demais colunas de texto como `varchar` padrão | `Payload Data` tem quebras de linha e pode passar de 255 caracteres; ambos foram mantidos como `TEXT` por segurança | n |
| Contagem de `lidos` | Conta registros CSV (excluindo cabeçalho), não linhas físicas do arquivo | Campos entre aspas têm quebra de linha: a amostra tem 15 linhas físicas e 10 registros | n |
| Local do CSV | Caminho em `application.properties` (`app.csv.path`), padrão `dados/cybersecurity_attacks.csv` na raiz do projeto | Mais simples; o arquivo grande não vai no Git | n |
| Pacote Java | Pacote `com.ulix11.cyberinsight_data_engine` (mantendo o pacote e a classe principal existentes) | Aprovado pelo usuário em `tasks.md` (`2026-12-07`); corrige menção anterior a `br.fatec.ataques` | y |
| Banco de dados, credenciais e `compose.yaml` | Alinhado ao `compose.yaml` para execução no GitHub Codespaces: banco `cyberinsight`, usuário/senha `cyberinsight`/`cyberinsight` (com override por `DB_URL`, `DB_USER`, `DB_PASSWORD`), `ddl-auto=update` e suporte de `spring-boot-docker-compose` | Usuário confirmou em 2026-12-07: `"1. Alinhe tudo para que seja executável no github Codespaces"` | y |
| Campos extras da tabela | `id` (gerado) e `hash` (único), além das 25 colunas do CSV (total de 27 atributos persistentes) | Necessários para a chave primária e a idempotência | n |
| Continuidade em falha de persistência (`IMP-07`) | Não envolver o arquivo inteiro em uma única transação `@Transactional` para que falha de gravação em um registro não marque a transação inteira como `rollback-only`; manter teste dedicado (`C17`) | Usuário escolheu em 2026-12-07: `"opção A"` — isola cada `save` e comprova continuidade nos próximos registros | y |
| Conferência por SQL | Arquivo `conferencia.sql` com `SELECT COUNT(*)` e uma amostra de linhas (`LIMIT 10`) | Item 07 do enunciado pede conferir por SQL | n |
| Testes | JUnit 5 com Spring Boot Test, H2 em memória e `amostra.csv` em `src/test/resources`; a aplicação roda no PostgreSQL | Testes rápidos e independentes de servidor PostgreSQL | n |
| Validação em código | Regras atrás da interface `ValidadorRegistro` com implementação `ValidadorFormato` e exceção `RegistroInvalidoException` | Item 05 do enunciado cita interfaces e exceções, mantendo desenho simples | n |
| Versão do Spring Boot | Spring Boot `4.2.0` com Java `25` (já configurado em `pom.xml`) | Alinhado ao `pom.xml` existente e compatível com Java 25 | y |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## CSV Schema (25 Columns)

Mapeamento exato das 25 colunas de `cybersecurity_attacks.csv` para `AtaqueCibernetico` (`IMP-02`, `IMP-04`, `IMP-05`):

| Índice | Coluna no CSV | Campo Java | Tipo Java | Coluna JPA | Validação (`ValidadorFormato`) |
| ------ | ------------- | ---------- | --------- | ---------- | ------------------------------ |
| 0 | `Timestamp` | `timestamp` | `LocalDateTime` | padrão | Obrigatório, formato `yyyy-MM-dd HH:mm:ss` |
| 1 | `Source IP Address` | `sourceIp` | `String` | padrão | Obrigatório, IPv4 válido (4 octetos `0..255`) |
| 2 | `Destination IP Address` | `destinationIp` | `String` | padrão | Obrigatório, IPv4 válido (4 octetos `0..255`) |
| 3 | `Source Port` | `sourcePort` | `Integer` | padrão | Obrigatório, inteiro `0..65535` |
| 4 | `Destination Port` | `destinationPort` | `Integer` | padrão | Obrigatório, inteiro `0..65535` |
| 5 | `Protocol` | `protocol` | `String` | padrão | Texto (aceita vazio) |
| 6 | `Packet Length` | `packetLength` | `Integer` | padrão | Obrigatório, inteiro `>= 0` |
| 7 | `Packet Type` | `packetType` | `String` | padrão | Texto (aceita vazio) |
| 8 | `Traffic Type` | `trafficType` | `String` | padrão | Texto (aceita vazio) |
| 9 | `Payload Data` | `payloadData` | `String` | `TEXT` | Texto (aceita vazio) |
| 10 | `Malware Indicators` | `malwareIndicators` | `String` | padrão | Texto (aceita vazio) |
| 11 | `Anomaly Scores` | `anomalyScores` | `Double` | padrão | Obrigatório, decimal finito `>= 0` (`Double.isFinite`) |
| 12 | `Alerts/Warnings` | `alertsWarnings` | `String` | padrão | Texto (aceita vazio) |
| 13 | `Attack Type` | `attackType` | `String` | padrão | Texto (aceita vazio) |
| 14 | `Attack Signature` | `attackSignature` | `String` | padrão | Texto (aceita vazio) |
| 15 | `Action Taken` | `actionTaken` | `String` | padrão | Texto (aceita vazio) |
| 16 | `Severity Level` | `severityLevel` | `String` | padrão | Texto (aceita vazio) |
| 17 | `User Information` | `userInformation` | `String` | padrão | Texto (aceita vazio) |
| 18 | `Device Information` | `deviceInformation` | `String` | `TEXT` | Texto (aceita vazio) |
| 19 | `Network Segment` | `networkSegment` | `String` | padrão | Texto (aceita vazio) |
| 20 | `Geo-location Data` | `geoLocationData` | `String` | padrão | Texto (aceita vazio) |
| 21 | `Proxy Information` | `proxyInformation` | `String` | padrão | Texto (aceita vazio) |
| 22 | `Firewall Logs` | `firewallLogs` | `String` | padrão | Texto (aceita vazio) |
| 23 | `IDS/IPS Alerts` | `idsIpsAlerts` | `String` | padrão | Texto (aceita vazio) |
| 24 | `Log Source` | `logSource` | `String` | padrão | Texto (aceita vazio) |

Além das 25 colunas acima, a entidade possui `id` (`Long`, `@Id`, `IDENTITY`) e `hash` (`String`, `nullable=false`, `unique=true`), totalizando **27 atributos persistentes**.

---

## User Stories

### P1: Importar o CSV para o PostgreSQL ⭐ MVP

**User Story**: As a aluno, I want importar `cybersecurity_attacks.csv` para o PostgreSQL so that os registros válidos fiquem armazenados sem duplicidade.

**Why P1**: É a entrega inteira do Projeto 1.

**Acceptance Criteria** (each line is one EARS pattern):

1. WHEN `mvn clean package` runs on a clean checkout THEN the system SHALL compile and pass every automated test  <!-- IMP-01 -->
2. The system SHALL model each CSV row as `AtaqueCibernetico` with one field per each of the 25 CSV columns, plus `id` and unique `hash`, storing `Payload Data` and `Device Information` as `TEXT`  <!-- IMP-02 -->
3. WHEN the import runs THEN the system SHALL read the CSV with Apache Commons CSV and count `lidos` as the number of data records, excluding the header  <!-- IMP-03 -->
4. WHEN a valid CSV record is read THEN the system SHALL convert it into an `AtaqueCibernetico` with all 25 columns mapped and typed fields parsed to their Java types  <!-- IMP-04 -->
5. IF a typed field has an invalid format, is negative (`Packet Length < 0` or `Anomaly Scores < 0`), or is empty THEN the system SHALL reject the record, not persist it and log its CSV record number and reason  <!-- IMP-05 -->
6. WHEN a record has valid typed fields and one or more empty text fields THEN the system SHALL accept the record  <!-- IMP-05 -->
7. IF a record has a different number of columns than 25 THEN the system SHALL reject it and log its CSV record number and reason  <!-- IMP-05 -->
8. WHEN a record is valid THEN the system SHALL persist it in the `ataque_cibernetico` table (PostgreSQL at runtime, H2 in automated tests), so that `SELECT COUNT(*)` equals `importados` after the first import into an empty table  <!-- IMP-06 -->
9. IF a record is rejected or fails to persist THEN the system SHALL log the failure and continue with the next records  <!-- IMP-07 -->
10. WHEN the import finishes THEN the system SHALL log a summary with `lidos`, `importados`, `duplicados` and `rejeitados`  <!-- IMP-07 -->
11. WHEN the import runs again with the same CSV THEN the system SHALL insert zero new rows and count the existing ones as `duplicados`  <!-- IMP-08 -->
12. IF two records of the same CSV are identical THEN the system SHALL insert one and count the other as `duplicados`  <!-- IMP-08 -->
13. WHEN the application starts THEN the system SHALL run the import of the CSV at the configured `app.csv.path`  <!-- IMP-09 -->
14. IF the CSV file does not exist at `app.csv.path` THEN the system SHALL log an error message and persist nothing  <!-- IMP-09 -->

**Independent Test**: Com o banco vazio, iniciar a aplicação e conferir `SELECT COUNT(*)` igual a `importados`; iniciar de novo e ver `importados` 0 e a contagem inalterada.

---

### P2: Testes e documentação

**User Story**: As a aluno, I want testes automatizados e documentação so that a avaliação e a demonstração sigam o enunciado.

**Why P2**: Item 10 do enunciado; não bloqueia a importação.

**Acceptance Criteria**:

1. WHEN `mvn test` runs THEN the system SHALL execute automated unit and integration tests covering validation, conversion, hashing, startup runner and the full import (first run, rejection of an invalid record and second run with zero inserts)  <!-- DOC-01 -->
2. The system SHALL provide a `README.md` with the prerequisites, the steps to start/prepare the PostgreSQL database (via `compose.yaml` in GitHub Codespaces or local PostgreSQL), to set `app.csv.path`, to run `mvn test` and the import, and how to check the result with `conferencia.sql`  <!-- DOC-02 -->

**Independent Test**: Rodar `mvn test` e seguir o README do zero.

---

## Edge Cases

- IF the CSV contains only the header row (0 data records) THEN the system SHALL finish with `lidos=0`, `importados=0`, `duplicados=0`, `rejeitados=0` and no errors.
- IF `Anomaly Scores` contains `NaN`, `Infinity`, or a negative number, or `Packet Length` is negative THEN the system SHALL reject the record as invalid  <!-- IMP-05 -->
- WHEN `Payload Data` or `Device Information` exceeds 255 characters or contains embedded newlines inside quotes THEN the system SHALL persist the full text without truncation and count the CSV record as 1 read record.
- IF `Payload Data` or another text column in two distinct records could concatenate ambiguously (e.g. `("ab","c")` vs `("a","bc")`) THEN the system SHALL compute distinct SHA-256 hashes using a field separator (`\u001f`).

---

## Requirement Traceability

Each requirement gets a unique ID for tracking across design, tasks, and validation.

| Requirement ID | Story | Tasks | Checks | Status |
| -------------- | ----- | ----- | ------ | ------ |
| IMP-01 | P1: Importar o CSV | T1, T2 | C1 | In Tasks |
| IMP-02 | P1: Importar o CSV | T4 | C2 | In Tasks |
| IMP-03 | P1: Importar o CSV | T11, T12 | C3 | In Tasks |
| IMP-04 | P1: Importar o CSV | T10 | C4 | In Tasks |
| IMP-05 | P1: Importar o CSV | T6, T7, T8, T12 | C5, C6, C7 | In Tasks |
| IMP-06 | P1: Importar o CSV | T3, T4, T12 | C8 | In Tasks |
| IMP-07 | P1: Importar o CSV | T12 | C9, C10, C17 | In Tasks |
| IMP-08 | P1: Importar o CSV | T5, T9, T12 | C11, C12 | In Tasks |
| IMP-09 | P1: Importar o CSV | T3, T13 | C13, C14 | In Tasks |
| DOC-01 | P2: Testes e documentação | T4, T5, T8, T9, T10, T12, T13 | C15 | In Tasks |
| DOC-02 | P2: Testes e documentação | T14, T15 | C16 | In Tasks |

**Coverage:** 11 total, 11 mapped to tasks, 0 unmapped

---

## Sources

- `.devtemp/Descricao_Projeto01.md` - os 10 itens do Projeto 1 e a entrega do importador
- `.devtemp/Descricao_Projeto02.md` - apenas para delimitar o que pertence ao Projeto 2 (fora desta entrega)
- `.devtemp/encurtado-cybersecurity_attacks.csv` e `.devtemp/archive.zip` - referência exata das 25 colunas e formatos do CSV
- `.specs/features/ataques-ciberneticos/context.md` - decisões registradas com o usuário

---

## Success Criteria

- [ ] A segunda execução da importação insere zero registros.
- [ ] `mvn clean package` termina verde, com todos os testes da importação passando.
- [ ] A entidade e o conversor mapeiam exatamente todas as 25 colunas do CSV.
- [ ] O README permite repetir a importação e a conferência por SQL do zero.
