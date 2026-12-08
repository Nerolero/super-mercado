# L4 — TDD, unit/integration tests, BDD (rules only)

## Definitions (slide)
- **TDD**: tests first, then only the code needed to pass them.
- **Unit**: smallest units (methods) in isolation; collaborators replaced by mocks.
- **Integration**: units integrated (usually business layer), real collaborators.
- **BDD**: specifications the domain expert/PO understands. Unit/integration tests are not readable by the expert; BDD is.

## Stack (example `pom.xml`)
Java 17, Maven, `junit-bom` (JUnit Jupiter), `mockito-core`, `cucumber-bom`: `cucumber-java`, `cucumber-junit-platform-engine`, `junit-platform-suite`, Surefire.

## Example structure (IRPF) — also a Strategy pattern
`CalculadoraIrpf(TabelaIrpf tabela)` → `calcular(base) = base × alíquota − dedução`. `TabelaIrpf` interface, `TabelaIrpf2024/2025` implementations. Collaborator injected by constructor (seam).
- Unit test: calculator + stub table with fixed values.
- Integration test: calculator + real `TabelaIrpf2025`.
- BDD: `Given O ano de exercício é 2025 / When A base de cálculo é de "R$ 40.000,00" / Then O imposto devido é de "R$ 1.433,77"`; currency parsed with explicit pt-BR `DecimalFormat`, `setParseBigDecimal(true)`.

Runner:
```java
@Suite
@IncludeEngines("cucumber")
@SelectPackages("<package>")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, value = "pretty")
public class RunCucumberTest {}
```
`.feature` in `src/test/resources/<package path>/`, steps in `src/test/java/<package path>/`.

## Rules
- Write tests first; confirm RED for the right reason; minimal code to GREEN; refactor only on GREEN.
- `assertEquals(expected, actual)` — the example reverses it; don't copy.
- Test names describe the real input (example names `base1000Teste` for 10000 — don't copy).
- Cover every bracket/threshold boundary and fractional cents (example's `setScale(2)` without RoundingMode crashes on them).
- Many examples of one rule → `Scenario Outline` + `Examples`.
- Expected values come from the user, never computed by the code under test.
- Doubles: see D21.
