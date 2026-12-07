# cyberinsight-data-engine

Aplicação Java 25 com Spring Boot (`4.2.0`) que importa registros do arquivo `cybersecurity_attacks.csv` (25 colunas) para o PostgreSQL, valida os campos tipados, registra rejeições em log sem interromper o processamento e evita duplicidades em reexecuções por meio de hash SHA-256.

## Arquitetura e Principais Funcionalidades

Os componentes da aplicação ficam no pacote `com.ulix11.cyberinsight_data_engine`:

- **`CyberinsightDataEngineApplication`**: ponto de entrada `@SpringBootApplication`.
- **`ImportacaoRunner`**: `CommandLineRunner` executado na inicialização da aplicação. Lê o caminho configurado em `app.csv.path`; se o arquivo não existir, registra erro em log e não persiste registros.
- **`ImportadorCsv`**: lê o CSV com Apache Commons CSV (`CSVFormat.DEFAULT` com cabeçalho ignorado na contagem), contabiliza `lidos`, delega a validação a `ValidadorRegistro` e a conversão a `ConversorRegistro`, verifica duplicidade por `existsByHash` e persiste cada registro válido isoladamente (sem envolver o arquivo inteiro em uma única transação `@Transactional`, permitindo continuar mesmo após falha de persistência em um registro). Ao final, registra em log e retorna `Resultado(lidos, importados, duplicados, rejeitados)`.
- **`ValidadorRegistro` / `ValidadorFormato` / `RegistroInvalidoException`**: valida o total de 25 colunas e os 7 campos tipados obrigatórios (`Timestamp` no formato `yyyy-MM-dd HH:mm:ss`, `Source IP Address` e `Destination IP Address` como IPv4 `0..255`, `Source Port` e `Destination Port` `0..65535`, `Packet Length` inteiro `>= 0` e `Anomaly Scores` decimal finito `>= 0`). Os outros 18 campos são texto e aceitam valor vazio.
- **`HashRegistro`**: calcula o hash SHA-256 em hexadecimal dos valores da linha separados por `\u001f`, evitando colisões de concatenação.
- **`ConversorRegistro`**: converte um `CSVRecord` válido em `AtaqueCibernetico` mapeando todas as 25 colunas e preenchendo o `hash`.
- **`AtaqueCibernetico` e `AtaqueCiberneticoRepository`**: entidade JPA mapeada para a tabela `ataque_cibernetico` (27 atributos persistentes: `id`, `hash` único e as 25 colunas do CSV, com `payloadData` e `deviceInformation` em `TEXT`) e repositório `JpaRepository` com `existsByHash(String)`.

## Pré-requisitos

- Java 25 (testado com OpenJDK `25.0.5.0.2`)
- Maven 3.9+ (ou o wrapper `./mvnw` incluído no repositório; testado com Maven `3.10.0`)
- Docker / Docker Compose (para subir o PostgreSQL via `compose.yaml` no GitHub Codespaces) ou uma instância local do PostgreSQL 16+

## Preparar o banco de dados PostgreSQL

### Opção 1: GitHub Codespaces / Docker Compose (`compose.yaml`)

O arquivo `compose.yaml` define o serviço PostgreSQL com as credenciais padrão esperadas pela aplicação:

- **Banco:** `cyberinsight`
- **Usuário:** `cyberinsight`
- **Senha:** `cyberinsight`
- **Porta:** `5432`

Para iniciar o banco em segundo plano:

```bash
docker compose up -d
```

> A dependência opcional `spring-boot-docker-compose` está configurada em `pom.xml` para integrar a execução local com `compose.yaml`.

### Opção 2: PostgreSQL local (sem Docker)

Crie o usuário e o banco no PostgreSQL:

```sql
CREATE USER cyberinsight WITH PASSWORD 'cyberinsight';
CREATE DATABASE cyberinsight OWNER cyberinsight;
```

