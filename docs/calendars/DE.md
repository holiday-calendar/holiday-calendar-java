# DE — Germany National Holidays

- **Standard:** ISO 3166-1 alpha-2 `DE`
- **Category:** National
- **Sibling calendars:** [XETR](./XETR.md) (Deutsche Börse Xetra) — `DE` and `XETR` share all 9 holidays verbatim via the `DeHolidays` factory; `XETR` additionally has Christmas Eve and New Year's Eve as market-only closures.
- **Service class:** `HolidayCalendarServiceDE` (`org.holiday.calendar.impl`, module `org.holiday.calendar.western`)

## Weekend & Date Roll

- **Weekend days:** Saturday+Sunday
- **Roll strategy:** `DateRolls.noRoll()`. Germany has no substitute day: a holiday that falls on a weekend stays on its own date and is not made up on a weekday (see Sources).
- **Rollability exceptions:** Good Friday, Easter Monday, Ascension Day, and Whit Monday are `rollable(false)` (weekday-anchored). All `FIXED` holidays (New Year's Day, Labour Day, German Unity Day, Christmas Day, Boxing Day) are flagged `rollable(true)` in the `DeHolidays` list shared with `XETR`, but the flag has no effect on `DE` because its roll strategy never moves a date.

## Holidays

| Name | Type | First Year | Rollable | Notes |
|------|------|-----------|----------|-------|
| New Year's Day | FIXED | — | Yes | |
| Good Friday | FLOATING | — | No | |
| Easter Monday | FLOATING | — | No | |
| Labour Day | FIXED | — | Yes | May 1 |
| Ascension Day | FLOATING | — | No | 39 days after Easter Sunday |
| Whit Monday | FLOATING | — | No | |
| German Unity Day | FIXED | — | Yes | October 3 |
| Christmas Day | FIXED | — | Yes | |
| Boxing Day | FIXED | — | Yes | |

These are exactly Germany's 9 official nationwide (bundesweite) public holidays — no regional/state (Länder) holidays are included.

## Early Closes

Not applicable — the `DE` national calendar never includes early-close (half-day) sessions. Xetra's Christmas Eve/New Year's Eve closures are market-only, modeled separately under `XETR`.

## Notes of Interest

Germany observes many additional public holidays at the individual *Land* (state) level (e.g. Epiphany, Corpus Christi, Reformation Day, All Saints' Day — each recognized in only some states), none of which are included here. `DE` models only the 9 holidays observed nationwide across all 16 states, consistent with this project's general pattern of modeling a single canonical national list rather than per-region variants (see also [CH.md](./CH.md)'s cantonal-variation note for a similar simplification in Switzerland).

## Sources

- Deutscher Bundestag, [Drucksache 20/3615](https://dserver.bundestag.de/btd/20/036/2003615.pdf) (22 September 2022): states that eight nationwide holidays are set by Länder law in addition to German Unity Day, and that there is no rule in Germany for making up a fixed-date holiday that falls on a weekend. It is an opposition motion (Die Linke) asking for such a rule
- Deutscher Bundestag, [hib 57/2023](https://www.bundestag.de/presse/hib/kurzmeldungen-931108): the Committee on Labour and Social Affairs rejected that motion
- [Einigungsvertrag Art. 2(2)](https://www.gesetze-im-internet.de/einigvtr/art_2.html): makes October 3 a public holiday
- [Bayerisches Feiertagsgesetz Art. 1](https://www.gesetze-bayern.de/Content/Document/BayFTG-1): an example of the Länder laws, which list holidays with no substitute-day provision
- No single official German federal government page enumerating exactly these 9 nationwide holidays (as distinct from state-level ones) was captured with a stable citation URL; the 9-holiday nationwide list is well-established public record

<!-- #325: source @author email updated to dave@holiday-calendar.org; no calendar content changed. -->
<!-- PR #348: core business-day API, holiday ids and calendar metadata added; no calendar content changed. -->
