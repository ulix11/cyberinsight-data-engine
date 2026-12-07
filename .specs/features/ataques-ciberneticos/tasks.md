# Ataques Cibernéticos Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - projeto acadêmico (trabalho universitário); seguir a implementação mais simples que atende integralmente a `.specs/features/ataques-ciberneticos/spec.md` (pacote `com.ulix11.cyberinsight_data_engine`)
**Status**: Approved
**Approved**: 2026-12-07 - user: "Aprovado. Use o pacote existente, matenha a classe principal e não use subagentes"
**Build**: `mvn -B -q clean package`

---

## Test Coverage Matrix

> Generated from the spec and the enunciado - confirm before Execute. Guidelines found: none - strong defaults applied; runner JUnit 5 via `mvn`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Validação, hash e conversão (`ValidadorFormato`, `HashRegistro`, `ConversorRegistro`) | unit | Todos os ramos; 1:1 com os critérios IMP-04, IMP-05 e IMP-08 | `src/test/java/com/ulix11/cyberinsight_data_engine/*Test.java` | `mvn -B -q test -Dtest=<Classe>` |
| Importação (`ImportadorCsv`) | integration | Primeira execução, linha inválida, colunas a mais ou a menos, falha de persistência, CSV só com cabeçalho, reexecução e duplicata no mesmo CSV, com H2 em memória | `src/test/java/com/ulix11/cyberinsight_data_engine/ImportadorCsvTest.java` | `mvn -B -q test -Dtest=ImportadorCsvTest` |
| Disparo na partida (`ImportacaoRunner`) | integration | CSV existente e CSV ausente | `src/test/java/com/ulix11/cyberinsight_data_engine/ImportacaoRunnerTest.java` | `mvn -B -q test -Dtest=ImportacaoRunnerTest` |
| Entidade e repositório | integration | Mapeamento exato das 25 colunas do CSV + `id` + `hash`, campos `TEXT` (>255 chars) e consulta por `hash` | `src/test/java/com/ulix11/cyberinsight_data_engine/AtaqueCibernetico*Test.java` | `mvn -B -q test -Dtest=AtaqueCibernetico*Test` |
| Exceção, interface, record, config, pom, SQL, README | none | - (build gate only) | - | build gate only |

## Gate Check Commands

> Generated from the spec. Este ambiente possui Java 25 e Maven (`mvn` / `./mvnw`). Em execução sandbox onde `~/.m2/repository` é somente leitura, usar `-o -Daether.syncContext.named.factory=noop` nos comandos `mvn` (ex.: `mvn -B -q -o -Daether.syncContext.named.factory=noop test`) ou executar fora do sandbox.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | After tasks with unit tests only | `mvn -B -q test -Dtest=<Classe do teste>` |
| Full | After tasks with integration tests | `mvn -B -q test` |
| Build | After config-only tasks and at the end | `mvn -B -q clean package` |

---

## Execution Plan

### Phase 1: Base

```
T1 → T2 → T3
```

### Phase 2: Modelo

```
T3 → T4 → T5
```

### Phase 3: Regras do registro

```
T5 → T6 → T7 → T8 → T9 → T10
```

### Phase 4: Importação

```
T10 → T11 → T12 → T13
```

### Phase 5: Entrega

```
T13 → T14 → T15
```

---

## Task Breakdown

### T1: Criar ou revisar o pom.xml

**What**: `pom.xml` com Java 25, Spring Boot `4.2.0`, Spring Data JPA, driver PostgreSQL, Apache Commons CSV, H2 e starter de testes
**Where**: `pom.xml`
**Depends on**: None
**Reuses**: nada
**Requirement**: IMP-01

**Done when**:

- [ ] `java.version` é 25 e as dependências necessárias do Projeto 1 estão presentes (incluindo `spring-boot-docker-compose` para execução direta com `compose.yaml` no GitHub Codespaces)
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `build: configura o projeto Maven com Spring Boot`

---

### T2: Manter a classe principal