Caso utilize outra URL, usuário ou senha, sobrescreva com `DB_URL`, `DB_USER` e `DB_PASSWORD` (definidos em `src/main/resources/application.properties`):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/cyberinsight
export DB_USER=cyberinsight
export DB_PASSWORD=cyberinsight
```

A tabela `ataque_cibernetico` é criada/atualizada automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

## Configurar o caminho do CSV (`app.csv.path`)

Por padrão, `src/main/resources/application.properties` define:

```properties
app.csv.path=${APP_CSV_PATH:dados/cybersecurity_attacks.csv}
```

Posicione o arquivo `cybersecurity_attacks.csv` em `dados/cybersecurity_attacks.csv` na raiz do projeto ou informe outro caminho por variável de ambiente ou argumento de execução:

```bash
export APP_CSV_PATH=/caminho/para/cybersecurity_attacks.csv
```

ou:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.csv.path=/caminho/para/cybersecurity_attacks.csv"
```

## Executar a importação e conferir por SQL (`conferencia.sql`)

Com o PostgreSQL em execução e `app.csv.path` apontando para um CSV válido:

```bash
mvn spring-boot:run
```

Para conferir a quantidade total e uma amostra das 10 primeiras linhas gravadas usando `conferencia.sql`:

```bash
docker compose exec -T postgres psql -U cyberinsight -d cyberinsight -f conferencia.sql
```

Ou com `psql` local:

```bash
psql -h localhost -U cyberinsight -d cyberinsight -f conferencia.sql
```

---

## Testes e Evidências de Execução

Os testes automatizados utilizam JUnit 5, Spring Boot Test e banco H2 em memória (`src/test/resources/application.properties`: `jdbc:h2:mem:ataques;DB_CLOSE_DELAY=-1`, `ddl-auto=create-drop`), utilizando o arquivo de amostra `src/test/resources/amostra.csv` (25 colunas, 10 registros em 15 linhas físicas de dados por conta de quebras de linha em `Payload Data`).

### Como repetir os testes

- Suíte completa:
  ```bash
  mvn test
  ```
- Empacotamento com execução dos testes:
  ```bash
  mvn clean package
  ```
- Execução isolada por classe de teste (útil devido à limitação documentada abaixo):
  ```bash
  mvn -B test -Dtest=AtaqueCiberneticoTest
  mvn -B test -Dtest=AtaqueCiberneticoRepositoryTest
  mvn -B test -Dtest=ValidadorFormatoTest,HashRegistroTest,ConversorRegistroTest
  mvn -B test -Dtest=ImportadorCsvTest
  mvn -B test -Dtest=ImportacaoRunnerTest
  mvn -B test -Dtest=CyberinsightDataEngineApplicationTests
  ```

### Resumo das execuções reais observadas (2026-12-07)

| Execução / Suíte | Comando utilizado | Resultado | Contagem observada |
| --- | --- | --- | --- |
| Entidade JPA (`AtaqueCiberneticoTest`) | `mvn -B test -Dtest=AtaqueCiberneticoTest` | **Aprovado** | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` |
| Repositório (`AtaqueCiberneticoRepositoryTest`) | `mvn -B test -Dtest=AtaqueCiberneticoRepositoryTest` | **Aprovado** | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| Regras unitárias (`ValidadorFormatoTest`, `HashRegistroTest`, `ConversorRegistroTest`) | `mvn -B test -Dtest=ValidadorFormatoTest,HashRegistroTest,ConversorRegistroTest` | **Aprovado** | `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0` (12 + 3 + 2) |
| Importador (`ImportadorCsvTest`) | `mvn -B test -Dtest=ImportadorCsvTest` | **Aprovado** | `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0` |
| Runner de partida (`ImportacaoRunnerTest`) | `mvn -B test -Dtest=ImportacaoRunnerTest` | **Aprovado** | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` |
| Carga do contexto (`CyberinsightDataEngineApplicationTests`) | `mvn -B test -Dtest=CyberinsightDataEngineApplicationTests` | **Aprovado** | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| Suíte completa em processo único | `mvn -B test` | **Falho (parcial)** | `Tests run: 34, Failures: 0, Errors: 14, Skipped: 0` (20 aprovados, 14 erros) |
| Empacotamento completo | `mvn -B clean package` | **Falho (parcial)** | `Tests run: 34, Failures: 0, Errors: 14, Skipped: 0` |
| Importação real no PostgreSQL (`mvn spring-boot:run` + `conferencia.sql`) | — | **Não executado** | Sem contêiner PostgreSQL ativo e sem `dados/cybersecurity_attacks.csv` no ambiente |

