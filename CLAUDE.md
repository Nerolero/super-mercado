# CLAUDE.md

Course project (CESAR School, prof. Saulo Araujo). Goal: pass the grading criteria in `docs/claude/requirements.md`.
The professor's style (from his lessons) is the spec. When in doubt, follow the lesson, not general best practice.

## Repository state (Nerolero/super-mercado, checked 2026-12-08)
- No Maven project yet. Existing: `docs/` (group docs), `modelagem/lotetag.cml` (aligned with `dominio.md`), `src/test/resources/features/*.feature` (`# language: pt`), `prototipo/prototipo-lotes.html` (single-page prototype, old model).
- **`docs/dominio.md` is the single source of truth for the domain** (vision, subdomains, context map, ubiquitous language, official features, open issues P1–P11). Cleanup done 2026-12-08 (decisoes D33). Still describing the OLD LoteTag model: obsolete-marked `lotes.feature`, `produtos.feature`, `docs/mapa-historias.*`, `prototipo/`; William's/Tomás's `.feature` until they rewrite them; struck rows of `docs/decisoes.md`. Never copy from them without checking `docs/dominio.md`.
- Professor's reference implementation: https://github.com/profsauloaraujo/sgb-2025-01 (see `docs/claude/architecture.md`).
- `docs/decisoes.md` is the group's official decision log; `docs/claude/decisions.md` is the agent's. When a decision is answered, add a line to BOTH.
- `ia/`: save AI interaction logs there with the date in the name (course requirement).

## Read on demand (do NOT load everything)
| When you are... | Read first |
|---|---|
| Starting any task | `docs/claude/decisions.md` (answered + open decisions) |
| Needing domain terms, contexts, features, who owns what | `docs/dominio.md` (§8 = distribution). Ask which person the user is if CLAUDE.local.md doesn't say; see docs/dominio.md §8 |
| Planning modules/packages/layers | `docs/claude/architecture.md` |
| Writing CML, entities, VOs, aggregates | `docs/claude/lessons/L3-ddd-tactical.md` |
| Writing tests (JUnit, Cucumber, mocks) | `docs/claude/lessons/L4-tdd-bdd.md` |
| Coding domain classes, services, repositories, BDD steps | `docs/claude/lessons/L5-ddd-operational.md` |
| Checking if a deliverable is done | `docs/claude/requirements.md` |

## Workflow per feature (one feature per session; `/clear` between features)
1. **Model**: update `model/*.cml` (Context Mapper) with aggregates, invariants (`// INV-<AGG>-<n>`), rejection messages, events.
2. **Specify**: write the `.feature` (Gherkin) from concrete examples; run `mvn test`, confirm RED.
3. **Code domain**: skeleton → minimal code until GREEN → refactor while GREEN.
4. **Wire outer layers**: application service → JPA persistence → web screen (see `docs/claude/architecture.md`).
5. **Verify**: `mvn test` green; tick the feature in `docs/claude/requirements.md`; note which design pattern it uses.

## Hard rules
- Never run `git commit`, `git push` or change branches: the user reviews and commits in GitHub Desktop. Windows machine: use `mvnw.cmd` (Maven Wrapper); no Docker.
- Dependencies point inward: presentation/infrastructure → application → domain. The domain module has NO Spring, JPA or web imports.
- Code mirrors the CML and vice versa. Same names (Portuguese domain terms).
- VOs immutable and validated; entities validated (constructor, state, parameters); `org.apache.commons.lang3.Validate`.
- Aggregates reference each other only by ID VO. No bidirectional associations.
- Never invent domain rules, numbers or expected test values: ask the user.
- Never edit a test to make it pass.

## Decision protocol
If a rule in the lessons allows more than one path, or a lesson contradicts another, or `docs/claude/decisions.md` lists an OPEN decision that the task touches:
STOP, ask the user with the options and their impact, then record the answer in `docs/claude/decisions.md`. Do not choose silently.

## Token economy
- Prefer reading one file region over whole files. Do not re-read files you just wrote.
- Use Plan mode for anything touching more than one module; implement after the plan is approved.
- Keep answers short; no recaps of what you just did.
- Commands (Maven Wrapper): `mvnw.cmd -q test`, `mvnw.cmd -q -pl <module> test`, `mvnw.cmd -q -Dtest=<Class> test`.
