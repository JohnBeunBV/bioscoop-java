# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
mvn compile                          # compile only
mvn test                             # compile + run all tests
mvn verify                           # full build + test (what CI runs)
mvn test -Dtest=OrderTest            # run a single test class
mvn test -Dtest=OrderTest#path1_emptyOrderReturnsZero  # run one test method
```

## Architecture

This is a Maven/Java 17 project (`nl.avans.bioscoop`) for an Avans Hogeschool SDK course (IN2.4 Software Design & Quality). The domain model is a cinema ticketing system:

```
Movie (1) ──── (0..*) MovieScreening (1) ──── (0..*) MovieTicket
                                                         │
                                               Order (1) ┘  (1..*)
```

- `MovieScreening` registers itself into `Movie` on construction (`movie.addScreening(this)`).
- `MovieTicket.getPrice()` returns the screening's `pricePerSeat` — premium surcharge is **not** included here; it is added in `Order`.
- `Order.calculatePrice()` is the core algorithm. Three decision nodes determine price:
  1. Student order **or** weekday (Mon–Thu) → every 2nd ticket free (odd indices 1,3,5,… are free)
  2. Weekend + non-student + **≥6 tickets** → 10% group discount on all tickets
  3. Weekend + non-student + <6 tickets → full price
  - Premium surcharge is added per ticket *before* discount so that a free ticket has no surcharge and the group discount also reduces the surcharge.
- `Order.export()` writes PLAINTEXT or JSON to a file in the working directory.

## Assignment context (Les 5 & 6)

**Les 5 (deel 1)** — Implement the domain classes, `calculatePrice()`, and `export()`. All done.

**Les 6 (deel 2)** — Path testing for `calculatePrice()`:
- Derive test cases using the **path testing method** with a control-flow graph.
- The graph and basis paths are documented in `OrderTest.java` (header comment).
- Cyclomatic complexity V(G) = 3 → minimum 4 independent paths.
- Tests live in `src/test/java/nl/avans/bioscoop/OrderTest.java`.
- A separate document explaining the test-case derivation and graph is required by the assignment.
- CI runs via `.github/workflows/ci.yml` (`mvn verify` on push to `main`/`develop`).
- SonarCloud is wired in CI but requires `SONAR_TOKEN` secret and the correct `sonar.organization` value to be set.

## Les 7–10 (not yet started)

The remaining PDFs cover: Strategy pattern (Les 7), State pattern (Les 8), Observer pattern (Les 9), and Template/Composite/Visitor patterns (Les 10).
