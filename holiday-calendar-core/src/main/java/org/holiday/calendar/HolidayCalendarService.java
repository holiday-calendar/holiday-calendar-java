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
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Required behavior of a service which provides the {@link HolidayCalendar}
 * object assigned to a unique <em>code</em> identifier.
 *
 * @author <a href="mailto:dave@holiday-calendar.org">Dave Joyce</a>
 */
public interface HolidayCalendarService {

    /**
     * Determine if this service provides the {@link HolidayCalendar} for the
     * specified code.
     *
     * @param code short code identifier of desired holiday calendar
     * @return true if this service provides the holiday calendar for the given
     *         code, false otherwise
     */
    boolean isProvided(String code);

    /**
     * Get the holiday calendar object provided by this service.
     *
     * @return holiday calendar object
     */
    HolidayCalendar getHolidayCalendar();

    /**
     * Get the short code identifier for the holiday calendar provided by this service.
     * Returns {@code null} if not implemented.
     *
     * @return short code identifier, e.g. "US", "UK"
     */
    default String getCode() {
        return null;
    }

    /**
     * Get the human-readable name of the region for this holiday calendar.
     * Returns {@code null} if not implemented.
     *
     * @return region name, e.g. "United States National Holidays"
     */
    default String getRegion() {
        return null;
    }

    /**
     * Returns the latest year for which this service provides authoritative
     * holiday data for <em>all</em> lookup-table-backed holidays in this calendar.
     *
     * <p>An empty result indicates that every holiday in this calendar is
     * computed algorithmically and therefore has no known upper bound &mdash; all
     * years are equally authoritative (e.g. Easter-based or nth-weekday rules).
     *
     * <p>A non-empty result indicates that one or more holidays are backed by a
     * finite, officially-gazetted lookup table. The returned value is the last
     * year for which all such tables have been populated. For years beyond this
     * value, {@link HolidayCalendar#calculate(int)} will silently omit those
     * holidays without throwing an exception. This method is an advisory signal
     * only &mdash; it does not alter {@code calculate()} behaviour. Callers that
     * require complete data should verify that the requested year does not
     * exceed this bound before invoking {@code calculate()}.
     *
     * <p>Implementations backed by lookup tables <strong>must</strong> override
     * this method and return {@code OptionalInt.of(lastTableYear)}, where
     * {@code lastTableYear} is the minimum of the last year covered by each
     * individual lookup table in the calendar. Subclasses of
     * {@link AbstractHolidayCalendarService} that use lookup tables should
     * override this method accordingly.
     *
     * @return the last year for which data is fully authoritative, or
     *         {@link OptionalInt#empty()} if the calendar is fully algorithmic
     *         with no known upper bound
     */
    default OptionalInt dataValidThrough() {
        return OptionalInt.empty();
    }

    /**
     * Base URL of the per-calendar reference documents, which list the
     * primary sources each calendar was checked against.
     *
     * @since 2.2.0
     */
    String REFERENCE_DOC_BASE_URL =
        "https://github.com/holiday-calendar/holiday-calendar-java/blob/develop/docs/calendars/";

    /**
     * Get the kind of calendar provided by this service. The default infers it
     * from the length of {@link #getCode()}: 2 letters national, 3 letters
     * settlement (currency), 4 letters exchange (MIC).
     *
     * @return calendar type
     * @throws IllegalStateException if the code is missing or its type cannot be inferred
     * @since 2.2.0
     */
    default CalendarType getCalendarType() {
        final String code = getCode();
        if (code == null) throw new IllegalStateException("Service has no code: " + getClass().getName());
        return CalendarType.fromCode(code);
    }

    /**
     * Get the ISO 3166-1 alpha-2 code of the country this calendar belongs to.
     * The default derives it from {@link #getCode()}: a national code is used
     * as is (except {@code UK}, which maps to {@code GB}), and a currency code
     * gives its first two letters (except {@code EUR}, which is not tied to a
     * country). Exchange calendars must override this method.
     *
     * @return country code, or empty if the calendar is not tied to one country
     * @since 2.2.0
     */
    default Optional<String> getCountryCode() {
        final String code = getCode();
        if (code == null) return Optional.empty();
        final String upper = code.toUpperCase(Locale.ROOT);
        return switch (getCalendarType()) {
            case NATIONAL -> Optional.of("UK".equals(upper) ? "GB" : upper);
            case SETTLEMENT -> "EUR".equals(upper) ? Optional.empty() : Optional.of(upper.substring(0, 2));
            case EXCHANGE -> Optional.empty();
        };
    }

    /**
     * Get the documents describing where this calendar's rules come from. The
     * default returns this project's reference page for the calendar, which
     * in turn cites the official sources.
     *
     * @return list of source documents; may be empty
     * @since 2.2.0
     */
    default List<URI> getSources() {
        final String code = getCode();
        return code == null ? List.of() : List.of(URI.create(REFERENCE_DOC_BASE_URL + code + ".md"));
    }

    /**
     * Get descriptive metadata for the calendar provided by this service.
     *
     * @return calendar metadata
     * @since 2.2.0
     */
    default CalendarMetadata getMetadata() {
        return new CalendarMetadata(getCode(), getRegion(), getCalendarType(),
            getCountryCode().orElse(null), getSources(), dataValidThrough());
    }

}
