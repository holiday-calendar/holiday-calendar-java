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

import java.net.URI;
import java.util.List;
import java.util.OptionalInt;

import static org.testng.Assert.*;

public class CalendarMetadataTest {

    private static HolidayCalendarService service(String code, String name) {
        return new AbstractHolidayCalendarService(code, name) {
            @Override
            public HolidayCalendar getHolidayCalendar() {
                return HolidayCalendar.builder().code(code).name(name).build();
            }
        };
    }

    @Test
    public void testTypeFromCode() {
        assertEquals(CalendarType.fromCode("US"), CalendarType.NATIONAL);
        assertEquals(CalendarType.fromCode("USD"), CalendarType.SETTLEMENT);
        assertEquals(CalendarType.fromCode("XNYS"), CalendarType.EXCHANGE);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testTypeFromBadCode() {
        CalendarType.fromCode("TOOLONG");
    }

    @Test
    public void testDefaultCountryCodes() {
        assertEquals(service("US", "x").getCountryCode().orElseThrow(), "US");
        assertEquals(service("UK", "x").getCountryCode().orElseThrow(), "GB");
        assertEquals(service("GBP", "x").getCountryCode().orElseThrow(), "GB");
        assertTrue(service("EUR", "x").getCountryCode().isEmpty());
        assertTrue(service("XNYS", "x").getCountryCode().isEmpty());
    }

    @Test
    public void testDefaultMetadata() {
        CalendarMetadata m = service("CHF", "Swiss Franc").getMetadata();
        assertEquals(m.code(), "CHF");
        assertEquals(m.name(), "Swiss Franc");
        assertEquals(m.type(), CalendarType.SETTLEMENT);
        assertEquals(m.country().orElseThrow(), "CH");
        assertEquals(m.sources(), List.of(URI.create(HolidayCalendarService.REFERENCE_DOC_BASE_URL + "CHF.md")));
        assertTrue(m.dataValidThrough().isEmpty());
        assertTrue(m.isDataComplete(3000));
    }

    @Test(expectedExceptions = UnsupportedOperationException.class)
    public void testPlainServiceMustOverrideCalendarType() {
        HolidayCalendarService plain = new HolidayCalendarService() {
            @Override
            public boolean isProvided(String code) { return false; }

            @Override
            public HolidayCalendar getHolidayCalendar() { return null; }
        };
        plain.getMetadata();
    }

    @Test
    public void testIsDataComplete() {
        CalendarMetadata m = new CalendarMetadata("SA", "Saudi", CalendarType.NATIONAL, "SA",
            null, OptionalInt.of(2055));
        assertTrue(m.isDataComplete(2055));
        assertFalse(m.isDataComplete(2056));
        assertTrue(m.sources().isEmpty());
    }

}
