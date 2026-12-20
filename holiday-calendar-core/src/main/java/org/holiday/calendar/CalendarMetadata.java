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

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static java.util.Objects.requireNonNull;

/**
 * Descriptive information about a holiday calendar, suitable for listing the
 * calendars a deployment offers (for example in an API catalogue).
 *
 * @param code short code of the calendar, e.g. {@code US}, {@code USD}, {@code XNYS}
 * @param name human-readable name, e.g. "United States National Holidays"
 * @param type whether the calendar is national, settlement or exchange
 * @param countryCode ISO 3166-1 alpha-2 code of the country the calendar
 *        belongs to (note {@code GB} for the {@code UK} calendar), or
 *        {@code null} when it is not tied to one country (e.g. {@code EUR})
 * @param sources where the calendar's rules are documented; empty if unknown
 * @param dataValidThrough last year for which every holiday is backed by
 *        authoritative data; empty if the calendar is fully rule-based
 * @since 2.2.0
 */
public record CalendarMetadata(String code,
                               String name,
                               CalendarType type,
                               String countryCode,
                               List<URI> sources,
                               OptionalInt dataValidThrough) {

    public CalendarMetadata {
        requireNonNull(code, "Argument 'code' cannot be null");
        requireNonNull(name, "Argument 'name' cannot be null");
        requireNonNull(type, "Argument 'type' cannot be null");
        sources = sources == null ? List.of() : List.copyOf(sources);
        dataValidThrough = dataValidThrough == null ? OptionalInt.empty() : dataValidThrough;
    }

    /**
     * Get the country code as an {@link Optional}.
     *
     * @return ISO 3166-1 alpha-2 country code, or empty if the calendar is not
     *         tied to a single country
     */
    public Optional<String> country() {
        return Optional.ofNullable(countryCode);
    }

    /**
     * Determine whether the calendar has full data for the given year, i.e.
     * the year is not past {@link #dataValidThrough()}.
     *
     * @param year year to check
     * @return {@code true} if all holidays can be calculated for {@code year}
     */
    public boolean isDataComplete(int year) {
        return dataValidThrough.isEmpty() || year <= dataValidThrough.getAsInt();
    }

}
