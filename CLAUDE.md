# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

`certini-lab` is a Spring Boot 3.4.5 / Java 17 REST backend for a livestock farm ("Agricola Certini"). It manages animal
stock lots, suppliers, clients, orders (sales), and generates official PDF documents (Modello 4 transport form,
vaccination card). The frontend is a separate Angular app served from `http://localhost:4200` (see CORS config). All
comments and domain terms are in Italian.

## Commands

There is **no** Maven wrapper (`mvnw`); use a locally installed `mvn`.

```bash
mvn clean install                 # full build (compiles + runs tests)
mvn spring-boot:run               # run the app (listens on /api/v1, port 8080)
mvn test                          # run all tests
mvn -Dtest=ClassName test         # run a single test class
mvn -Dtest=ClassName#method test  # run a single test method
```

The base path for every endpoint is `/api/v1` (`server.servlet.context-path`), e.g. `GET /api/v1/lotti/dashboard`.

## Runtime dependencies

- **MySQL** on `localhost:3306`, schema `certini`, user/pass `root`/`root` (see `application.yml`). Every entity
  hardcodes `schema = "certini"` in `@Table`.
- **Hibernate `ddl-auto: none`** — the schema is *not* managed by JPA. Tables must exist beforehand; there are no
  migration scripts (Flyway/Liquibase) in the repo. Entity/column changes require manually altering the DB.
- **Azure Blob Storage** is fully commented out (`AzureStorageConfig`, upload/download in `DocumentoService`,
  `azure.storage.*` in `application.yml`). PDFs are currently generated and returned in the HTTP response only, never
  persisted to blob storage. `spring.application.debug: true` was the flag that gated Azure uploads.

## Architecture

Three-layer package structure under `com.agricolacertini`:

- **`application`** — web/API layer. `rest/*RestController` (thin, delegate to services), `model/api/**` (
  request/response DTOs, grouped by domain: `ordini`, `clienti`, `lotti`, `suppliers`, `animali`, `locali`),
  `model/domain/**` (internal DTOs + enums like `OrdineType`, `VenditaType`, `DocumentoType`), and
  `common/GlobalExceptionHandler`.
- **`business`** — `service/*Service` (all business logic + `@Transactional` boundaries), `mapper/*Mapper` (MapStruct
  entity↔DTO), `specification/ClientSpecification` (JPA Criteria dynamic filters), `util` (`Parser`,
  `FiscalCodeValidator`), `configuration` (`CorsConfig`, `AzureStorageConfig`), and custom
  `exception/Certini*Exception`.
- **`persistence`** — `entity/*` (JPA `@Entity`, Lombok `@Data`) and `repository/*Repository` (Spring Data JPA).

Controllers may extend `BaseRestController` for pagination defaults (page 0, size 10).

### Domain model

`Lotto` (stock lot) is the core inventory unit: it links `Animale` (breed/color), `Locale` (pen/location), `Fornitore` (
supplier) and tracks `quantitaIniziale` / `quantitaCorrente` / `numeroMorti`. An `Ordine` (order/sale) has many
`DettaglioOrdine` (line items), each referencing a `Lotto`. `Cliente` uses soft-delete (`eliminato` flag;
`ClientSpecification` filters it out).

### Order ↔ stock invariant

Order mutations adjust lot stock. `OrdineService.createOrdine` decrements `Lotto.quantitaCorrente` per line item (
rejecting insufficient stock via `checkQuantitaLotto`). `updateOrdine` first calls
`Ordine.removeDettagliAndUpdateLottoQnt()` to **give the stock back** before re-applying the new line items.
`Ordine.dettagli` is `cascade = ALL, orphanRemoval = true`, so lot quantity changes and detail deletions persist through
the single `ordineRepository.save(ordine)`. When touching order logic, preserve this restore-then-reapply pattern or
stock will drift.

### PDF generation

`DocumentoService.generaDocumento(type, ordineId)` is the flow: load `Ordine` → persist a `Modello04` or
`SchedaVaccinazione` record → build a context DTO → render a Thymeleaf template (
`src/main/resources/templates/{modello4-pdf,schedavaccinazione-pdf}.html`, `Locale.ITALY`) to HTML → convert to PDF
bytes with OpenHTMLtoPDF (`PdfRendererBuilder`). Returned directly as `application/pdf` attachment by
`DocumentoRestController`.

`Parser` (business/util) parses free-text order notes (`noteMangime`, `noteScatole`) via regex into `Mangime`/`Scatole`
line items for the vaccination-card PDF — the format is pipe-delimited, e.g. `"Mangime 1: 0.66 €/kg x 3 kg = 1.98 €"`.
Keep the note-writing format and this regex in sync.

## Conventions

- **DTOs, never entities, cross the REST boundary.** Map with the domain's MapStruct `*Mapper`; the compiler runs the
  MapStruct + Lombok annotation processors (configured in `pom.xml`), so a `mvn compile` regenerates mapper impls.
- Services use `getReferenceById` (lazy proxy) for setting FK associations and `existsById` for FK-existence validation,
  avoiding full entity loads (see `LottoService`).
- Error handling is mixed: `GlobalExceptionHandler` only maps `OptimisticLockException` → 409; services otherwise throw
  `ResponseStatusException` (HTTP status inline), `EntityNotFoundException`, `IllegalArgumentException`, or custom
  `Certini*Exception`.
- Optimistic locking exists in the code path (409 handler) but the `@Version` field on `Lotto` is currently commented
  out.
- `LoadMockService.loadMockData()` seeds sample animals/pens/clients but is not wired to any endpoint — invoke it
  manually if you need seed data.

## Mandatory Testing Policy

Whenever you modify existing code or add new code, you MUST also create or update the corresponding JUnit tests.

### Rules

- **Every code change requires tests**

    * When modifying existing production code, review and update the existing JUnit tests accordingly. If it does not
      already exist, create new tests to cover the modified behavior.
    * When adding new production code, create the corresponding JUnit tests if they do not already exist.
    * Tests must cover the new or modified behavior, including relevant edge cases.

- **Run the tests**

    * After implementing a code change, always execute the relevant JUnit tests.
    * If appropriate, execute the complete test suite as well.
    * Do not consider the task completed until the tests have been executed successfully.

- **Test failures**

    * If a test fails because of the implementation, investigate and fix the production code.
    * If a test fails because it is outdated due to an intentional behavior change, update the test while preserving the
      intended behavior.
    * Never simply remove or weaken a test just to make the test suite pass.
    * Continue iterating until all relevant tests pass.

- **Regression protection**

    * Existing behavior must not be unintentionally broken.
    * When changing existing functionality, ensure that the relevant existing tests still pass.
    * Add regression tests when a bug is fixed.

- **Before finishing any task**

    * Verify that all modified/new production code has appropriate JUnit coverage.
    * Execute the relevant tests.
    * Confirm that the tests pass successfully.
    * Report which tests were executed and their result.

## Definition of Done

A development task is NOT considered complete if:

* production code was changed without corresponding tests;
* new functionality was added without JUnit tests;
* relevant tests were not executed;
* known test failures remain unresolved.

The final response must briefly report:

* what code was changed;
* what tests were added or modified;
* which tests were executed;
* whether all tests passed.
