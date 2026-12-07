> **[ESPELHO LEGADO — NÃO EDITAR]**: O plano de tarefas e checks canônico e atualizado está em [`.specs/features/ataques-ciberneticos/tasks.md`](features/ataques-ciberneticos/tasks.md). Este arquivo foi preservado apenas por histórico.

# Ataques Cibernéticos Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - sem decisões de arquitetura; o desenho segue as tarefas abaixo (pacote `com.ulix11.cyberinsight_data_engine:`)
**Status**: Approved
**Approved**: 2026-12-07 - user: "Aprovado. Use o pacote existente, matenha a classe principal e não use subagentes"
**Build**: `mvn -B -q clean package`

---

## Test Coverage Matrix

> Generated from the spec and the enunciado - confirm before Execute. Guidelines found: none (projeto novo, sem repositório, sem testes) - strong defaults applied; runner JUnit 5 via `mvn`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Validação e conversão (`ValidadorFormato`, `ConversorRegistro`, `HashRegistro`) | unit | Todos os ramos; 1:1 com os critérios IMP-04, IMP-05 e IMP-08 | `src/test/java/com/ulix11/cyberinsight_data_engine/*Test.java` | `mvn -B -q test -Dtest=<Classe>` |
| Importação (`ImportadorCsv`) | integration | Primeira execução, linha inválida, colunas a mais ou a menos, reexecução e duplicata no mesmo CSV, com H2 em memória | `src/test/java/com/ulix11/cyberinsight_data_engine/ImportadorCsvTest.java` | `mvn -B -q test -Dtest=ImportadorCsvTest` |
| Disparo na partida (`ImportacaoRunner`) | integration | CSV existente e CSV ausente | `src/test/java/com/ulix11/cyberinsight_data_engine/ImportacaoRunnerTest.java` | `mvn -B -q test -Dtest=ImportacaoRunnerTest` |
| Entidade e repositório | integration | Mapeamento das 25 colunas e consulta por hash | `src/test/java/com/ulix11/cyberinsight_data_engine/AtaqueCibernetico*Test.java` | `mvn -B -q test -Dtest=AtaqueCibernetico*Test` |
| Exceção, interface, record, config, pom, SQL, README | none | - (build gate only) | - | build gate only |

## Gate Check Commands

> Generated from the spec - confirm before Execute. O ambiente atual não tem Maven nem Java 25: os gates rodam na sua máquina.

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

### T1: Criar o pom.xml

**What**: `pom.xml` com Java 25, Spring Boot (versão estável mais recente, conferida em start.spring.io), Spring Data JPA, driver PostgreSQL, Apache Commons CSV, H2 e starter de testes
**Where**: `pom.xml`
**Depends on**: None
**Reuses**: nada
**Requirement**: IMP-01

**Done when**:

- [ ] `java.version` é 25 e a versão do Spring Boot foi conferida
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `build: cria o projeto Maven com Spring Boot`

---

### T2: Criar a classe principal

**What**: manter a classe existente `@SpringBootApplication` como ponto de entrada
**Where**: `src/main/java/com/ulix11/cyberinsight_data_engine/CyberinsightDataEngineApplication.java`
**Depends on**: T1
**Reuses**: nada
**Requirement**: IMP-01

**Done when**:

- [ ] A aplicação compila
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: adiciona a classe principal`

---

### T3: Configurar banco e caminho do CSV

**What**: `application.properties` com PostgreSQL (`ataques`), `ddl-auto=update` e `app.csv.path=dados/cybersecurity_attacks.csv`
**Where**: `src/main/resources/application.properties`
**Depends on**: T2
**Reuses**: nada
**Requirement**: IMP-06, IMP-09

**Done when**:

- [ ] As três propriedades existem, com usuário e senha do PostgreSQL local explicados no README (T15)
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: configura PostgreSQL e caminho do CSV`

---

### T4: Modelar AtaqueCibernetico

**What**: entidade JPA com `id`, `hash` único e um campo por coluna do CSV; `Payload Data` e `Device Information` como `TEXT`
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/AtaqueCibernetico.java`
**Depends on**: T3
**Reuses**: nada
**Requirement**: IMP-02, IMP-06

**Done when**:

- [ ] Timestamp é `LocalDateTime`, portas e Packet Length são `Integer`, Anomaly Scores é `Double`, IPs e demais são `String`
- [ ] Teste `AtaqueCiberneticoTest` (H2) confirma 27 atributos persistentes (25 colunas, `id`, `hash`) e grava e lê um registro
- [ ] Gate check passes: `mvn -B -q test -Dtest=AtaqueCiberneticoTest`
- [ ] Test count: 2 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: modela a entidade AtaqueCibernetico`

