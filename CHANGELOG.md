# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Business day API on `HolidayCalendar`: `isBusinessDay`, `isHoliday`, `holidaysOn`, `isWeekend(LocalDate)`, `nextBusinessDay`, `previousBusinessDay`, `nextOrSameBusinessDay`, `previousOrSameBusinessDay`, `addBusinessDays` and `businessDaysBetween`. Holidays count on their observed (rolled) date; early-close days count as business days
- Stable holiday ids: `Holiday.getId()` (and `HolidayDate.getId()`), a lowercase slug derived from the name (e.g. `new-years-day`) unless set with `Holiday.builder().id(...)`. Early closes get an `-early-close` suffix. New `HolidayIds` utility for deriving, validating and calendar-qualifying ids (`US:new-years-day`). Ids are unique within every shipped calendar; `JPY`'s two Year-Start Holidays get explicit ids `year-start-holiday-jan-2` / `-jan-3`
- Calendar metadata: `CalendarMetadata` record and `CalendarType` enum (`NATIONAL`, `SETTLEMENT`, `EXCHANGE`); `HolidayCalendarService.getMetadata()`, `getCalendarType()`, `getCountryCode()`, `getSources()`; `HolidayCalendarFactory.getMetadata(code)` and `listMetadata()`

### Changed

- `EarlyCloseHoliday` record gains a leading `id` component. The existing 5-argument constructor is kept, but record deconstruction patterns over `EarlyCloseHoliday` need the extra component
- Holiday `equals`/`hashCode` now include the id (no effect unless an explicit id differs from the derived one)
- `AbstractHolidayCalendarService` now rejects a null code. Services that implement `HolidayCalendarService` directly (without the abstract base class) must override `getCalendarType()` before `getMetadata()` can be used

### Fixed

