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
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.testng.Assert.assertEquals;

/**
 * Repo-wide invariant test (issue #361): no calendar may report the same date
 * as both a full closure and an early close.
 */
public class EarlyCloseOverlapIT {

    private static final int FIRST_YEAR = 2026;
    private static final int LAST_YEAR = 2055;

    private final HolidayCalendarFactory factory = new HolidayCalendarFactory();

    @DataProvider(name = "calendarCodes")
    public Object[][] calendarCodes() {
        return factory.listAvailableCodes().stream()
                .map(code -> new Object[]{code})
                .toArray(Object[][]::new);
    }

    @Test(dataProvider = "calendarCodes",
          description = "An early close never falls on a full closure")
    public void testNoEarlyCloseOnFullClosure(String code) {
        HolidayCalendar calendar = factory.create(code);
        // One extra year on each side: a rolled closure can cross a year boundary
        Set<LocalDate> closures = calendar.calculate(FIRST_YEAR - 1, LAST_YEAR + 1).stream()
                .map(HolidayDate::getDate)
                .collect(Collectors.toSet());

        List<LocalDate> overlaps = IntStream.rangeClosed(FIRST_YEAR, LAST_YEAR)
                .mapToObj(calendar::calculateEarlyCloses)
                .flatMap(List::stream)
                .map(HolidayDate::getDate)
                .filter(closures::contains)
                .toList();

        assertEquals(overlaps, List.of(), code + ": early closes on full closure dates");
    }

}