---

### T5: Criar o repositório

**What**: `JpaRepository` com `existsByHash(String)`
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/AtaqueCiberneticoRepository.java`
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
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/RegistroInvalidoException.java`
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
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/ValidadorRegistro.java`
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

**What**: valida os campos tipados (timestamp `yyyy-MM-dd HH:mm:ss`, IPv4, portas de 0 a 65535, Packet Length inteiro, Anomaly Scores decimal) e o número de colunas; texto vazio passa, campo tipado vazio é rejeitado
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/ValidadorFormato.java`
**Depends on**: T7
**Reuses**: T7
**Requirement**: IMP-05

**Done when**:

- [ ] Teste `ValidadorFormatoTest` cobre: registro válido; timestamp, IP, porta (-1 e 65536), tamanho e score inválidos; campo tipado vazio; texto vazio aceito; colunas a mais e a menos
- [ ] Gate check passes: `mvn -B -q test -Dtest=ValidadorFormatoTest`
- [ ] Test count: 8 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: valida o formato dos campos tipados`

---

### T9: Implementar ConversorRegistro

**What**: converte um `CSVRecord` válido em `AtaqueCibernetico` já com o hash
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/ConversorRegistro.java`
**Depends on**: T8
**Reuses**: T4
**Requirement**: IMP-04

**Done when**:

- [ ] Teste `ConversorRegistroTest` confirma cada campo tipado convertido ao seu tipo e os campos de texto copiados sem alteração
- [ ] Gate check passes: `mvn -B -q test -Dtest=ConversorRegistroTest`
- [ ] Test count: 2 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: converte registros do CSV em AtaqueCibernetico`

---

### T10: Implementar HashRegistro

**What**: SHA-256 dos 25 valores da linha, com separador entre os valores, em hexadecimal
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/HashRegistro.java`
**Depends on**: T9
**Reuses**: nada
**Requirement**: IMP-08

**Done when**:

- [ ] Teste `HashRegistroTest` confirma: mesma linha dá o mesmo hash; mudar um valor muda o hash; `("ab","c")` e `("a","bc")` dão hashes diferentes
- [ ] `ConversorRegistro` passa a usar `HashRegistro`
- [ ] Gate check passes: `mvn -B -q test -Dtest=HashRegistroTest`
- [ ] Test count: 3 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: calcula o hash SHA-256 do registro`

---

### T11: Criar o CSV de teste

**What**: `amostra.csv` com os 10 registros do arquivo `encurtado-cybersecurity_attacks.csv` enviado
**Where**: `src/test/resources/amostra.csv`
**Depends on**: T10
**Reuses**: arquivo enviado pelo usuário
**Requirement**: IMP-03

**Done when**:

- [ ] O arquivo tem 25 colunas e 10 registros (15 linhas físicas, por causa das quebras de linha no Payload)
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `test: adiciona o CSV de amostra`

---

### T12: Implementar ImportadorCsv

**What**: lê o CSV com Commons CSV, valida, converte, ignora hash já existente e devolve `Resultado(lidos, importados, duplicados, rejeitados)`; registra no log o número do registro e o motivo de cada rejeição, e o resumo final; erro ao gravar não interrompe
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/ImportadorCsv.java`
**Depends on**: T11
**Reuses**: T5, T7, T8, T9
**Requirement**: IMP-03, IMP-05, IMP-06, IMP-07, IMP-08

**Done when**:

- [ ] `ImportadorCsvTest` (H2, CSVs temporários) cobre: `lidos` sem cabeçalho e com quebra de linha no campo; primeira importação com `COUNT(*)` igual a `importados`; linha inválida rejeitada com o log; linha com colunas a mais ou a menos rejeitada; importação continua após rejeição; resumo no log; segunda importação com zero inserções; duas linhas idênticas no mesmo CSV; fluxo completo (primeira, rejeição, segunda)
- [ ] Gate check passes: `mvn -B -q test -Dtest=ImportadorCsvTest`
- [ ] Test count: 9 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: importa o CSV para o banco sem duplicar`

---

### T13: Implementar ImportacaoRunner

**What**: `CommandLineRunner` que importa o arquivo de `app.csv.path` ao iniciar; arquivo ausente gera log de erro e nada é gravado
**Where**: `src/main/java/com/ulix11/cyberinsight-data-engine/ImportacaoRunner.java`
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

### T14: Criar conferencia.sql

**What**: `SELECT COUNT(*)` e amostra de linhas da tabela `ataque_cibernetico`
**Where**: `conferencia.sql`
**Depends on**: T13
**Reuses**: nada
**Requirement**: DOC-02

**Done when**:

- [ ] O arquivo tem a contagem e um `SELECT ... LIMIT 10`
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `docs: adiciona a conferência por SQL`

---

### T15: Escrever o README

**What**: requisitos, criação do banco, `app.csv.path`, execução da importação e conferência com `conferencia.sql`
**Where**: `README.md`
**Depends on**: T14
**Reuses**: nada
**Requirement**: DOC-02

**Done when**:

- [ ] O README cobre os cinco itens acima e cita `mvn test`
- [ ] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `docs: adiciona o README`

---

## Checks

**C1** - `mvn clean package` compila e passa em todos os testes (IMP-01, AC 1)
Proof: `mvn -B -q clean package`

**C2** - A entidade tem 27 atributos persistentes: 25 colunas, `id` e `hash` (IMP-02, AC 2)
Proof: `mvn -B -q test -Dtest=AtaqueCiberneticoTest#temUmAtributoPorColuna`

**C3** - `lidos` conta 10 registros no CSV de amostra, que tem 15 linhas (IMP-03, AC 3)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#contaRegistrosSemCabecalho`

**C4** - Os campos tipados são convertidos ao seu tipo (IMP-04, AC 4)
Proof: `mvn -B -q test -Dtest=ConversorRegistroTest#convertePrimeiroRegistroDaAmostra`

**C5** - Formato inválido rejeita a linha, não grava e registra número e motivo (IMP-05, AC 5)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#rejeitaFormatoInvalidoERegistraMotivo`

**C6** - Texto vazio é aceito (IMP-05, AC 6)
Proof: `mvn -B -q test -Dtest=ValidadorFormatoTest#aceitaTextoVazio`

**C7** - Número de colunas diferente do cabeçalho rejeita a linha (IMP-05, AC 7)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#rejeitaNumeroDeColunasDiferente`

**C8** - Na primeira importação em tabela vazia, `COUNT(*)` é igual a `importados` (IMP-06, AC 8)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#primeiraImportacaoGravaUmaLinhaPorRegistro`

**C9** - Uma linha rejeitada não interrompe as seguintes (IMP-07, AC 9)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#continuaDepoisDaRejeicao`

**C10** - O log final traz `lidos`, `importados`, `duplicados` e `rejeitados` (IMP-07, AC 10)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#registraResumoFinal`

**C11** - A segunda importação do mesmo CSV insere zero linhas e conta 10 `duplicados` (IMP-08, AC 11)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#segundaImportacaoNaoInsere`

**C12** - Duas linhas idênticas no mesmo CSV geram uma inserção e um `duplicado` (IMP-08, AC 12)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#linhasIdenticasNoMesmoCsv`

**C13** - Ao iniciar a aplicação, o CSV configurado é importado (IMP-09, AC 13)
Proof: `mvn -B -q test -Dtest=ImportacaoRunnerTest#importaAoIniciar`

**C14** - CSV inexistente gera log de erro e nada é gravado (IMP-09, AC 14)
Proof: `mvn -B -q test -Dtest=ImportacaoRunnerTest#arquivoInexistenteNaoGrava`

**C15** - Um só teste cobre a primeira execução, a rejeição e a segunda execução com zero inserções (DOC-01, AC 1)
Proof: `mvn -B -q test -Dtest=ImportadorCsvTest#fluxoCompleto`

**C16** - O README cita `conferencia.sql`, `app.csv.path` e `mvn test`, e o `conferencia.sql` existe (DOC-02, AC 2)
Proof: `grep -q "conferencia.sql" README.md && grep -q "app.csv.path" README.md && grep -q "mvn test" README.md && test -f conferencia.sql`

---

## Handoff

**Settled mid-build:** spec aprovada em 2026-12-07 ("Aprovada spec"); CSV de amostra conferido (25 colunas, 10 registros, IPv4, timestamp `yyyy-MM-dd HH:mm:ss`)
**Dispatched:** none
**Walked:** none
