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


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory for creation of {@link HolidayCalendar} objects.
 *
 * <p>Registered {@link HolidayCalendarService} providers are loaded once, when
 * the factory is constructed, using the context class loader of the
 * constructing thread.
 *
 * <p><strong>Thread safety:</strong> a factory is safe for use by multiple
 * threads, so one instance may be shared by an application. The
 * {@link HolidayCalendar} objects provided by this library are immutable and
 * thread-safe too. A custom {@code HolidayCalendarService} must be safe to call
 * from several threads, and so must any custom
 * {@link org.holiday.calendar.function.Observance} or
 * {@link org.holiday.calendar.function.DateRoll} used by its calendar.
 *
 * @author <a href="mailto:dave@holiday-calendar.org">Dave Joyce</a>
 */
public class HolidayCalendarFactory {

    // ServiceLoader is not thread-safe, so it is read only here, during construction
    private final List<HolidayCalendarService> services = ServiceLoader
            .load(HolidayCalendarService.class, Thread.currentThread().getContextClassLoader())
            .stream()
            .map(ServiceLoader.Provider::get)
            .toList();
    private final Map<String, HolidayCalendar> cache = new ConcurrentHashMap<>();

    /**
     * Create (or return cached) {@link HolidayCalendar} identified by the specified code.
     *
     * @param code short code identifier of desired holiday calendar
     * @return holiday calendar
     * @throws HolidayCalendarNotFoundException if code does not match any available
     *         holiday calendar
     */
    public HolidayCalendar create(String code) {
        return cache.computeIfAbsent(code, k -> getService(k).getHolidayCalendar());
    }

    /**
     * Get the {@link HolidayCalendarService} object that provides the
     * {@link HolidayCalendar} object identified by the specified code.
     *
     * @param code short code identifier of desired holiday calendar
     * @return holiday calendar service
     * @throws HolidayCalendarNotFoundException if code does not match any available
     *         holiday calendar service
     */
    public HolidayCalendarService getService(String code) {
        return services.stream()
                .filter(service -> service.isProvided(code))
                .findFirst()
                .orElseThrow(() -> new HolidayCalendarNotFoundException(code, listAvailableCodes()));
    }

    /**
     * List all calendar codes available from registered services.
     *
     * @return sorted list of available calendar codes
     */
    public List<String> listAvailableCodes() {
        return services.stream()
                .map(HolidayCalendarService::getCode)
                .filter(Objects::nonNull)
                .sorted()
                .toList();
    }

    /**
     * Returns the latest year for which the calendar identified by {@code code}
     * provides authoritative data, by delegating to
     * {@link HolidayCalendarService#dataValidThrough()} on the service that
     * provides that code.
     *
     * <p>An empty result means the calendar is fully algorithmic with no known
     * upper bound. A non-empty result means at least one holiday in the calendar
     * is backed by a lookup table that ends at the returned year; calculations
     * for later years will silently omit those holidays.
     *
     * @param code short code identifier of the desired holiday calendar
     * @return the last authoritative year, or {@link OptionalInt#empty()} if
     *         the calendar is fully algorithmic with no known upper bound
     * @throws HolidayCalendarNotFoundException if {@code code} does not match
     *         any registered service
     */
    public OptionalInt dataValidThrough(String code) {
        return getService(code).dataValidThrough();
    }

    /**
     * Get descriptive metadata (type, country, sources, data coverage) for the
     * calendar identified by {@code code}.
     *
     * @param code short code identifier of the desired holiday calendar
     * @return calendar metadata
     * @throws HolidayCalendarNotFoundException if {@code code} does not match
     *         any registered service
     * @since 2.2.0
     */
    public CalendarMetadata getMetadata(String code) {
        return getService(code).getMetadata();
    }

    /**
     * Get metadata for every available calendar, sorted by code.
     *
     * @return list of calendar metadata
     * @since 2.2.0
     */
    public List<CalendarMetadata> listMetadata() {
        return services.stream()
                .filter(service -> service.getCode() != null)
                .map(HolidayCalendarService::getMetadata)
                .sorted(Comparator.comparing(CalendarMetadata::code))
                .toList();
    }

}