- Germany (`DE`) no longer moves holidays that fall on a weekend to Friday or Monday: Germany has no substitute day, so they stay on their own date. `DE` holidays are also no longer flagged rollable, so merging `DE` with a calendar that rolls does not move them (#358)
- **Behavior change:** `FR` no longer moves weekend holidays to Friday or Monday; France grants no substitute day, so New Year's Day, Labour Day, Victory in Europe Day, Bastille Day, Assumption Day, All Saints' Day, Armistice Day and Christmas Day are reported on their natural dates, including Saturdays and Sundays. `XPAR` is unchanged (#341)
- `USD` no longer moves a Saturday holiday to the preceding Friday, because Federal Reserve Banks are open that day. The holiday is now reported on the Saturday and the Friday is a business day; Sunday holidays still move to Monday (#351)
- `XTSE` no longer marks the Toronto Stock Exchange closed on Easter Monday, the National Day for Truth and Reconciliation and Remembrance Day, on which it is open (#357)
- `HolidayCalendarFactory` is now thread-safe. Using a new factory from several threads at once could throw `HolidayCalendarNotFoundException` for codes that exist, `NoSuchElementException`, `NullPointerException` or `ArrayIndexOutOfBoundsException`. Services are now all loaded when the factory is constructed, so a broken provider fails there rather than on first use (#360)
- `HolidayCalendar.calculateEarlyCloses()` no longer returns a date on which a full closure is observed, including a closure that date rolling moved there from a neighboring year: the full closure wins. This applies to every calendar, including merged and custom ones. Among the built-in calendars it changes `XASX` and `XPAR`, on years where a holiday rolls onto December 24 or 31, such as 2027-12-24 (#361)

## [2.1.0] - 2026-08-07

> **Breaking changes** — see [MIGRATION.md](MIGRATION.md) for the full upgrade guide from v1.4.0.

### Changed

- **BREAKING**: Separated national holiday calendars from equities-exchange market calendars (#229). `US`, `CA`, `UK`, `AU`, `FR`, `CH`, `DE`, and `SG` now return only pure national public holidays and never carry `EarlyCloseHoliday` entries; the early closes previously modeled on those codes (added in 2.0.0) move to new market-specific calendar codes: `XNYS`, `XTSE`, `XLON`, `XASX`, `XPAR`, `XSWX`, `XETR`, `XSES` (ISO 10383 MIC codes) (#231, #232, #234–#241)
- `CH` and `DE` gain a national-only calendar for the first time — previously only their market-branded (SIX/Xetra) calendars existed
- `JP` redocumented as "Japan National Holidays" (was mislabeled "Tokyo Stock Exchange"); no change to holiday data or behavior (#232)
- Corrected BIST Republic Day Eve (Turkey) early-close time from 12:30 to the statutory 13:00 `Europe/Istanbul`; confirmed as a nationwide statutory half-day rather than a market-only convention, so it remains on both `TR` and `TRY` (#233)

### Added

- New `HolidayCalendarServiceXNYS`, `XTSE`, `XLON`, `XASX`, `XPAR`, `XSWX`, `XETR` (western) and `XSES` (apac) market calendar implementations

### Fixed

- Corrected UAE (`AE`) and Saudi Arabia (`SA`) Eid al-Adha 2026 dates — the CSV rows had recorded Arafat Day's date (26 May 2026) instead of Eid al-Adha's first day (27 May 2026); also corrected the now-inaccurate "known divergence" comment in `eid-al-adha-tr.csv`, since UAE, Saudi Arabia, and Diyanet all agree on 27 May 2026 (#322)

## [2.0.0] - 2026-08-01

### Added

- New `EarlyCloseHoliday` sealed interface type to model half-day market closures with specific close times and timezones (#176)
- New `HolidayCalendar.calculateEarlyCloses(int year)` API to retrieve early close days separately from regular holidays
- New `HolidayCalendar.hasEarlyCloses()` convenience method to check if a calendar has early close days
- Half-day close modeling for 8 regional exchanges:
  - US NYSE: Thanksgiving Friday, Christmas Eve, July 3rd half-day closes (#205)
  - CA TSX: Christmas Eve half-day close; confirmed no Dec 31 close (#206, #220)
  - AU ASX: Christmas Eve and New Year's Eve 14:10 Sydney early closes (#211, #221)
  - FR Euronext Paris: Christmas Eve and New Year's Eve half-day closes (#210)
  - UK LSE: Christmas Eve and New Year's Eve half-day closes (#207)
  - SG SGX: Christmas Eve and New Year's Eve half-day closes (#212)
  - CH SIX: Christmas Eve and New Year's Eve (no-roll convention) (#208)
  - DE Xetra: Christmas Eve and New Year's Eve modeling (#209)
- Improved Turkey Islamic holiday accuracy (#180):
  - Diyanet astronomical ilmi takvim calculator for years 2036-2055 (beyond published data)
  - Corrected Arefe/Bayram confusion and invalid data entries
  - Validated against all 24 published Diyanet dates 2024-2035

### Changed

- **BREAKING**: `Holiday` sealed interface now includes `EarlyCloseHoliday` as a permitted subtype. Existing code using switch/pattern matching on Holiday must account for this new type.
- **BREAKING**: `HolidayCalendar.calculate(int year)` now explicitly excludes early close days; use `calculateEarlyCloses()` to retrieve them
- Early close holidays are never rollable (by design; trading hours apply on the actual date)

### Fixed

- SonarCloud duplication and inspection violations in AU/ASX half-day close logic (#221)

## [1.4.0] - 2026-05-22

### Added

- Qatar holiday calendars: QA (national) + QAR (QSE/Qatar Central Bank) (#162)
- Kuwait holiday calendars: KW (national) + KWD (Boursa Kuwait/CBK) (#163)
- Egypt holiday calendars: EG (national) + EGP (EGX/Central Bank of Egypt) (#164)
- Bahrain holiday calendars: BH (national) + BHD (Boursa Bahrain/CBB) (#165)
- Morocco holiday calendars: MA (national) + MAD (Casablanca SE/Bank Al-Maghrib) (#166)
- Jordan holiday calendars: JO (national) + JOD (ASE/Central Bank of Jordan) (#167)

### Changed

- Upgraded GitHub Actions to Node.js 24-compatible versions (#185)

## [1.3.1] - 2026-05-19

### Fixed

- Missing `<caption>` in `IndependenceDay` Javadoc table causing Javadoc generation failure

## [1.3.0] - 2026-05-19

### Added

- New `holiday-calendar-mena` Maven module scaffolding (#155)
- Islamic holiday CSV lookup infrastructure for MENA calendars (#156)
- `holiday-calendar-mena` added to tests aggregation module (#157)
- UAE holiday calendars: AE (national) + AED (CBUAE/DFM/ADX) (#158)
- Saudi Arabia holiday calendars: SA (national) + SAR (Tadawul/SAMA) (#159)
- Israel holiday calendars: IL (national) + ILS (TASE/Bank of Israel) (#160)
- Turkey holiday calendars: TR (national) + TRY (BIST/TCMB) (#161)
- Yom Hazikaron (4 Iyar) added to IL national calendar (#177)

### Fixed

- Undefined `aggregate.report.dir` in child module `sonar.coverage.jacoco.xmlReportPaths` (#171)

## [1.2.0] - 2026-05-07

### Added

- Singapore MAS MEPS+ holiday calendar (SGD) (#139)
- China National Public Holidays calendar (CN) (#140)
- Shared `CsvObservanceLoader` extracted from CNY pattern (#141)
- SG non-Gregorian observances migrated to CSV-backed implementation (#142)
- Automated README.md version synchronisation with POM (#143)
- Updated README template with all calendars (#150)

## [1.1.0] - 2026-04-26

### Added

- Year-range calculation API: `HolidayCalendar.calculate(LocalDate, LocalDate)` (#109)
- `HolidayCalendarService.dataValidThrough()` to expose the upper bound of reliable data for each calendar (#110)
- Extended Vesak Day (SG) lookup table through 2055 (#111)
- Extended Hari Raya Puasa (SG) lookup table through 2055 (#112)
- Extended Hari Raya Haji (SG) lookup table through 2055 (#113)
- Extended Deepavali (SG) lookup table through 2055 (#114)
- Bounded and documented CNY compensatory working day year range (#115)
- Extended JP/JPY range tests and 振替休日 sentinel coverage through 2055 (#116)
- 30-year integration test suite covering all 17 calendar codes (2026–2055) (#117)

### Fixed

- JP/JPY: Saturday national holidays incorrectly received a Monday substitute (#125)
- JP/JPY: Cascading 振替休日 not applied when substitute Monday is already a holiday (#126)
- JP/JPY: Sports Day, Marine Day, and Mountain Day returned wrong dates for 2021 Tokyo Olympics relocation (#127)
- JP/JPY: 2020 Tokyo Olympics holiday relocations not implemented (#132)
- JPY: BOJ cascade logic incorrectly bypassed the BOJ Year-Start Holiday when rolling New Year's Day (#133)

## [1.0.0] - 2026-04-16

Initial release.