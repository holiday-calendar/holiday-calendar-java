# Regional variance in holidays

Research for [#368](https://github.com/holiday-calendar/holiday-calendar-java/issues/368). It feeds the design in [#369](https://github.com/holiday-calendar/holiday-calendar-java/issues/369) and the roll fix in [#342](https://github.com/holiday-calendar/holiday-calendar-java/issues/342). It describes what varies and makes no design decision.

Sources were read on 28 December 2026. Claims that rest on a secondary source, a search summary or no source are marked **unverified**.

## Summary

- Australian states and territories agree that 25 April is ANZAC Day. They disagree on whether a weekend ANZAC Day brings a weekday holiday, and the answer changes by year.
- Recommended answer for ANZAC Day in `AU`, `AUD` and `XASX`: 25 April, never moved, with no substitute day.
- Recommended rule for a national calendar: return what the whole country observes, on the dates the whole country observes it. Return regional additions only to a caller who asks for the region.
- A region is not always an ISO 3166-2 subdivision. Some holidays belong to a city, municipality or district.
- A market or settlement calendar does not necessarily match the calendar of the state it sits in.

## Australia

### ANZAC Day on a weekend

| Region | On a Saturday | On a Sunday | Source |
|---|---|---|---|
| ACT | No standing rule found. Monday 27 April added for 2026 | 25 and 26 April both holidays in 2027 | [ACT Government](https://www.act.gov.au/living-in-the-act/public-holidays-school-terms-and-daylight-saving) |
| NSW | No standing rule. Monday added for 2026 only | No standing rule. Monday added for 2027 only | [Announcement](https://www.nsw.gov.au/ministerial-releases/minns-labor-government-announces-extra-public-holiday-year), [dates](https://www.nsw.gov.au/about-nsw/public-holidays) |
| NT | No extra day (2026) | Holiday listed on Monday 26 April 2027, not on the 25th | [NT Government](https://nt.gov.au/nt-public-holidays) |
| Queensland | No extra day | Observed on the following Monday instead | [Queensland Government](https://www.qld.gov.au/recreation/travel/holidays/public) |
| South Australia | No extra day | No extra day | [SafeWork SA](https://www.safework.sa.gov.au/resources/public-holidays) |
| Tasmania | No extra day | No extra day | [WorkSafe Tasmania](https://worksafe.tas.gov.au/topics/laws-and-compliance/public-holidays) |
| Victoria | No extra day | No extra day | [Business Victoria](https://business.vic.gov.au/business-information/public-holidays/victorian-public-holidays-2027) |
| Western Australia | Following Monday also a holiday | Following Monday also a holiday | [WA Government](https://www.wa.gov.au/service/employment/workplace-arrangements/public-holidays-western-australia) |

So the extra or replacement Monday applies in:

- **2026 (Saturday):** ACT, NSW and WA. The [RBA's 2026 list](https://www.rba.gov.au/schedules-events/bank-holidays/) agrees.
- **2027 (Sunday):** ACT, NSW, NT, Queensland and WA, and not South Australia, Tasmania or Victoria.

Changes in progress:

- NSW's extra day is a two-year arrangement. A [review starting in 2027](https://www.nsw.gov.au/ministerial-releases/minns-labor-government-announces-extra-public-holiday-year) will consider whether to make it permanent.
- The ACT introduced a bill in October 2026 to add the Monday for every weekend ANZAC Day. **Unverified:** this comes from a search summary of [news coverage](https://newscop.com.au/2026/11/09/anzac-day-public-holiday-act-weekend/) and a [government release](https://www.cmtedd.act.gov.au/open_government/inform/act_government_media_releases/michael-pettersson-mla-media-releases/2026/fixing-the-anzac-day-public-holiday-issue.-for-good.) that could not be read. I found no report that it has passed.

The next weekend ANZAC Day after 2027 is Sunday 25 April 2032.

### National, RBA and ASX treatment

**National.** The Fair Work Act 2009, section 115, names 25 April as a public holiday throughout Australia and leaves additional or substituted days to state and territory law. **Unverified:** the Act's text could not be retrieved; this rests on a search summary.

**RBA.** The RBA's list shows every holiday in each location, so it is not by itself a list of settlement closures. The settlement system, RITS, is open when banks are [generally open in Sydney **or** Melbourne](https://www.rba.gov.au/payments-and-infrastructure/rits/business-hours.html), so it closes only for holidays that NSW and Victoria share ([RBA explanation](https://www.rba.gov.au/payments-and-infrastructure/rits/information-papers/cls-rits-session-times-and-operational-arrangements/introduction.html)). [RITS Advice 02/2026](https://www.afxc.rba.gov.au/meetings/afxc/2026/pdf/afxc-minutes-2026-02-27-rits-advice.pdf) confirms that RITS is open on Monday 27 April 2026, although NSW has a holiday.

Open for settlement is not the same as a good value date. The same advice says 27 April 2026 is not a settlement date for foreign exchange involving AUD, and the [AFMA market notice](https://afma.com.au/getattachment/d9a87a75-caef-48fb-a785-51e7a4d9361a/Market-Notice-2026_06-NSW-Public-Holidays-27-April-2026-26-April-2027.pdf) says several over-the-counter conventions treat it (and 26 April 2027) as a non-business day.

**ASX.** The exchange does not take the extra day:

- The [ASX trading calendar](https://www.asx.com.au/markets/market-resources/trading-hours-calendar/cash-market-trading-hours/trading-calendar) lists Monday 26 April 2027 as **open**, with settlement, labelled as the substitute for Sunday 25 April.
- The [2026](https://www.asx.com.au/content/dam/asx/markets/market-resources/t2-settlement-calendar-2026.pdf) settlement calendar does not list 27 April as a non-business day, and the [2021](https://www.asx.com.au/content/dam/asx/markets/market-resources/t2-settlement-calendar-2021.pdf) one does not list 26 April.
- A weekday ANZAC Day is a non-business day, as in [2022](https://www.asx.com.au/content/dam/asx/markets/market-resources/t2-settlement-calendar-2022.pdf).

### What the calendars should return for ANZAC Day

| Calendar | Recommendation | 2026 | 2027 | Basis |
|---|---|---|---|---|
| `AU` | 25 April, not rolled | 25 April | 25 April | The only date every state and territory shares |
| `AUD` | 25 April, not rolled | 25 April | 25 April | RITS is open on the extra Mondays |
| `XASX` | 25 April, not rolled | 25 April | 25 April | ASX trades on the extra Mondays |

The library currently applies `previousFridayOrFollowingMonday()` to all three. For 2026 that gives Friday 24 April, which no source treats as a holiday. For 2027 it gives Monday 26 April, on which ASX trades and RITS is expected to be open.

Two cautions:

- The `AUD` answer follows the calendar's current description, "Australia (RBA)". If `AUD` is meant to describe AUD value dates, 27 April 2026 and 26 April 2027 should be non-business days. [#369](https://github.com/holiday-calendar/holiday-calendar-java/issues/369) or [#342](https://github.com/holiday-calendar/holiday-calendar-java/issues/342) should confirm which is meant.
- Victoria, and therefore RITS, or ASX could declare a different rule for 2032 or later.

Related finding: `AUD` includes the NSW Bank Holiday in August, but by the Sydney-or-Melbourne rule RITS is open that day. The [RBA](https://www.rba.gov.au/payments-and-infrastructure/rits/information-papers/cls-rits-session-times-and-operational-arrangements/introduction.html) names it as a day when RITS is open but AUD foreign exchange does not settle. So the current `AUD` mixes the two meanings.

### Other Australian differences

| Holiday | Difference | Source |
|---|---|---|
| Easter Saturday | Not a holiday in Tasmania, or in WA before 2028 | State pages above |
| King's Birthday | June in most places, October in Queensland, September in WA; WA moves to June from 2028 | [Queensland](https://www.qld.gov.au/recreation/travel/holidays/public), [WA](https://www.wa.gov.au/service/employment/workplace-arrangements/public-holidays-western-australia) |
| Labour Day / May Day / Eight Hours Day | March, May or October, under different names | [RBA](https://www.rba.gov.au/schedules-events/bank-holidays/), state pages |
| 26 December | "Proclamation Day holiday" in South Australia | [SafeWork SA](https://www.safework.sa.gov.au/resources/public-holidays) |
| Christmas Eve, New Year's Eve | Part-day holidays in some states only | [RBA](https://www.rba.gov.au/schedules-events/bank-holidays/) |
| Show days, Melbourne Cup, Picnic Day and others | Exist only in one state or part of one | State pages above |

Parts of a state can differ too: Brisbane's show day, show days by NT region, some Tasmanian holidays by municipality, and alternative King's Birthday dates in parts of regional WA.

## Other supported countries

### United Kingdom

[GOV.UK](https://www.gov.uk/bank-holidays) publishes three divisions ([JSON](https://www.gov.uk/bank-holidays.json)): England and Wales, Scotland, and Northern Ireland. In 2027:

- Easter Monday is not a bank holiday in Scotland.
- 2 January and St Andrew's Day are Scotland only. St Patrick's Day and 12 July are Northern Ireland only.
- The summer bank holiday is 2 August in Scotland and 30 August elsewhere.

One-off days can be regional: the feed has a Scotland-only World Cup bank holiday on 15 June 2026. "England and Wales" is one division here but two ISO 3166-2 codes (`GB-ENG`, `GB-WLS`).

### Germany

3 October is fixed by [federal treaty](https://www.gesetze-im-internet.de/einigvtr/art_2.html). Other public holidays are set by the states. [Bavaria's law](https://www.gesetze-bayern.de/Content/Document/BayFTG-1) shows variance below state level: Assumption Day applies only in municipalities with a mainly Catholic population, and the Augsburg Peace Festival (8 August) only in the city of Augsburg.

### Switzerland

The [Federal Office of Justice list](https://www.bj.admin.ch/dam/de/sd-web/MW4dthCLc4Nv/kant-feiertage.pdf) says 1 August is the only federal holiday and the cantons set the rest. Only New Year's Day, Ascension and Christmas are public holidays in every canton. It records exceptions for particular districts and municipalities. The copy read is dated 1 January 2011, so **check the current cantonal law before using any detail from it.**

### Canada

- The [Canada Revenue Agency](https://www.canada.ca/en/revenue-agency/services/tax/public-holidays.html) marks Saint-Jean-Baptiste Day as Quebec only and the Civic Holiday as everywhere but Quebec.
- Family Day is the third Monday in February in [Alberta](https://www.alberta.ca/alberta-general-holidays) and [British Columbia](https://www2.gov.bc.ca/gov/content/employment-business/employment-standards-advice/employment-standards/statutory-holidays). British Columbia [moved it from the second Monday in 2019](https://news.gov.bc.ca/releases/2018PREM0018-000188).
- The same date can be statutory in one province and optional in another: Alberta lists Easter Monday and Heritage Day as [optional](https://www.alberta.ca/alberta-general-holidays).

### United States

[Federal holidays](https://www.opm.gov/policy-data-oversight/pay-leave/federal-holidays/) apply to federal employees, and states set their own. [California's list](https://www.sos.ca.gov/state-holidays) for 2026 has Farmworkers Day and the Day after Thanksgiving, and no Columbus Day. **Unverified:** some states apply a different weekend rule; a search summary says Massachusetts does not give the Friday before a Saturday holiday.

### France

[Service-Public](https://www.service-public.gouv.fr/particuliers/vosdroits/F2405) lists separate sets for Alsace-Moselle and the overseas territories. The holiday marking the abolition of slavery falls on a different date in each overseas department (for example 22 May in Martinique and 27 May in Guadeloupe).

### Not researched

Japan, China, Singapore and the ten MENA countries. **Unverified:** China is understood to let autonomous regions set extra holidays.

## Kinds of difference

| Kind | Example |
|---|---|
| Holiday exists only in some regions | Melbourne Cup; St Andrew's Day |
| Same holiday, different date | King's Birthday; UK summer bank holiday; French abolition of slavery |
| Same date, different weekend rule | ANZAC Day |
| Substitute replaces the day, or adds to it | Queensland moves a Sunday ANZAC Day to Monday; WA keeps both |
| Same date, different name | Boxing Day and Proclamation Day |
| Different status: statutory, optional, part-day, bank only | Alberta optional holidays; NSW Bank Holiday |
| Change over time | BC Family Day 2019; Queensland King's Birthday 2016; WA from 2028 |
| Declared for particular years only | NSW ANZAC Monday 2026 and 2027; Scotland 15 June 2026 |
| Narrower than a state | Augsburg; Bavarian municipalities; Brisbane show day |

Kinds can combine. WA's King's Birthday has a different date from other states and, in some districts, a different date again, which [replaces the state date](https://www.wa.gov.au/service/employment/workplace-arrangements/public-holidays-western-australia).

## What a national calendar should return

Recommended:

1. Include a holiday when every region observes it on the same date.
2. Include a regional substitute or additional day only when the caller asks for that region. A national calendar never presents one region's substitute as the country's.
3. Define each market and settlement calendar from its operator's own rule, not from the state it is located in. ASX is based in Sydney but trades on NSW-only days, and RITS closes only when two states agree.

Two cases the first rule does not settle, for [#369](https://github.com/holiday-calendar/holiday-calendar-java/issues/369):

- A holiday everyone observes on different dates, such as the King's Birthday or Labour Day. A national calendar can omit it or choose one date and say which regions differ. `AU` chooses June today.
- A holiday most regions observe, such as Easter Saturday. `AU` includes it today, so applying the first rule strictly would change existing results.

## How other libraries model regions

| Library | Model | Region codes |
|---|---|---|
| [Python `holidays`](https://github.com/vacanza/holidays) | Country plus optional `subdiv`; separate categories such as public, bank, half-day | ISO 3166-2 suffixes, with aliases and some extra entries such as `Brisbane` |
| [workalendar](https://github.com/workalendar/workalendar) | A class per region inheriting from the country class | Registered by ISO 3166 code, such as `AU-NSW` |
| [date-holidays](https://github.com/commenthol/date-holidays) | Country, state and region levels in data files, with date-bounded rules | Follows ISO 3166-2 for states and regions |
| [Jollyday](https://github.com/focus-shift/jollyday) | Nested configurations; a child adds to its parent; `validFrom` / `validTo` | ISO 3166-2 style, lower case, with deeper levels such as `au` / `qld` / `br` |
| [Nager.Date](https://date.nager.at/api/v3/PublicHolidays/2027/AU) | One list per country; each entry is `global` or lists `counties` | ISO 3166-2 |
| [OpenHolidays API](https://www.openholidaysapi.org/en/) | Country with queryable subdivisions | ISO 3166-2 and HASC |
| [QuantLib](https://github.com/lballabio/QuantLib/blob/master/ql/time/calendars/australia.cpp) | One calendar per country and market (for Australia: settlement and ASX); no regions | None |

They disagree on ANZAC Day, so none should be used as a source:

- Python `holidays` adds the NSW Monday for 2026 and 2027 only and always adds it for WA, which matches the sources above.
- Nager.Date's 2027 list gives 25 April only to South Australia, Tasmania and Victoria, although NSW and WA [also observe the 25th](https://www.nsw.gov.au/about-nsw/public-holidays).
- QuantLib's settlement calendar treats 27 April 2026 and 26 April 2027 as holidays, which conflicts with the RITS advice.

### Region codes

[ISO 3166-2](https://www.iso.org/iso-3166-country-codes.html) is the common choice. For Australia it gives `AU-ACT`, `AU-NSW`, `AU-NT`, `AU-QLD`, `AU-SA`, `AU-TAS`, `AU-VIC` and `AU-WA`. It does not cover cities, municipalities or market-defined areas, so a design that needs those has to extend it.

## Points for the design

- `HolidayCalendarService.getRegion()` already exists and returns a descriptive name, not a region code. New region concepts need to avoid that clash.
- Variance is per year as well as per region.
- Some calendars are combinations of regions: RITS closes on the holidays common to NSW and Victoria.
