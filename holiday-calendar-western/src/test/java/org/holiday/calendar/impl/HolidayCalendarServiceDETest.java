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

import org.holiday.calendar.HolidayCalendarService;
import org.holiday.calendar.HolidayDate;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.testng.Assert.assertFalse;

public class HolidayCalendarServiceDETest extends AbstractHolidayCalendarServiceTest {

    static final String CODE = "DE";

    public HolidayCalendarServiceDETest() {
        super(CODE);
    }

    @DataProvider
    @Override
    Iterator<Object[]> expectedHolidayNames() {
        final Object[] germanUnityDay = {"German Unity Day"};
        final Object[] labourDay = {"Labour Day"};
        return Arrays.asList(germanUnityDay, labourDay).listIterator();
    }

    @DataProvider
    @Override
    Iterator<Object[]> expectedHolidayOccurrences() {
        // Germany has no substitute day: weekend holidays stay on their own date (#358)
        // Christmas Day 2021: Saturday
        final Object[] christmas21 = {2021, "Christmas Day", LocalDate.of(2021, Month.DECEMBER, 25)};
        // Christmas Day 2022: Sunday
        final Object[] christmas22 = {2022, "Christmas Day", LocalDate.of(2022, Month.DECEMBER, 25)};
        // Christmas Day 2023: Monday
        final Object[] christmas23 = {2023, "Christmas Day", LocalDate.of(2023, Month.DECEMBER, 25)};
        // Christmas Day 2027: Saturday
        final Object[] christmas27 = {2027, "Christmas Day", LocalDate.of(2027, Month.DECEMBER, 25)};
        // Boxing Day 2021: Sunday
        final Object[] boxingDay21 = {2021, "Boxing Day", LocalDate.of(2021, Month.DECEMBER, 26)};
        // Boxing Day 2022: Monday
        final Object[] boxingDay22 = {2022, "Boxing Day", LocalDate.of(2022, Month.DECEMBER, 26)};
        // Boxing Day 2023: Tuesday
        final Object[] boxingDay23 = {2023, "Boxing Day", LocalDate.of(2023, Month.DECEMBER, 26)};
        // Boxing Day 2026: Saturday
        final Object[] boxingDay26 = {2026, "Boxing Day", LocalDate.of(2026, Month.DECEMBER, 26)};
        // Boxing Day 2027: Sunday
        final Object[] boxingDay27 = {2027, "Boxing Day", LocalDate.of(2027, Month.DECEMBER, 26)};
        // German Unity Day 2026: Saturday; 2027: Sunday
        final Object[] unityDay26 = {2026, "German Unity Day", LocalDate.of(2026, Month.OCTOBER, 3)};
        final Object[] unityDay27 = {2027, "German Unity Day", LocalDate.of(2027, Month.OCTOBER, 3)};
        // Labour Day 2027: Saturday
        final Object[] labourDay27 = {2027, "Labour Day", LocalDate.of(2027, Month.MAY, 1)};
        // New Year's Day 2022: Saturday; 2023: Sunday
        final Object[] newYear22 = {2022, "New Year's Day", LocalDate.of(2022, Month.JANUARY, 1)};
        final Object[] newYear23 = {2023, "New Year's Day", LocalDate.of(2023, Month.JANUARY, 1)};
        return Arrays.asList(christmas21, christmas22, christmas23, christmas27,
                             boxingDay21, boxingDay22, boxingDay23, boxingDay26, boxingDay27,
                             unityDay26, unityDay27, labourDay27, newYear22, newYear23).listIterator();
    }

    @Test
    public void testChristmasEveAndNewYearsEveAbsentFromCalculate() {
        HolidayCalendarService service = factory.getService(CODE);
        for (int year : List.of(2021, 2023, 2024, 2025)) {
            List<HolidayDate> holidays = service.getHolidayCalendar().calculate(year);
            Set<String> actualNames = holidays.stream()
                    .map(hd -> hd.getHoliday().getName())
                    .collect(Collectors.toSet());
            assertFalse(actualNames.contains("Christmas Eve"),
                    "Christmas Eve must not appear in calculate(" + year + ") — moved to XETR");
            assertFalse(actualNames.contains("New Year's Eve"),
                    "New Year's Eve must not appear in calculate(" + year + ") — moved to XETR");
        }
    }

    @Test
    public void testNoHolidayIsRollable() {
        // A merged calendar applies another calendar's date roll to rollable holidays
        factory.getService(CODE).getHolidayCalendar().calculate(2027)
                .forEach(hd -> assertFalse(hd.getHoliday().isRollable(),
                        hd.getHoliday().getName() + " must not be rollable"));
    }

}