**What**: manter a classe existente `@SpringBootApplication` como ponto de entrada
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/CyberinsightDataEngineApplication.java`
**Depends on**: T1
**Reuses**: classe inicial do repositório
**Requirement**: IMP-01

**Done when**:

- [ ] A aplicação compila e `CyberinsightDataEngineApplicationTests#contextLoads` passa sem erro
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: valida a classe principal da aplicação`

---

### T3: Configurar banco e caminho do CSV

**What**: `application.properties` (e `src/test/resources/application.properties` com H2) alinhado ao `compose.yaml` (`cyberinsight`/`cyberinsight`/`cyberinsight` no PostgreSQL, com override por `DB_URL`, `DB_USER`, `DB_PASSWORD`), `ddl-auto=update` e `app.csv.path=dados/cybersecurity_attacks.csv`
**Where**: `src/main/resources/application.properties`
**Depends on**: T2
**Reuses**: `compose.yaml`
**Requirement**: IMP-06, IMP-09

**Done when**:

- [ ] As propriedades de datasource apontam por padrão para `jdbc:postgresql://localhost:5432/cyberinsight` (`cyberinsight`/`cyberinsight`), compatíveis com `compose.yaml` no GitHub Codespaces, além de `ddl-auto=update` e `app.csv.path`
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: configura PostgreSQL e caminho do CSV`

---

### T4: Modelar AtaqueCibernetico

**What**: entidade JPA com `id`, `hash` único e um campo para cada uma das 25 colunas exatas do CSV (corrigindo o rascunho atual que usou `packetRate` no lugar de `malwareIndicators`, omitiu `attackType` e deixou `deviceInformation` sem `TEXT`)
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/AtaqueCibernetico.java`
**Depends on**: T3
**Reuses**: tabela `CSV Schema (25 Columns)` de `spec.md`
**Requirement**: IMP-02, IMP-06

**Done when**:

- [ ] `Timestamp` é `LocalDateTime`, `Source Port`, `Destination Port` e `Packet Length` são `Integer`, `Anomaly Scores` é `Double`, os demais 18 campos do CSV são `String` (com `malwareIndicators` na coluna 10 e `attackType` na coluna 13)
- [ ] `payloadData` e `deviceInformation` possuem `@Column(columnDefinition="TEXT")`
- [ ] Teste `AtaqueCiberneticoTest` (H2) confirma 27 atributos persistentes (25 colunas do CSV, `id`, `hash`) e grava e lê um registro com textos > 255 caracteres em `payloadData` e `deviceInformation`
- [ ] Gate check passes: `mvn -B -q test -Dtest=AtaqueCiberneticoTest`
- [ ] Test count: 2 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: modela a entidade AtaqueCibernetico`

---

### T5: Criar o repositório

**What**: `JpaRepository` com `existsByHash(String)`
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/AtaqueCiberneticoRepository.java`
**Depends on**: T4
**Reuses**: T4
**Requirement**: IMP-08

**Done when**:

