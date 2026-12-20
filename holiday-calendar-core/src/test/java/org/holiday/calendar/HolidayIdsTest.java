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

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;

import static org.testng.Assert.*;

public class HolidayIdsTest {

    @DataProvider(name = "names")
    public Object[][] names() {
        return new Object[][] {
            {"New Year's Day", "new-years-day"},
            {"Presidents' Day", "presidents-day"},
            {"Martin Luther King Jr. Day", "martin-luther-king-jr-day"},
            {"Fête nationale", "fete-nationale"},
            {"Eid al-Fitr (Day 2)", "eid-al-fitr-day-2"},
            {"  Boxing   Day  ", "boxing-day"},
            {"Queen\u2019s Birthday", "queens-birthday"},
        };
    }

    @Test(dataProvider = "names")
    public void testFromName(String name, String expected) {
        assertEquals(HolidayIds.fromName(name), expected);
        assertTrue(HolidayIds.isValid(expected));
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testFromNameWithoutLatinCharacters() {
        HolidayIds.fromName("元旦");
    }

    @Test
    public void testIsValid() {
        assertTrue(HolidayIds.isValid("a"));
        assertTrue(HolidayIds.isValid("good-friday-2"));
        assertFalse(HolidayIds.isValid("good-"));
        assertFalse(HolidayIds.isValid("-"));
        assertFalse(HolidayIds.isValid(null));
        assertFalse(HolidayIds.isValid(""));
        assertFalse(HolidayIds.isValid("Good-Friday"));
        assertFalse(HolidayIds.isValid("-good"));
        assertFalse(HolidayIds.isValid("good--friday"));
        assertFalse(HolidayIds.isValid("good_friday"));
    }

    @Test
    public void testQualify() {
        assertEquals(HolidayIds.qualify("US", "new-years-day"), "US:new-years-day");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testQualifyRejectsInvalidId() {
        HolidayIds.qualify("US", "New Year");
    }

    @Test
    public void testDerivedIdOnEveryHolidayType() {
        assertEquals(new FixedHoliday("New Year's Day", null, Month.JANUARY, 1).getId(), "new-years-day");
        assertEquals(new FloatingHoliday("Good Friday", null, y -> LocalDate.of(y, Month.APRIL, 3)).getId(), "good-friday");
        assertEquals(new SpecialAnniversary("Coronation", null, LocalDate.of(2023, Month.MAY, 8)).getId(), "coronation");
        assertEquals(new EarlyCloseHoliday("Christmas Eve", null, y -> LocalDate.of(y, Month.DECEMBER, 24),
            LocalTime.of(13, 0), ZoneId.of("America/New_York")).getId(), "christmas-eve-early-close");
    }

    @Test
    public void testExplicitIdFromBuilder() {
        Holiday h = Holiday.builder().id("old-name").name("New Name").type(Holiday.Type.FIXED)
            .monthDay(Month.MAY, 1).build();
        assertEquals(h.getId(), "old-name");
        assertEquals(new HolidayDate(h, LocalDate.of(2026, Month.MAY, 1)).getId(), "old-name");

        Holiday e = Holiday.builder().id("xmas-eve").name("Christmas Eve").type(Holiday.Type.EARLY_CLOSE)
            .observance(y -> LocalDate.of(y, Month.DECEMBER, 24)).closeTime(LocalTime.NOON).zoneId(ZoneId.of("UTC")).build();
        assertEquals(e.getId(), "xmas-eve");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testInvalidExplicitIdRejected() {
        Holiday.builder().id("Not Valid").name("X").type(Holiday.Type.FIXED).monthDay(Month.MAY, 1).build();
    }

    @Test
    public void testIdTakesPartInEquality() {
        FixedHoliday a = new FixedHoliday(null, "May Day", null, java.time.MonthDay.of(Month.MAY, 1), true);
        FixedHoliday b = new FixedHoliday("may-day", "May Day", null, java.time.MonthDay.of(Month.MAY, 1), true);
        FixedHoliday c = new FixedHoliday("labour-day", "May Day", null, java.time.MonthDay.of(Month.MAY, 1), true);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

}
