# Ataques Cibernéticos verification

**Verdict**: FAIL
**Proofs**: `proofs.md` generated at `f1416b2` (dirty working tree)
**Verifier**: self-verified (degraded - no sub-agent; atualizado após revisão documental pré-código)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `mvn -B -q clean package` | no - o comando sem `-o -Daether.syncContext.named.factory=noop` falha no sandbox por lock em `.m2`; além disso faltam testes e `amostra.csv` |
| C2 | `AtaqueCiberneticoTest#temUmAtributoPorColuna` | no - classe de teste não existe; entidade atual diverge da spec (`packetRate` em vez de `malwareIndicators`, falta `attackType`, falta `TEXT` em `deviceInformation`) |
| C3 | `ImportadorCsvTest#contaRegistrosSemCabecalho` | no - método de teste não existe |
| C4 | `ConversorRegistroTest#convertePrimeiroRegistroDaAmostra` | no - classe de teste não existe; `ConversorRegistro` atual pula a coluna 13 (`Attack Type`) e mapeia coluna 10 em `packetRate` |
| C5-C12 | métodos em `ImportadorCsvTest` e `ValidadorFormatoTest` | no - testes planejados não existem (atualmente há apenas 3 testes distintos em `ImportadorCsvTest`) |
| C13-C14 | `ImportacaoRunnerTest` | no - classe de teste não existe |
| C15 | `ImportadorCsvTest#fluxoCompleto` | no - método de teste não existe |
| C16 | `grep` em `README.md` e `test -f conferencia.sql` | no - `conferencia.sql` existe, mas `README.md` ainda não contém `conferencia.sql`, `app.csv.path` e `mvn test` |
| C17 | `ImportadorCsvTest#continuaDepoisDeFalhaDePersistencia` | no - método de teste não existe; `ImportadorCsv` usa `@Transactional` único englobando o arquivo todo |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Testes planejados em `tasks.md` estão ausentes | `src/test/java` contém apenas `CyberinsightDataEngineApplicationTests` (1 teste) e `ImportadorCsvTest` (3 testes) | Criar os testes planejados em T4, T5, T8, T9, T10, T12, T13 e `amostra.csv` (T11) na etapa de execução | |
| Código-rascunho atual em `src/main/java` diverge do schema de 25 colunas | `AtaqueCibernetico.java` tem `packetRate` no lugar de `malwareIndicators`, omite `attackType` e não define `TEXT` em `deviceInformation`; `ConversorRegistro.java` pula `r.get(13)` | Corrigir `AtaqueCibernetico` e `ConversorRegistro` na etapa de execução após aprovação das dúvidas abertas | |
| Transação única em `ImportadorCsv.importar` impede continuidade em falha de persistência | `ImportadorCsv.java` marca `importar` com `@Transactional` único | Remover `@Transactional` de bloco único (ou isolar por registro) e testar em `C17` | |
| `README.md` não cumpre `DOC-02` | `README.md` atual possui apenas título e uma linha de resumo | Completar `README.md` em T15 com pré-requisitos, banco, `app.csv.path`, `mvn test` e `conferencia.sql` | |
| Execução do Maven no sandbox falha sem flags offline/lock | `proofs.md` registra `FileLockNamedLockFactory` em `~/.m2/repository/.locks` | Documentado em `tasks.md`: usar `-o -Daether.syncContext.named.factory=noop` no sandbox ou rodar fora do sandbox antes do fechamento | |
| Revisão independente ainda pendente | `verification.md` atual precede a etapa de implementação/correção de código | Executar `check_proofs.py` e Verifier independente ao final da etapa de código | |