- [ ] Teste `AtaqueCiberneticoRepositoryTest` confirma `existsByHash` verdadeiro para hash gravado e falso para outro
- [ ] Gate check passes: `mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest`
- [ ] Test count: 1 test passes (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: adiciona o repositório com existsByHash`

---

### T6: Criar RegistroInvalidoException

**What**: exceção checada com a mensagem do motivo da rejeição
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/RegistroInvalidoException.java`
**Depends on**: T5
**Reuses**: nada
**Requirement**: IMP-05

**Done when**:

- [ ] A classe compila
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: adiciona RegistroInvalidoException`

---

### T7: Criar a interface ValidadorRegistro

**What**: interface `void validar(CSVRecord)` que lança `RegistroInvalidoException`
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/ValidadorRegistro.java`
**Depends on**: T6
**Reuses**: T6
**Requirement**: IMP-05

**Done when**:

- [ ] A interface compila
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: adiciona a interface ValidadorRegistro`

---

### T8: Implementar ValidadorFormato

**What**: valida os 7 campos tipados (`Timestamp` `yyyy-MM-dd HH:mm:ss`, IPv4, portas 0..65535, `Packet Length` inteiro `>= 0`, `Anomaly Scores` decimal finito `>= 0`) e o total de 25 colunas; as 18 colunas de texto aceitam vazio, campo tipado vazio ou negativo é rejeitado
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/ValidadorFormato.java`
**Depends on**: T7
**Reuses**: T7
**Requirement**: IMP-05

**Done when**:

- [ ] Teste `ValidadorFormatoTest` cobre: registro válido; timestamp, IP, porta (-1 e 65536), `Packet Length` inválido ou negativo (`-1`), `Anomaly Scores` inválido, negativo (`-0.1`) ou `NaN`/`Infinity`; campo tipado vazio; texto vazio aceito (`aceitaTextoVazio`); colunas a mais e a menos
- [ ] Gate check passes: `mvn -B -q test -Dtest=ValidadorFormatoTest`
- [ ] Test count: 11 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: valida o formato dos campos tipados`

---

### T9: Implementar HashRegistro

**What**: SHA-256 dos 25 valores da linha, com separador `\u001f` entre os valores, em hexadecimal
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/HashRegistro.java`
**Depends on**: T8
**Reuses**: nada
**Requirement**: IMP-08

**Done when**:

- [ ] Teste `HashRegistroTest` confirma: mesma linha dá o mesmo hash; mudar um valor muda o hash; `("ab","c")` e `("a","bc")` dão hashes diferentes
- [ ] Gate check passes: `mvn -B -q test -Dtest=HashRegistroTest`
- [ ] Test count: 3 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: calcula o hash SHA-256 do registro`

---

### T10: Implementar ConversorRegistro

**What**: converte um `CSVRecord` válido em `AtaqueCibernetico` mapeando todas as 25 colunas (incluindo `malwareIndicators` e `attackType`) e preenchendo o `hash` via `HashRegistro`
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/ConversorRegistro.java`
**Depends on**: T9
**Reuses**: T4, T9
**Requirement**: IMP-04

**Done when**:

- [ ] Teste `ConversorRegistroTest` confirma os 7 campos tipados convertidos ao seu tipo e os 18 campos de texto (inclusive `malwareIndicators` e `attackType`) copiados exatamente sem omissão ou alteração
- [ ] Gate check passes: `mvn -B -q test -Dtest=ConversorRegistroTest`
- [ ] Test count: 2 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: converte registros do CSV em AtaqueCibernetico`

---

### T11: Criar o CSV de teste

**What**: `amostra.csv` com os 10 registros do arquivo `.devtemp/encurtado-cybersecurity_attacks.csv` enviado
**Where**: `src/test/resources/amostra.csv`
**Depends on**: T10
**Reuses**: `.devtemp/encurtado-cybersecurity_attacks.csv`
**Requirement**: IMP-03

**Done when**:

- [ ] O arquivo tem 25 colunas e 10 registros (15 linhas físicas, por causa das quebras de linha no Payload)
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `test: adiciona o CSV de amostra`

---

### T12: Implementar ImportadorCsv

**What**: lê o CSV com Commons CSV, valida via `ValidadorRegistro`, converte, ignora `hash` já existente e devolve `Resultado(lidos, importados, duplicados, rejeitados)`; registra no log o número do registro (`recordNumber`) e o motivo de cada rejeição e o resumo final; erro ao gravar não interrompe os próximos registros (sem envolver toda a importação em transação única `rollback-only`)
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/ImportadorCsv.java`
**Depends on**: T11
**Reuses**: T5, T7, T8, T10
**Requirement**: IMP-03, IMP-05, IMP-06, IMP-07, IMP-08

**Done when**:

- [ ] `ImportadorCsvTest` (H2) cobre: `lidos` sem cabeçalho e com quebra de linha no campo (`amostra.csv`); primeira importação com `COUNT(*)` igual a `importados`; linha inválida rejeitada com log de número do registro e motivo; linha com colunas a mais ou a menos rejeitada; importação continua após rejeição de validação; importação continua após falha de persistência; resumo no log; segunda importação de `amostra.csv` com zero inserções e 10 duplicados; duas linhas idênticas no mesmo CSV; CSV só com cabeçalho (`lidos=0`); fluxo completo (primeira, rejeição, segunda)
- [ ] Gate check passes: `mvn -B -q test -Dtest=ImportadorCsvTest`
- [ ] Test count: 11 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: importa o CSV para o banco sem duplicar`

---

### T13: Implementar ImportacaoRunner

**What**: `CommandLineRunner` que importa o arquivo de `app.csv.path` ao iniciar; arquivo ausente gera log de erro e nada é gravado
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/ImportacaoRunner.java`
**Depends on**: T12
**Reuses**: T12
**Requirement**: IMP-09

**Done when**:

- [ ] `ImportacaoRunnerTest` cobre: com `app.csv.path` apontando para `amostra.csv`, a partida deixa 10 linhas na tabela; com caminho inexistente, a tabela fica vazia e o log tem a mensagem de erro
- [ ] Gate check passes: `mvn -B -q test`
- [ ] Test count: todos os testes do projeto passam, sem remoções

**Tests**: integration
**Gate**: full

**Commit**: `feat: executa a importação ao iniciar a aplicação`

---

### T14: Manter conferencia.sql

**What**: `SELECT COUNT(*)` e amostra de linhas da tabela `ataque_cibernetico`
**Where**: `conferencia.sql`
**Depends on**: T13
**Reuses**: arquivo existente
**Requirement**: DOC-02

**Done when**:

- [ ] O arquivo tem a contagem (`SELECT COUNT(*)`) e um `SELECT * FROM ataque_cibernetico LIMIT 10`
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `docs: confirma script de conferência por SQL`

---

### T15: Escrever o README

**What**: requisitos, subida do PostgreSQL via `compose.yaml` no GitHub Codespaces (ou PostgreSQL local), `app.csv.path`, execução da importação, `mvn test` e conferência com `conferencia.sql`
**Where**: `README.md`
**Depends on**: T14
**Reuses**: nada
**Requirement**: DOC-02

**Done when**:

- [ ] O README cobre os itens acima, cita `conferencia.sql`, `app.csv.path` e `mvn test`
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `docs: adiciona o README`

---

## Checks

**C1** - `mvn clean package` compila e passa em todos os testes (IMP-01, AC 1)
Proof: `mvn -B -q clean package`

**C2** - A entidade tem 27 atributos persistentes (25 colunas do CSV, `id` e `hash`) e `Payload Data`/`Device Information` em `TEXT` (IMP-02, AC 2)
Proof: `mvn -B -q test -Dtest=AtaqueCiberneticoTest#temUmAtributoPorColuna`

**C3** - `lidos` conta 10 registros no CSV de amostra, que tem 15 linhas físicas (IMP-03, AC 3)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#contaRegistrosSemCabecalho`

**C4** - Os campos tipados são convertidos ao seu tipo e as 25 colunas são mapeadas integralmente (IMP-04, AC 4)
Proof: `mvn -B -q test -Dtest=ConversorRegistroTest#convertePrimeiroRegistroDaAmostra`

**C5** - Formato inválido rejeita o registro, não grava e registra número do registro e motivo no log (IMP-05, AC 5)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#rejeitaFormatoInvalidoERegistraMotivo`

**C6** - Texto vazio é aceito (IMP-05, AC 6)
Proof: `mvn -B -q test -Dtest=ValidadorFormatoTest#aceitaTextoVazio`

**C7** - Número de colunas diferente de 25 rejeita o registro (IMP-05, AC 7)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#rejeitaNumeroDeColunasDiferente`

**C8** - Na primeira importação em tabela vazia, `COUNT(*)` é igual a `importados` (IMP-06, AC 8)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#primeiraImportacaoGravaUmaLinhaPorRegistro`

**C9** - Um registro rejeitado por validação não interrompe os seguintes (IMP-07, AC 9)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#continuaDepoisDaRejeicao`

**C10** - O log final traz `lidos`, `importados`, `duplicados` e `rejeitados` (IMP-07, AC 10)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#registraResumoFinal`

**C11** - A segunda importação de `amostra.csv` insere zero linhas e conta 10 `duplicados` (IMP-08, AC 11)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#segundaImportacaoNaoInsere`

**C12** - Duas linhas idênticas no mesmo CSV geram uma inserção e um `duplicado` (IMP-08, AC 12)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#linhasIdenticasNoMesmoCsv`

**C13** - Ao iniciar a aplicação, o CSV configurado é importado (IMP-09, AC 13)
Proof: `mvn -B -q test -Dtest=ImportacaoRunnerTest#importaAoIniciar`

**C14** - CSV inexistente gera log de erro e nada é gravado (IMP-09, AC 14)
Proof: `mvn -B -q test -Dtest=ImportacaoRunnerTest#arquivoInexistenteNaoGrava`

**C15** - Um teste integrado cobre a primeira execução, a rejeição e a segunda execução com zero inserções (DOC-01, AC 1)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#fluxoCompleto`

**C16** - O README cita `conferencia.sql`, `app.csv.path` e `mvn test`, e `conferencia.sql` existe (DOC-02, AC 2)
Proof: `grep -q "conferencia.sql" README.md && grep -q "app.csv.path" README.md && grep -q "mvn test" README.md && test -f conferencia.sql`

**C17** - Uma falha de persistência em um registro não interrompe a gravação dos próximos registros (IMP-07, AC 9)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#continuaDepoisDeFalhaDePersistencia`

---

## Handoff

**Settled mid-build:** spec aprovada em 2026-12-07 ("Aprovada spec"); tasks aprovadas em 2026-12-07 ("Aprovado. Use o pacote existente, matenha a classe principal e não use subagentes"); revisão documental pré-código concluída em 2026-12-07.
**Estado encontrado na revisão documental (não alterado nesta etapa):**
- Há rascunho de código não commitado em `src/main/java/...` com divergências em relação à spec: `AtaqueCibernetico` usa `packetRate` em vez de `malwareIndicators`, omite `attackType` e não marca `deviceInformation` como `TEXT`; `ConversorRegistro` pula a coluna 13; `ImportadorCsv` acopla-se a `ValidadorFormato` em vez de `ValidadorRegistro` e usa `@Transactional` único englobando o arquivo inteiro.
- Faltam `src/test/resources/amostra.csv` (T11), as classes/métodos de teste planejados em T4, T5, T8, T9, T10, T12, T13 e o conteúdo do `README.md` (T15).
- Dúvidas resolvidas pelo usuário em 2026-12-07: (1) alinhado ao `compose.yaml` (`cyberinsight`/`cyberinsight`) para execução no GitHub Codespaces; (2) rejeitar valores negativos em `Packet Length` e `Anomaly Scores`; (3) `"opção A"` — sem `@Transactional` único em `ImportadorCsv.importar`, garantindo continuidade por registro e teste dedicado (`C17`).
- Documentação fechada e pronta para orientar a próxima etapa de ajustes no código-fonte e criação dos testes faltantes.
**Dispatched:** none
**Walked:** none
