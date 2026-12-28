/*******************************************************************************
 * Holiday Calendar - A library for definition and calculation of holiday calendars
 * Copyright (C) 2021-2026 The Holiday Calendar Project Contributors
 *
 * This library is free software; you can redistribute it and/or modify it under
 * the terms of the GNU Lesser General Public License as published by the Free
 * Software Foundation; either version 2.1 of the License, or (at your option) any
 * later version.
 *
 * This library is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along
 * with this library; if not, write to the Free Software Foundation, Inc., 59
 * Temple Place, Suite 330, Boston, MA 02111-1307 USA
 ******************************************************************************/

package org.holiday.calendar.impl;

import org.holiday.calendar.EarlyCloseHoliday;
import org.holiday.calendar.HolidayCalendar;
import org.holiday.calendar.HolidayDate;
import org.holiday.calendar.observance.fr.ChristmasEveEarlyClose;
import org.holiday.calendar.observance.fr.NewYearsEveEarlyClose;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.testng.Assert.*;

/**
 * Tests for the {@code XPAR} calendar's early-close (Euronext Paris half-day
 * closure)
 * holidays: Christmas Eve and New Year's Eve. An early close is suppressed
 * when its date falls on a weekend, and left out when a full closure is
 * observed on that date (issue #361), e.g. a Christmas Day or New Year's Day
 * that date rolling moved onto the eve. The expectations below take full
 * closures from the calendar itself, so they do not depend on where it
 * observes a weekend holiday.
 */
public class HolidayCalendarServiceXPAREarlyCloseTest {

    private static final LocalTime EXPECTED_CLOSE_TIME = LocalTime.of(14, 5);
    private static final ZoneId EXPECTED_ZONE = ZoneId.of("Europe/Paris");

    // 12 full-day holidays registered in HolidayCalendarServiceXPAR (11 shared with FR
    // plus Good Friday); the two Eve holidays are EARLY_CLOSE and excluded by
    // calculate(), so calculate() sees 12.
    private static final int FULL_DAY_HOLIDAY_COUNT = 12;

    private final HolidayCalendarServiceXPAR service = new HolidayCalendarServiceXPAR();

    // -------------------------------------------------------------------------
    // Count / presence per year (verified 2020-2029 Euronext cycle)
    // -------------------------------------------------------------------------

    @DataProvider(name = "xparEarlyCloseFixture")
    public Iterator<Object[]> xparEarlyCloseFixture() {
        List<Object[]> data = Arrays.asList(
                new Object[]{2020, true},
                new Object[]{2021, true},
                new Object[]{2022, false},
                new Object[]{2023, false},
                new Object[]{2024, true},
                new Object[]{2025, true},
                new Object[]{2026, true},
                new Object[]{2027, true},
                new Object[]{2028, false},
                new Object[]{2029, true}
        );
        return data.iterator();
    }

    @Test(dataProvider = "xparEarlyCloseFixture")
    public void testEarlyCloseCountForYear(int year, boolean present) {
        List<HolidayDate> earlyCloses = service.getHolidayCalendar().calculateEarlyCloses(year);
        assertNotNull(earlyCloses);
        int expected = (expectEarlyClose(year, 24, present) ? 1 : 0) + (expectEarlyClose(year, 31, present) ? 1 : 0);
        assertEquals(earlyCloses.size(), expected, "XPAR " + year + ": unexpected early-close count");
    }

    @Test(dataProvider = "xparEarlyCloseFixture")
    public void testChristmasEvePresenceForYear(int year, boolean present) {
        assertEquals(earlyCloseNames(year).contains("Christmas Eve"), expectEarlyClose(year, 24, present),
                "XPAR " + year + ": Christmas Eve presence must match December 24 day-of-week rule");
    }

    @Test(dataProvider = "xparEarlyCloseFixture")
    public void testNewYearsEvePresenceForYear(int year, boolean present) {
        assertEquals(earlyCloseNames(year).contains("New Year's Eve"), expectEarlyClose(year, 31, present),
                "XPAR " + year + ": New Year's Eve presence must match December 31 day-of-week rule");
    }

    /** A full closure observed on the date, including one rolled from the next year. */
    private boolean isFullClosure(LocalDate date) {
        return service.getHolidayCalendar().calculate(date.getYear(), date.getYear() + 1).stream()
                .anyMatch(hd -> date.equals(hd.getDate()));
    }

    private boolean expectEarlyClose(int year, int decemberDay, boolean weekday) {
        return weekday && !isFullClosure(LocalDate.of(year, Month.DECEMBER, decemberDay));
    }

    private Set<String> earlyCloseNames(int year) {
        return service.getHolidayCalendar().calculateEarlyCloses(year).stream()
                .map(hd -> hd.getHoliday().getName())
                .collect(Collectors.toSet());
    }

