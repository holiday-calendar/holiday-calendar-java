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
import java.time.Month;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.testng.Assert.*;

/**
 * Repo-wide checks on the business-day additions of 2.2.0 against every
 * registered calendar: holiday ids are well formed and unique per calendar,
 * metadata is complete, and business day arithmetic is self-consistent.
 */
public class BusinessDayAndMetadataIT {

    private final HolidayCalendarFactory factory = new HolidayCalendarFactory();

    @DataProvider(name = "codes")
    public Iterator<Object[]> codes() {
        return factory.listAvailableCodes().stream().map(code -> new Object[]{code}).iterator();
    }

    @Test(dataProvider = "codes", description = "Holiday ids are valid and unique within each calendar")
    public void testHolidayIdsUnique(String code) {
        Map<String, Holiday> seen = new HashMap<>();
        for (Holiday h : factory.create(code).getHolidays()) {
            assertTrue(HolidayIds.isValid(h.getId()), code + ": invalid id '" + h.getId() + "'");
            Holiday previous = seen.put(h.getId(), h);
            assertNull(previous, code + ": duplicate id '" + h.getId() + "' for " + previous + " and " + h);
        }
    }

    @Test(dataProvider = "codes", description = "Every calendar has complete metadata")
    public void testMetadata(String code) {
        CalendarMetadata m = factory.getMetadata(code);
        assertEquals(m.code(), code);
        assertNotNull(m.name());
        assertEquals(m.type(), CalendarType.fromCode(code));
        if (!"EUR".equals(code)) {
            assertTrue(m.country().isPresent(), code + ": missing country code");
            assertTrue(m.countryCode().matches("[A-Z]{2}"), code + ": bad country code " + m.countryCode());
        }
        assertFalse(m.sources().isEmpty(), code + ": no sources");
        assertEquals(m.dataValidThrough(), factory.dataValidThrough(code));
    }

    @Test
    public void testListMetadataCoversAllCodes() {
        assertEquals(factory.listMetadata().stream().map(CalendarMetadata::code).toList(),
                     factory.listAvailableCodes());
    }

    @Test(dataProvider = "codes", description = "Business days agree with calculate() and arithmetic round-trips")
    public void testBusinessDaysConsistent(String code) {
        HolidayCalendar calendar = factory.create(code);
        int year = 2026;
        for (HolidayDate hd : calendar.calculate(year)) {
            assertFalse(calendar.isBusinessDay(hd.getDate()), code + ": " + hd + " reported as business day");
        }
        LocalDate start = calendar.nextOrSameBusinessDay(LocalDate.of(year, Month.JANUARY, 1));
        LocalDate end = LocalDate.of(year + 1, Month.JANUARY, 1);
        int count = calendar.businessDaysBetween(start, end);
        assertTrue(count > 200 && count < 262, code + ": implausible business day count " + count);
        LocalDate last = calendar.addBusinessDays(start, count - 1);
        assertTrue(last.isBefore(end), code + ": " + last);
        assertFalse(calendar.nextBusinessDay(last).isBefore(end), code + ": " + last);
    }

}