### Cenários validados e evidências dos testes aprovados (execuções isoladas)

1. **Modelo e persistência (`AtaqueCiberneticoTest` — 2/2 aprovados)**
   - **Esperado:** 27 atributos persistentes no metamodelo JPA (`id`, `hash` e 25 colunas do CSV), `payloadData` e `deviceInformation` anotados com `TEXT`, e gravação/leitura sem truncamento acima de 255 caracteres.
   - **Observado:** ambos os testes passaram (`Total time: 13.035 s`).

2. **Consulta por hash (`AtaqueCiberneticoRepositoryTest` — 1/1 aprovado)**
   - **Esperado:** `existsByHash` retorna `true` para hash salvo e `false` para outro hash.
   - **Observado:** aprovado (`Total time: 13.030 s`).

3. **Validação, hash e conversão (`ValidadorFormatoTest`, `HashRegistroTest`, `ConversorRegistroTest` — 17/17 aprovados)**
   - **`ValidadorFormatoTest` (12 testes):** validou registro completo (incluindo limites `0` e `65535`), rejeitou `Timestamp` inválido e data inexistente (`2023-02-30`), IPv4 inválido (`256.0.0.1`, `10.0.1`), portas `-1` e `65536`, `Packet Length` não numérico e negativo (`-1`), `Anomaly Scores` não numérico, negativo (`-0.1`) e não finito (`NaN`, `Infinity`, `-Infinity`), qualquer campo tipado vazio e número de colunas diferente de 25 (`24` e `26`), além de aceitar os 18 campos de texto vazios (`aceitaTextoVazio`).
   - **`HashRegistroTest` (3 testes):** confirmou SHA-256 de 64 caracteres determinístico para linhas iguais, alteração ao mudar coluna e distinção entre `("ab","c")` e `("a","bc")`.
   - **`ConversorRegistroTest` (2 testes):** validou conversão dos 7 campos tipados e cópia literal dos 18 campos de texto do primeiro registro de `amostra.csv` e de registro com quebra de linha.

4. **Importação e idempotência (`ImportadorCsvTest` — 11/11 aprovados)**
   - **Cenários validados:** contagem `lidos=10` em `amostra.csv` (com quebras de linha dentro de aspas), primeira importação com `COUNT(*) == importados`, rejeição de formato inválido e número de colunas diferente (3 e 26 colunas), continuidade após rejeição de validação, continuidade após falha de persistência no banco (`Protocol` com 300 caracteres excedendo `VARCHAR(255)`), log do resumo final, segunda execução de `amostra.csv` com `importados=0` e `duplicados=10`, duas linhas idênticas no mesmo CSV (`importados=1, duplicados=1`), CSV somente com cabeçalho (`lidos=0`) e `fluxoCompleto`.
   - **Trechos reais da saída observada:**
     ```text
     WARN ... c.u.c.ImportadorCsv : Registro 2 rejeitado: could not execute statement [Value too long for column "PROTOCOL CHARACTER VARYING(255)" ...]
     INFO ... c.u.c.ImportadorCsv : Resumo da importação: lidos=3, importados=2, duplicados=0, rejeitados=1
     WARN ... c.u.c.ImportadorCsv : Registro 1 rejeitado: número de colunas esperado 25, encontrado 3
     WARN ... c.u.c.ImportadorCsv : Registro 2 rejeitado: número de colunas esperado 25, encontrado 26
     INFO ... c.u.c.ImportadorCsv : Resumo da importação: lidos=2, importados=0, duplicados=0, rejeitados=2
     INFO ... c.u.c.ImportadorCsv : Resumo da importação: lidos=10, importados=10, duplicados=0, rejeitados=0
     INFO ... c.u.c.ImportadorCsv : Resumo da importação: lidos=10, importados=0, duplicados=10, rejeitados=0
     WARN ... c.u.c.ImportadorCsv : Registro 3 rejeitado: Source IP Address inválido
     INFO ... c.u.c.ImportadorCsv : Resumo da importação: lidos=3, importados=1, duplicados=1, rejeitados=1
     [INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.881 s -- in com.ulix11.cyberinsight_data_engine.ImportadorCsvTest
     ```

