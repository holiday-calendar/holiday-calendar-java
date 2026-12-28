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

package org.holiday.calendar;

import org.holiday.calendar.function.DateRoll;
import org.holiday.calendar.function.DateRolls;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.List;

import static org.testng.Assert.*;

/**
 * A full closure wins over an early close on the same date (issue #361).
 */
public class HolidayCalendarEarlyCloseOverlapTest {

    private static final DateRoll ROLL = DateRolls.previousFridayOrFollowingMonday();

    private static LocalDate d(int y, int m, int day) { return LocalDate.of(y, m, day); }

    private static Holiday closure(Month month, int day) {
        return new FixedHoliday("Closure " + month + " " + day, null, month, day);
    }

    private static Holiday earlyClose(Month month, int day) {
        return new EarlyCloseHoliday("Early close " + month + " " + day, null,
            y -> LocalDate.of(y, month, day), LocalTime.of(13, 0), ZoneId.of("UTC"));
    }

    private static HolidayCalendar calendar(Holiday... holidays) {
        return HolidayCalendar.builder()
            .code("TEST")
            .name("Test calendar")
            .dateRoll(ROLL)
            .holidays(List.of(holidays))
            .build();
    }

    private static List<LocalDate> earlyCloseDates(HolidayCalendar calendar, int year) {
        return calendar.calculateEarlyCloses(year).stream().map(HolidayDate::getDate).toList();
    }

    @Test
    public void testClosureOnSameNominalDateWins() {
        HolidayCalendar calendar = calendar(closure(Month.DECEMBER, 24), earlyClose(Month.DECEMBER, 24),
            earlyClose(Month.DECEMBER, 31));
        assertEquals(earlyCloseDates(calendar, 2026), List.of(d(2026, 12, 31)));
    }

    @Test
    public void testRolledClosureWins() {
        // Dec 25 2027 is a Saturday, observed Friday Dec 24
        HolidayCalendar calendar = calendar(closure(Month.DECEMBER, 25), earlyClose(Month.DECEMBER, 24));
        assertEquals(earlyCloseDates(calendar, 2027), List.of());
        assertEquals(earlyCloseDates(calendar, 2026), List.of(d(2026, 12, 24)));
    }

    @Test
    public void testClosureRolledBackFromFollowingYearWins() {
        // Jan 1 2028 is a Saturday, observed Friday Dec 31 2027
        HolidayCalendar calendar = calendar(closure(Month.JANUARY, 1), earlyClose(Month.DECEMBER, 31));
        assertEquals(earlyCloseDates(calendar, 2027), List.of());
    }

    @Test
    public void testClosureRolledForwardFromPreviousYearWins() {
        // Dec 31 2028 is a Sunday, observed Monday Jan 1 2029
        HolidayCalendar calendar = calendar(closure(Month.DECEMBER, 31), earlyClose(Month.JANUARY, 1));
        assertEquals(earlyCloseDates(calendar, 2029), List.of());
    }

    @Test
    public void testNonRollableWeekendClosureDoesNotMove() {
        // Dec 25 2027 is a Saturday and stays there, so Friday Dec 24 still closes early
        Holiday christmas = Holiday.builder()
            .name("Christmas Day")
            .monthDay(java.time.MonthDay.of(Month.DECEMBER, 25))
            .rollable(false)
            .build();
        HolidayCalendar calendar = calendar(christmas, earlyClose(Month.DECEMBER, 24));
        assertEquals(earlyCloseDates(calendar, 2027), List.of(d(2027, 12, 24)));
    }

    @Test
    public void testOverlapCreatedByMergeIsRemoved() {
        HolidayCalendar closures = calendar(closure(Month.DECEMBER, 24));
        HolidayCalendar earlyCloses = HolidayCalendar.builder()
            .code("OTHER")
            .name("Other calendar")
            .holiday(earlyClose(Month.DECEMBER, 24))
            .build();
        assertEquals(earlyCloseDates(earlyCloses, 2026), List.of(d(2026, 12, 24)));
        assertEquals(earlyCloseDates(earlyCloses.merge(closures), 2026), List.of());
        assertTrue(earlyCloses.merge(closures).hasEarlyCloses());
    }

}
