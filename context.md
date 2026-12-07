> **[ESPELHO LEGADO — NÃO EDITAR]**: O contexto canônico e atualizado da feature está em [`.specs/features/ataques-ciberneticos/context.md`](.specs/features/ataques-ciberneticos/context.md). Este arquivo foi preservado apenas por histórico.

# Ataques Cibernéticos Context

**Gathered:** 2026-12-06
**Spec:** `.specs/spec.md`
**Status:** Ready for spec approval

---

## Feature Boundary

Aplicação Java (Spring Boot) que importa `cybersecurity_attacks.csv` para o PostgreSQL, valida os registros e não duplica ao reexecutar (Projeto 1). A API REST e a aplicação web são do Projeto 2 e ficam fora.

---

## Implementation Decisions

### Escopo
- user: "a api fica pro próximo projeto mesmo o 1 só importa os dados". Substitui a escolha anterior "Importador + API REST".

### Duplicidade (item 09)
- user: "Hash das 25 colunas". Um hash dos 25 valores é a chave de unicidade; reimportar não insere de novo.

### Validação (item 05)
- user: "Só formato nos campos tipados". Textos podem ficar vazios.

### Relatório de erros (item 08)
- user: "Logs + retornos na API". Sem API, fica só o log.

### Agent's Discretion
Nenhuma área foi delegada com "você decide".

### Declined / Undiscussed Gray Areas → Assumptions
Disparo da importação, caminho do CSV, pacote, banco, testes com H2 e `conferencia.sql` estão na tabela de Assumptions do spec, para correção.

---

## Specific References

`.devtemp/Descricao_Projeto01.md`. Pedido do usuário: solução simples, sem requisitos nem funcionalidades além do enunciado.

---

## Deferred Ideas

API REST, CRUD com exclusão lógica, filtros, paginação, estatísticas, Spring Security, relatórios assíncronos, i18n, página web e OpenAPI: pertencem ao Projeto 2 (`.devtemp/Descricao_Projeto02.md`).