5. **Execução na inicialização (`ImportacaoRunnerTest` — 2/2 aprovados)**
   - **Cenários validados:** `importaAoIniciar` (importou os 10 registros de `src/test/resources/amostra.csv` na subida da aplicação) e `arquivoInexistenteNaoGrava` (manteve tabela vazia e registrou erro em log).
   - **Trechos reais da saída observada:**
     ```text
     ERROR ... c.u.c.ImportacaoRunner : Arquivo CSV não encontrado: dados/arquivo-inexistente.csv
     INFO  ... c.u.c.ImportadorCsv    : Resumo da importação: lidos=10, importados=10, duplicados=0, rejeitados=0
     [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.510 s -- in com.ulix11.cyberinsight_data_engine.ImportacaoRunnerTest
     ```

### Falhas observadas na execução conjunta (`mvn -B test` / `mvn -B clean package`)

Ao rodar toda a suíte no mesmo processo Maven (`mvn -B test`), **20 testes passaram** (`CyberinsightDataEngineApplicationTests`: 1, `ImportacaoRunnerTest`: 2, `ConversorRegistroTest`: 2, `HashRegistroTest`: 3, `ValidadorFormatoTest`: 12) e **14 testes falharam com erro** (`AtaqueCiberneticoRepositoryTest`: 1, `ImportadorCsvTest`: 11, `AtaqueCiberneticoTest`: 2):

- **Erro observado:**
  ```text
  org.springframework.dao.InvalidDataAccessResourceUsageException:
  Could not prepare statement [Table "ATAQUE_CIBERNETICO" not found (this database is empty); SQL statement:
  select ac1_0.id, ... from ataque_cibernetico ac1_0 [42104-252]]
  ```
- **Causa identificada nos logs:** os testes de `ImportacaoRunnerTest` iniciam contextos próprios via `SpringApplicationBuilder`, os quais acabam usando a mesma URL `jdbc:h2:mem:ataques` definida em `src/test/resources/application.properties` com `spring.jpa.hibernate.ddl-auto=create-drop`. Ao encerrar cada subcontexto (`Closing JPA EntityManagerFactory`), o Hibernate remove a tabela `ATAQUE_CIBERNETICO` do banco H2 em memória compartilhado pelo contexto cacheado de `@SpringBootTest`, quebrando os testes de persistência executados na sequência (`AtaqueCiberneticoRepositoryTest`, `ImportadorCsvTest` e `AtaqueCiberneticoTest`).
- **Observação de compilação:** o compilador reportou aviso de uso de API depreciada do Apache Commons CSV (`1.14.1`) em `ImportadorCsv.java` e `ConversorRegistroTest.java` (`CSVFormat.Builder.build()`).

### Testes não executados e limitações do ambiente

- **Fluxo completo com PostgreSQL real e `conferencia.sql`:** não executado neste ambiente. O comando `docker compose ps` não retornou nenhum serviço PostgreSQL em execução e o diretório `dados/cybersecurity_attacks.csv` não existe no workspace atual. Para validar manualmente em ambiente com Docker ou PostgreSQL local, suba o banco (`docker compose up -d`), garanta o arquivo em `dados/cybersecurity_attacks.csv` (ou ajuste `app.csv.path`), execute `mvn spring-boot:run` duas vezes para comprovar `importados=0` na segunda execução e rode `conferencia.sql`.
