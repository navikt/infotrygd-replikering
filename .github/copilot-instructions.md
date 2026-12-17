# Copilot-instruksjoner for infotrygd-replikering

<!-- This file captures repository-specific context.
     Nav-wide language and framework conventions are provided by installed Copilot instructions. -->

## Om tjenesten

`infotrygd-replikering` overvåker replikering av Infotrygd-tabeller fra on-prem Oracle til andre systemer. Interne team bruker Grafana til å følge med på forsinkelser og få varsler. Repoet inneholder ingen Grafana-dashboards.

Se [AGENTS.md](../AGENTS.md) for teknologistakk, mappestruktur og lokal oppstart.

## Slik virker tjenesten

**Replikeringsovervåking:**
`ReplikeringsstatusService` venter 30 sekunder mellom hver oppdatering (`@Scheduled(fixedDelay = 1000 * 30)`). Tjenesten overvåker tabeller merket med `READY = true` i `replikering_status`. Hver tabell må ha en indeksert `OPPDATERT`-kolonne. Tjenesten henter `max(OPPDATERT)` med `NamedParameterJdbcTemplate` og beregner forsinkelsen som `current_timestamp - max(OPPDATERT)`.

**Prometheus-metrikker:**
`infotrygd_replikering_tabellforsinkelse` angir forsinkelsen i millisekunder. Tjenesten oppretter én gauge per tabell ved første oppdatering, med taggen `tabell=<schema>.<tabellnavn>`. Gaugen leser verdien fra en trådsikker `ReplikeringsstatistikkHolder`.

**Autentisering:**
Tjenester autentiserer seg med `client_credentials` i Azure AD. `@EnableJwtTokenValidation` validerer tokenet. Bruk `@Unprotected` på endepunkter som skal være åpne. Profilen `noauth` slår av tokenvalidering og skal kun brukes lokalt eller i tester.

**Databasetilkobling:**
Tjenesten henter databaseopplysninger fra Vault. HikariCP bruker `maximum-pool-size: 2` ved det lave trafikkvolumet. `hikari.schema` setter databaseskjemaet, og Hibernate validerer det med `ddl-auto: validate`.

## Minimale endringer

Når du retter en feil eller implementerer en funksjon, skal du bare endre det som er nødvendig.
Ikke gi variabler nye navn, omstrukturer velfungerende kode, eller refaktorer utover det oppgaven krever.
Hold diffene små og fokuserte, slik at de er enkle å gjennomgå.

## Testkrav

- Kjør `mvn test` etter alle kodeendringer. Oppgaven er ikke ferdig før testene går gjennom
- Skriv tester for all ny kode som del av leveransen
- Hvis testdekning mangler for endret kode, si ifra og foreslå tester før commit
- Ikke foreslå å hoppe over tester. Ikke bruk eller foreslå `--no-verify` ved commit

## GitHub

Ikke push til GitHub.