    // -------------------------------------------------------------------------
    // Suppressed-year sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testChristmasEveSuppressedIn2022() {
        // 2022: December 24 = Saturday.
        assertFalse(earlyCloseNames(2022).contains("Christmas Eve"));
    }

    @Test
    public void testChristmasEveSuppressedIn2023() {
        // 2023: December 24 = Sunday.
        assertFalse(earlyCloseNames(2023).contains("Christmas Eve"));
    }

    // -------------------------------------------------------------------------
    // Close time / zone / rollability
    // -------------------------------------------------------------------------

    @Test
    public void testCloseTimeIs14_05() {
        for (int year : List.of(2024, 2025)) {
            for (HolidayDate hd : service.getHolidayCalendar().calculateEarlyCloses(year)) {
                assertTrue(hd.getHoliday() instanceof EarlyCloseHoliday);
                EarlyCloseHoliday earlyClose = (EarlyCloseHoliday) hd.getHoliday();
                assertEquals(earlyClose.getCloseTime(), EXPECTED_CLOSE_TIME,
                        earlyClose.getName() + " must close at 14:05");
            }
        }
    }

    @Test
    public void testZoneIdIsEuropeParis() {
        for (int year : List.of(2024, 2025)) {
            for (HolidayDate hd : service.getHolidayCalendar().calculateEarlyCloses(year)) {
                EarlyCloseHoliday earlyClose = (EarlyCloseHoliday) hd.getHoliday();
                assertEquals(earlyClose.getZoneId(), EXPECTED_ZONE,
                        earlyClose.getName() + " must be expressed in Europe/Paris");
            }
        }
    }

    @Test
    public void testEarlyClosesNotRollable() {
        for (int year : List.of(2024, 2025)) {
            for (HolidayDate hd : service.getHolidayCalendar().calculateEarlyCloses(year)) {
                assertFalse(hd.getHoliday().isRollable(), hd.getHoliday().getName() + " must not be rollable");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Full-day holiday count unchanged / no leakage into calculate() -- checked
    // in both a non-collision year and a Dec-24-collision year
    // -------------------------------------------------------------------------

    @Test
    public void testFullDayHolidayCountUnchanged() {
        for (int year : List.of(2024, 2027)) {
            List<HolidayDate> holidays = service.getHolidayCalendar().calculate(year);
            assertNotNull(holidays);
            assertEquals(holidays.size(), FULL_DAY_HOLIDAY_COUNT, "XPAR " + year + ": unexpected full-day holiday count");
        }
    }

    // -------------------------------------------------------------------------
    // No date is both a full closure and an early close
    // -------------------------------------------------------------------------

    @Test(dataProvider = "xparEarlyCloseFixture")
    public void testNoCrossListDateOverlap(int year, boolean present) {
        List<LocalDate> overlaps = service.getHolidayCalendar().calculateEarlyCloses(year).stream()
                .map(HolidayDate::getDate)
                .filter(this::isFullClosure)
                .toList();
        assertEquals(overlaps, List.of(), "XPAR " + year + ": early close on a full closure");
    }

    // -------------------------------------------------------------------------
    // Named regression: 2027, when December 25 and January 1, 2028 are both
    // Saturdays and may be observed on the eves before them
    // -------------------------------------------------------------------------

    @Test
    public void testFullClosureWinsOverChristmasEveIn2027() {
        assertEquals(earlyCloseNames(2027).contains("Christmas Eve"),
                !isFullClosure(LocalDate.of(2027, Month.DECEMBER, 24)));
    }

    @Test
    public void testFullClosureWinsOverNewYearsEveIn2027() {
        assertEquals(earlyCloseNames(2027).contains("New Year's Eve"),
                !isFullClosure(LocalDate.of(2027, Month.DECEMBER, 31)));
    }

    // -------------------------------------------------------------------------
    // Cross-check calculateEarlyCloses() dates against raw Observance output
    // -------------------------------------------------------------------------

    @DataProvider(name = "earlyCloseDates")
    public Iterator<Object[]> earlyCloseDates() {
        List<Object[]> data = Arrays.asList(
                new Object[]{"Christmas Eve", 2024},
                new Object[]{"Christmas Eve", 2026},
                new Object[]{"Christmas Eve", 2025},
                new Object[]{"New Year's Eve", 2024},
                new Object[]{"New Year's Eve", 2026},
                new Object[]{"New Year's Eve", 2025}
        );
        return data.iterator();
    }

    @Test(dataProvider = "earlyCloseDates")
    public void testEarlyCloseDateMatchesRawObservance(String holidayName, int year) {
        LocalDate expected = rawObservanceDate(holidayName, year);

        HolidayCalendar calendar = service.getHolidayCalendar();
        List<HolidayDate> earlyCloses = calendar.calculateEarlyCloses(year);
        HolidayDate matched = earlyCloses.stream()
                .filter(hd -> holidayName.equals(hd.getHoliday().getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError(holidayName + " not found in calculateEarlyCloses(" + year + ")"));
        assertEquals(matched.getDate(), expected,
                holidayName + " via calculateEarlyCloses(" + year + ") must match production Observance");
    }

    private LocalDate rawObservanceDate(String holidayName, int year) {
        return switch (holidayName) {
            case "Christmas Eve" -> new ChristmasEveEarlyClose().apply(year);
            case "New Year's Eve" -> new NewYearsEveEarlyClose().apply(year);
            default -> throw new IllegalArgumentException("Unknown holiday: " + holidayName);
        };
    }

}
