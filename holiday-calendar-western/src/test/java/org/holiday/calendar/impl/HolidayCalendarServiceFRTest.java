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

import org.holiday.calendar.HolidayCalendar;
import org.holiday.calendar.HolidayCalendarService;
import org.holiday.calendar.HolidayDate;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class HolidayCalendarServiceFRTest extends AbstractHolidayCalendarServiceTest {

    static final String CODE = "FR";

    public HolidayCalendarServiceFRTest() {
        super(CODE);
    }

    @DataProvider
    @Override
    Iterator<Object[]> expectedHolidayNames() {
        final Object[] bastilleDay = {"Bastille Day"};
        final Object[] armisticeDay = {"Armistice Day"};
        return Arrays.asList(bastilleDay, armisticeDay).listIterator();
    }

    @DataProvider
    @Override
    Iterator<Object[]> expectedHolidayOccurrences() {
        // Christmas Day 2021: Dec 25 is Saturday -> stays on Dec 25 (no substitute)
        final Object[] christmas21 = {2021, "Christmas Day", LocalDate.of(2021, Month.DECEMBER, 25)};
        // Christmas Day 2022: Dec 25 is Sunday -> stays on Dec 25
        final Object[] christmas22 = {2022, "Christmas Day", LocalDate.of(2022, Month.DECEMBER, 25)};
        // Christmas Day 2023: Dec 25 is Monday
        final Object[] christmas23 = {2023, "Christmas Day", LocalDate.of(2023, Month.DECEMBER, 25)};
        // Bastille Day 2021: Jul 14 is Wednesday
        final Object[] bastilleDay21 = {2021, "Bastille Day", LocalDate.of(2021, Month.JULY, 14)};
        // Bastille Day 2024: Jul 14 is Sunday -> stays on Jul 14
        final Object[] bastilleDay24 = {2024, "Bastille Day", LocalDate.of(2024, Month.JULY, 14)};
        // New Year's Day 2022: Jan 1 is Saturday -> stays in 2022, not Dec 31, 2021
        final Object[] newYear22 = {2022, "New Year's Day", LocalDate.of(2022, Month.JANUARY, 1)};
        return Arrays.asList(christmas21, christmas22, christmas23,
                             bastilleDay21, bastilleDay24, newYear22).listIterator();
    }

    @Test
    public void testFixedHolidaysNeverMoveOffTheirCalendarDate() {
        final Map<String, MonthDay> fixedDates = Map.of(
                "New Year's Day", MonthDay.of(Month.JANUARY, 1),
                "Labour Day", MonthDay.of(Month.MAY, 1),
                "Victory in Europe Day", MonthDay.of(Month.MAY, 8),
                "Bastille Day", MonthDay.of(Month.JULY, 14),
                "Assumption Day", MonthDay.of(Month.AUGUST, 15),
                "All Saints' Day", MonthDay.of(Month.NOVEMBER, 1),
                "Armistice Day", MonthDay.of(Month.NOVEMBER, 11),
                "Christmas Day", MonthDay.of(Month.DECEMBER, 25));
        final HolidayCalendar calendar = factory.create(CODE);
        // 2021-2050 puts every fixed date on a Saturday and on a Sunday at least once
        for (int year = 2021; year <= 2050; year++) {
            final Map<String, LocalDate> observed = calendar.calculate(year).stream()
                    .collect(Collectors.toMap(hd -> hd.getHoliday().getName(), HolidayDate::getDate));
            for (Map.Entry<String, MonthDay> fixed : fixedDates.entrySet()) {
                assertEquals(observed.get(fixed.getKey()), fixed.getValue().atYear(year),
                        "FR: " + fixed.getKey() + " must not move in " + year);
            }
        }
    }

    @Test
    public void testEarlyCloseHolidaysAbsentFromCalculate() {
        HolidayCalendarService service = factory.getService(CODE);
        for (int year : List.of(2021, 2023, 2024, 2025)) {
            List<HolidayDate> holidays = service.getHolidayCalendar().calculate(year);
            Set<String> actualNames = holidays.stream()
                    .map(hd -> hd.getHoliday().getName())
                    .collect(Collectors.toSet());
            assertFalse(actualNames.contains("Christmas Eve"),
                    "Christmas Eve must not appear in calculate(" + year + ") — moved to XPAR");
            assertFalse(actualNames.contains("New Year's Eve"),
                    "New Year's Eve must not appear in calculate(" + year + ") — moved to XPAR");
        }
    }

    @Test
    public void testFrHasNoEarlyCloses() {
        HolidayCalendarService service = factory.getService(CODE);
        HolidayCalendar calendar = service.getHolidayCalendar();
        assertFalse(calendar.hasEarlyCloses(), "FR: national calendar must have zero early closes");
    }

    @Test
    public void testGoodFridayAbsentFromCalculate() {
        HolidayCalendarService service = factory.getService(CODE);
        for (int year : List.of(2021, 2022, 2024)) {
            List<HolidayDate> holidays = service.getHolidayCalendar().calculate(year);
            assertFalse(holidays.stream().anyMatch(hd -> "Good Friday".equals(hd.getHoliday().getName())),
                    "FR: Good Friday must not appear for " + year + " (not a French national holiday)");
        }
    }

}
