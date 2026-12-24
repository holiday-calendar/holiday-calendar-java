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

import org.testng.annotations.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.EnumSet;

import static java.time.DayOfWeek.*;
import static org.testng.Assert.*;

/**
 * Business day checks and arithmetic on {@link HolidayCalendar}.
 */
public class HolidayCalendarBusinessDayTest {

    /** Sat+Sun weekend; Sat holidays roll to Fri, Sun holidays roll to Mon. */
    private final HolidayCalendar calendar = HolidayCalendar.builder()
        .code("TEST")
        .name("Test calendar")
        .dateRoll(d -> switch (d.getDayOfWeek()) {
            case SATURDAY -> d.minusDays(1);
            case SUNDAY -> d.plusDays(1);
            default -> d;
        })
        .holiday(new FixedHoliday("New Year's Day", null, Month.JANUARY, 1))
        .holiday(new FixedHoliday("Independence Day", null, Month.JULY, 4))
        .holiday(new FixedHoliday("Christmas Day", null, Month.DECEMBER, 25))
        .holiday(new FixedHoliday("Boxing Day", null, Month.DECEMBER, 26))
        .holiday(new EarlyCloseHoliday("Christmas Eve", null, y -> LocalDate.of(y, Month.DECEMBER, 24),
            LocalTime.of(13, 0), ZoneId.of("UTC")))
        .build();

    private static LocalDate d(int y, int m, int day) { return LocalDate.of(y, m, day); }

    @Test
    public void testIsWeekend() {
        assertTrue(calendar.isWeekend(d(2026, 12, 19)));   // Saturday
        assertTrue(calendar.isWeekend(d(2026, 12, 20)));   // Sunday
        assertFalse(calendar.isWeekend(d(2026, 12, 21)));  // Monday
    }

    @Test
    public void testIsBusinessDay() {
        assertTrue(calendar.isBusinessDay(d(2026, 12, 21)));
        assertFalse(calendar.isBusinessDay(d(2026, 12, 25)));  // Christmas, Friday
        assertFalse(calendar.isBusinessDay(d(2026, 12, 26)));  // Saturday
        // Christmas Eve is an early close: still a business day
        assertTrue(calendar.isBusinessDay(d(2026, 12, 24)));
    }

    @Test
    public void testRolledHolidayIsObservedOnRolledDate() {
        // July 4 2026 is a Saturday, observed Friday July 3
        assertTrue(calendar.isHoliday(d(2026, 7, 3)));
        assertFalse(calendar.isHoliday(d(2026, 7, 4)));
        assertEquals(calendar.holidaysOn(d(2026, 7, 3)).get(0).getId(), "independence-day");
        assertTrue(calendar.holidaysOn(d(2026, 7, 6)).isEmpty());
    }

    @Test
    public void testHolidayRolledAcrossYearBoundary() {
        // Jan 1 2028 is a Saturday, observed Friday Dec 31 2027
        assertTrue(calendar.isHoliday(d(2027, 12, 31)));
        assertFalse(calendar.isBusinessDay(d(2027, 12, 31)));
        assertEquals(calendar.holidaysOn(d(2027, 12, 31)).get(0).getHoliday().getName(), "New Year's Day");
    }

    @Test
    public void testNextAndPreviousBusinessDay() {
        // Thu Dec 24 2026 -> Fri 25 holiday, Sat, Sun -> Mon 28 (Boxing Day Sat 26 rolls to Fri 25)
        assertEquals(calendar.nextBusinessDay(d(2026, 12, 24)), d(2026, 12, 28));
        assertEquals(calendar.previousBusinessDay(d(2026, 12, 28)), d(2026, 12, 24));
        // strictly after/before even when the start is a business day
        assertEquals(calendar.nextBusinessDay(d(2026, 12, 21)), d(2026, 12, 22));
        assertEquals(calendar.previousBusinessDay(d(2026, 12, 22)), d(2026, 12, 21));
    }

    @Test
    public void testOrSameAdjustments() {
        assertEquals(calendar.nextOrSameBusinessDay(d(2026, 12, 21)), d(2026, 12, 21));
        assertEquals(calendar.nextOrSameBusinessDay(d(2026, 12, 25)), d(2026, 12, 28));
        assertEquals(calendar.previousOrSameBusinessDay(d(2026, 12, 27)), d(2026, 12, 24));
    }

    @Test
    public void testAddBusinessDays() {
        LocalDate mon = d(2026, 12, 21);
        assertEquals(calendar.addBusinessDays(mon, 0), mon);
        assertEquals(calendar.addBusinessDays(mon, 3), d(2026, 12, 24));
        assertEquals(calendar.addBusinessDays(mon, 4), d(2026, 12, 28));
        assertEquals(calendar.addBusinessDays(d(2026, 12, 28), -4), mon);
        // non-business start date: first step lands on the next business day
        assertEquals(calendar.addBusinessDays(d(2026, 12, 26), 1), d(2026, 12, 28));
        assertEquals(calendar.addBusinessDays(d(2026, 12, 26), 0), d(2026, 12, 26));
    }

    @Test
    public void testBusinessDaysBetween() {
        assertEquals(calendar.businessDaysBetween(d(2026, 12, 21), d(2026, 12, 21)), 0);
        assertEquals(calendar.businessDaysBetween(d(2026, 12, 21), d(2026, 12, 28)), 4);
        assertEquals(calendar.businessDaysBetween(d(2026, 12, 28), d(2026, 12, 21)), -4);
        // whole of 2026: 261 weekdays minus Jan 1 (Thu), Jul 3 (Fri, observed), Dec 25 (Fri);
        // Boxing Day Sat Dec 26 rolls onto Dec 25, already a holiday
        assertEquals(calendar.businessDaysBetween(d(2026, 1, 1), d(2027, 1, 1)), 258);
    }

    @Test
    public void testAddAndBetweenAreInverse() {
        LocalDate start = d(2026, 12, 21);
        for (int n = -30; n <= 30; n++) {
            assertEquals(calendar.businessDaysBetween(start, calendar.addBusinessDays(start, n)), n, "n=" + n);
        }
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void testNoBusinessDaysEver() {
        HolidayCalendar allWeekend = HolidayCalendar.builder().code("NONE").name("None")
            .weekendDays(EnumSet.allOf(DayOfWeek.class)).build();
        allWeekend.nextBusinessDay(d(2026, 1, 1));
    }

    @Test
    public void testFridaySaturdayWeekend() {
        HolidayCalendar fs = HolidayCalendar.builder().code("FS").name("Fri-Sat")
            .weekendDays(EnumSet.of(FRIDAY, SATURDAY)).build();
        assertTrue(fs.isBusinessDay(d(2026, 12, 20)));               // Sunday
        assertEquals(fs.nextBusinessDay(d(2026, 12, 17)), d(2026, 12, 20)); // Thu -> Sun
    }

    @Test(expectedExceptions = NullPointerException.class)
    public void testNullDate() {
        calendar.isBusinessDay(null);
    }

}
