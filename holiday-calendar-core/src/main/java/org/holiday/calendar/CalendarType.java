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

/**
 * The kind of institution or jurisdiction whose closures a {@link HolidayCalendar}
 * describes. The library keeps these strictly apart: a national calendar never
 * contains market-only closures, and vice versa.
 *
 * @since 2.2.0
 */
public enum CalendarType {

    /** Public holidays of a country. Coded by ISO 3166-1 alpha-2, e.g. {@code US}. */
    NATIONAL,

    /**
     * Settlement days of a currency's central bank or payment system.
     * Coded by ISO 4217, e.g. {@code USD}.
     */
    SETTLEMENT,

    /** Trading days of an exchange. Coded by ISO 10383 MIC, e.g. {@code XNYS}. */
    EXCHANGE;

    /**
     * Infer the type from the shape of a calendar code: two letters are a
     * country, three a currency, four an exchange MIC.
     *
     * @param code calendar code
     * @return inferred type
     * @throws IllegalArgumentException if the code is not 2, 3 or 4 characters long
     */
    public static CalendarType fromCode(String code) {
        if (code == null) throw new IllegalArgumentException("Calendar code cannot be null");
        return switch (code.length()) {
            case 2 -> NATIONAL;
            case 3 -> SETTLEMENT;
            case 4 -> EXCHANGE;
            default -> throw new IllegalArgumentException(
                "Cannot infer calendar type from code '" + code + "'");
        };
    }

}
