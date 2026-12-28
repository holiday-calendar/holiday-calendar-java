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

import org.holiday.calendar.function.DateRoll;

import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.Objects.requireNonNull;

/**
 * A named collection of {@link Holiday holidays} observed within a single
 * calendar year. An instance of this class defines the days on which
 * activities may not occur.
 *
 * @author <a href="mailto:dave@holiday-calendar.org">Dave Joyce</a>
 */
public class HolidayCalendar {

    /**
     * Default 'empty' {@link DateRoll date rolling} behavior.
     */
    public static final DateRoll NO_ROLL = dateToRoll -> dateToRoll;

    /**
     * Default {@link DayOfWeek days of week} that constitute the 'standard'
     * weekend worldwide.
     */
    public static final Set<DayOfWeek> STANDARD_WEEKEND =
        Collections.unmodifiableSet(new HashSet<>(Arrays.asList(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)));

    private static final String DATE_NOT_NULL = "Argument 'date' cannot be null";

    private final String code;
    private final String name;
    private final DateRoll dateRoll;
    private final Set<DayOfWeek> weekendDays;
    private final Set<Holiday> holidays;

    /**
     * Lazily populated cache of observed holiday dates by nominal year, used
     * by the business day methods. Safe because instances are immutable.
     */
    private final Map<Integer, Map<LocalDate, List<HolidayDate>>> observedByYear = new ConcurrentHashMap<>();

    /**
     * Construct a new holiday calendar object.
     *
     * @param code short text code symbol by which this calendar may be located
     * @param name name of this holiday calendar object
     * @param dateRoll date rolling behavior to be employed by this holiday calendar
     * @param weekendDays days of the week to be treated as the weekend
     * @param holidays set of {@link Holiday} objects to be observed
     */
    public HolidayCalendar(String code,
                           String name,
                           DateRoll dateRoll,
                           Set<DayOfWeek> weekendDays,
                           Set<Holiday> holidays) {
        this.code = requireNonNull(code, "Argument 'code' cannot be null");
        this.name = requireNonNull(name, "Argument 'name' cannot be null");
        this.dateRoll = dateRoll != null ? dateRoll : NO_ROLL;

        Set<DayOfWeek> wd = new HashSet<>();
        if (weekendDays == null || weekendDays.isEmpty()) {
            wd.addAll(STANDARD_WEEKEND);
        } else {
            weekendDays.stream().filter(Objects::nonNull).forEach(wd::add);
        }
        this.weekendDays = Collections.unmodifiableSet(wd);

        Set<Holiday> h = new HashSet<>();
        if (holidays != null) {
            holidays.stream().filter(Objects::nonNull).forEach(h::add);
        }
        this.holidays = Collections.unmodifiableSet(h);
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    public static HolidayCalendarBuilder builder() {
        return new HolidayCalendarBuilder();
    }

    public static class HolidayCalendarBuilder {
        private String code;
        private String name;
        private DateRoll dateRoll;
        private final Set<DayOfWeek> weekendDays = new HashSet<>();
        private final Set<Holiday> holidays = new HashSet<>();

        HolidayCalendarBuilder() {}

        public HolidayCalendarBuilder code(String code) {
            this.code = code;
            return this;
        }

        public HolidayCalendarBuilder name(String name) {
            this.name = name;
            return this;
        }

        public HolidayCalendarBuilder dateRoll(DateRoll dateRoll) {
            this.dateRoll = dateRoll;
            return this;
        }

        public HolidayCalendarBuilder weekendDay(DayOfWeek day) {
            if (day != null) this.weekendDays.add(day);
            return this;
        }

        public HolidayCalendarBuilder weekendDays(Collection<DayOfWeek> days) {
            if (days != null) days.stream().filter(Objects::nonNull).forEach(this.weekendDays::add);
            return this;
        }

        public HolidayCalendarBuilder clearWeekendDays() {
            this.weekendDays.clear();
            return this;
        }

        public HolidayCalendarBuilder holiday(Holiday holiday) {
            if (holiday != null) this.holidays.add(holiday);
            return this;
        }

        public HolidayCalendarBuilder holidays(Collection<Holiday> holidays) {
            if (holidays != null) holidays.stream().filter(Objects::nonNull).forEach(this.holidays::add);
            return this;
        }

        public HolidayCalendarBuilder clearHolidays() {
            this.holidays.clear();
            return this;
        }

        public HolidayCalendar build() {
            return new HolidayCalendar(code, name, dateRoll, weekendDays, holidays);
        }
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String getCode() { return code; }

    public String getName() { return name; }

    public DateRoll getDateRoll() { return dateRoll; }

    /**
     * Get holidays observed on this calendar.
     *
     * @return unmodifiable set of {@link Holiday} objects
     */
    public Set<Holiday> getHolidays() { return holidays; }

    /**
     * Get weekend days recognized by this calendar.
     *
     * @return unmodifiable set of weekend {@link DayOfWeek days}
     */
    public Set<DayOfWeek> getWeekendDays() { return weekendDays; }

    // -------------------------------------------------------------------------
    // Weekend detection
    // -------------------------------------------------------------------------

    /**
     * Determine if the given instant, in the specified time zone, falls on
     * the weekend as defined by this holiday calendar.
     */
    public boolean isWeekend(final Instant instant, final ZoneId zoneId) {
        final DayOfWeek weekDay = requireNonNull(instant, "Argument 'instant' cannot be null")
                                  .atZone(requireNonNull(zoneId, "Argument 'zoneId' cannot be null"))
                                  .getDayOfWeek();
        return weekendDays.contains(weekDay);
    }

    /**
     * Determine if the given instant, in UTC standard time, falls on
     * the weekend as defined by this holiday calendar.
     */
    public boolean isWeekendUTC(final Instant instant) {
        return isWeekend(instant, ZoneOffset.UTC.normalized());
    }

    /**
     * Determine if the given date, in the specified time zone, falls on the
     * weekend as defined by this holiday calendar.
     */
    public boolean isWeekend(final Date date, final TimeZone timeZone) {
        return isWeekend(requireNonNull(date, DATE_NOT_NULL).toInstant(),
                         requireNonNull(timeZone, "Argument 'timeZone' cannot be null").toZoneId());
    }

    /**
     * Determine if the given date, in UTC standard time, falls on the weekend
     * as defined by this holiday calendar.
     */
    public boolean isWeekendUTC(final Date date) {
        return isWeekend(date, TimeZone.getTimeZone(ZoneOffset.UTC.normalized()));
    }

    // -------------------------------------------------------------------------
    // Holiday calculation
    // -------------------------------------------------------------------------

    /**
     * Calculate the dates of the holidays on this calendar for the specified
     * year. The {@link HolidayDate dates} returned by this method are
     * adjusted according to the date rolling behavior of this calendar.
     *
     * <p><strong>Breaking change (since 2.0.0):</strong> this method excludes
     * {@link EarlyCloseHoliday} entries. In 1.x, early-close (half-day) holidays
     * were returned alongside full closures; callers upgrading from 1.x that
     * relied on seeing early closes here must additionally call
     * {@link #calculateEarlyCloses(int)}. For example, to retrieve both regular
     * and early-close holidays for a year:
     * <pre>{@code
     * List<HolidayDate> fullClosures = calendar.calculate(2026);
     * List<HolidayDate> earlyCloses = calendar.calculateEarlyCloses(2026);
     * }</pre>
     *
     * @param year Common Era (CE) year for which to obtain holiday dates
     * @return chronologically-sorted list of observed holiday dates, excluding
     *         {@link EarlyCloseHoliday} entries
     * @see #calculateEarlyCloses(int)
     * @see #hasEarlyCloses()
     */
    public List<HolidayDate> calculate(int year) {
        return holidays.stream()
            .filter(holiday -> !(holiday instanceof EarlyCloseHoliday))
            .<HolidayDate>mapMulti((holiday, sink) ->
                holiday.dateForYear(year).ifPresent(date -> {
                    LocalDate observed = holiday.isRollable() && weekendDays.contains(date.getDayOfWeek())
                        ? dateRoll.rollToObservedDate(date)
                        : date;
                    sink.accept(new HolidayDate(holiday, observed));
                })
            )
            .sorted(Comparator.comparing(HolidayDate::getDate))
            .toList();
    }

    /**
     * Calculate the dates of the early-close (partial trading day) holidays on
     * this calendar for the specified year. Only {@link EarlyCloseHoliday}
     * instances are considered; these are inherently non-rollable, so no date
     * rolling is applied.
     *
     * <p>A full closure wins over an early close: an early close is left out if
     * any holiday on this calendar is observed on the same date (see
     * {@link #holidaysOn(LocalDate)}). This includes a holiday that date
     * rolling moved onto that date, even from the previous or following year.
     * No date is therefore returned for both an early close and a full
     * closure.</p>
     *
     * <p>Early closes are deliberately excluded from {@link #calculate(int)} and
     * are reported exclusively by this method. Each returned {@link HolidayDate}
     * wraps an {@link EarlyCloseHoliday}, whose {@link EarlyCloseHoliday#getCloseTime()}
     * and {@link EarlyCloseHoliday#getZoneId()} give the local trading-halt time —
     * for example, the ASX (Australia) calendar reports a 14:10 {@code Australia/Sydney}
     * close on Christmas Eve, while NYSE reports a 13:00 {@code America/New_York}
     * close on the day after Thanksgiving:
     * <pre>{@code
     * for (HolidayDate hd : calendar.calculateEarlyCloses(2026)) {
     *     EarlyCloseHoliday h = (EarlyCloseHoliday) hd.holiday();
     *     System.out.printf("%s: %s closes at %s %s%n",
     *         hd.getDate(), h.getName(), h.getCloseTime(), h.getZoneId());
     * }
     * }</pre>
     *
     * @param year Common Era (CE) year for which to obtain early-close dates
     * @return chronologically-sorted list of early-close holiday dates, excluding
     *         those on which a full closure is observed
     * @see EarlyCloseHoliday
     * @see #calculate(int)
     * @see #hasEarlyCloses()
     */
    public List<HolidayDate> calculateEarlyCloses(int year) {
        return holidays.stream()
            .filter(EarlyCloseHoliday.class::isInstance)
            .<HolidayDate>mapMulti((holiday, sink) ->
                holiday.dateForYear(year).ifPresent(date -> sink.accept(new HolidayDate(holiday, date)))
            )
            .filter(earlyClose -> !isHoliday(earlyClose.getDate()))
            .sorted(Comparator.comparing(HolidayDate::getDate))
            .toList();
    }

    /**
     * Determine whether this calendar has any {@link EarlyCloseHoliday}
     * entries configured. This is a cheap, year-independent check that lets
     * callers branch without invoking {@link #calculateEarlyCloses(int)}. It
     * reports what is configured, so that method may still return an empty list
     * for a year in which full closures displace every early close.
     *
     * @return {@code true} if this calendar has at least one early-close holiday
     * @see #calculateEarlyCloses(int)
     */
    public boolean hasEarlyCloses() {
        return holidays.stream().anyMatch(EarlyCloseHoliday.class::isInstance);
    }

    /**
     * Calculate the dates of the holidays on this calendar for each year in
     * the specified range, returning all results as a single chronologically-
     * sorted list.
     *
     * <p>The {@link HolidayDate dates} returned are adjusted according to the
     * date rolling behavior of this calendar. Note that a rolled date may fall
     * outside the nominal year range (e.g. a Dec 31 holiday rolled forward to
     * Jan 1 of the following year).</p>
     *
     * <p>Passing {@code fromYear == toYear} is legal and returns the same result
     * as {@link #calculate(int)}.</p>
     *
     * @param fromYear first Common Era (CE) year in the range (inclusive)
     * @param toYear   last Common Era (CE) year in the range (inclusive)
     * @return chronologically-sorted list of observed holiday dates across all
     *         years in {@code [fromYear, toYear]}
     * @throws IllegalArgumentException if {@code fromYear > toYear}
     * @see #calculate(int)
     */
    public List<HolidayDate> calculate(int fromYear, int toYear) {
        if (fromYear > toYear) {
            throw new IllegalArgumentException(
                "fromYear (" + fromYear + ") must not be greater than toYear (" + toYear + ")");
        }
        return IntStream.rangeClosed(fromYear, toYear)
            .mapToObj(this::calculate)
            .flatMap(List::stream)
            .sorted(Comparator.comparing(HolidayDate::getDate))
            .toList();
    }

    /**
     * Calculate the dates of the holidays on this calendar for each year in
     * the specified range, returning results grouped by year.
     *
     * <p>The map contains an entry for every year in {@code [fromYear, toYear]}
     * inclusive — years with no holidays map to an empty list (dense representation).
     * Each list is chronologically sorted. The map itself is ordered by ascending year.</p>
     *
     * <p>Note: the year key is the <em>nominal</em> year used for calculation.
     * A rolled date may have a {@link HolidayDate#getDate()} whose year differs
     * from the map key.</p>
     *
     * <p>Passing {@code fromYear == toYear} is legal.</p>
     *
     * @param fromYear first Common Era (CE) year in the range (inclusive)
     * @param toYear   last Common Era (CE) year in the range (inclusive)
     * @return map of nominal year to chronologically-sorted observed holiday dates,
     *         ordered by ascending year; all years in the range are present as keys
     * @throws IllegalArgumentException if {@code fromYear > toYear}
     * @see #calculate(int)
     */
    public Map<Integer, List<HolidayDate>> calculateByYear(int fromYear, int toYear) {
        if (fromYear > toYear) {
            throw new IllegalArgumentException(
                "fromYear (" + fromYear + ") must not be greater than toYear (" + toYear + ")");
        }
        return IntStream.rangeClosed(fromYear, toYear)
            .boxed()
            .collect(Collectors.toMap(
                year -> year,
                    this::calculate,
                (a, b) -> a,
                TreeMap::new
            ));
    }

    // -------------------------------------------------------------------------
    // Business days (since 2.2.0)
    // -------------------------------------------------------------------------

    /**
     * Upper bound on consecutive non-business days searched before giving up,
     * which guards against calendars on which no business day can ever occur.
     */
    static final int MAX_CONSECUTIVE_NON_BUSINESS_DAYS = 366;

    /**
     * Determine if the given date falls on the weekend as defined by this
     * holiday calendar.
     *
     * @param date date to check
     * @return {@code true} if the day of week of {@code date} is a weekend day
     * @since 2.2.0
     */
    public boolean isWeekend(final LocalDate date) {
        return weekendDays.contains(requireNonNull(date, DATE_NOT_NULL).getDayOfWeek());
    }

    /**
     * Get the holidays <em>observed</em> on the given date, i.e. after date
     * rolling. A holiday whose nominal date falls on a weekend and is rolled to
     * a weekday is reported on the weekday, not on the weekend day. Early
     * closes are not included (see {@link #calculateEarlyCloses(int)}).
     *
     * @param date date to check
     * @return list of holidays observed on {@code date}; empty if none
     * @since 2.2.0
     */
    public List<HolidayDate> holidaysOn(final LocalDate date) {
        requireNonNull(date, DATE_NOT_NULL);
        // A rolled date may cross a year boundary (e.g. Jan 1 on a Saturday
        // observed on Dec 31 of the previous year), so look at both neighbours.
        final int year = date.getYear();
        List<HolidayDate> result = null;
        for (int y = year - 1; y <= year + 1; y++) {
            final List<HolidayDate> found = observedDates(y).get(date);
            if (found != null) {
                if (result == null) result = new ArrayList<>(found.size());
                result.addAll(found);
            }
        }
        return result == null ? List.of() : List.copyOf(result);
    }

    /**
     * Determine if a holiday is observed on the given date (after date
     * rolling). Early closes do not count as holidays here.
     *
     * @param date date to check
     * @return {@code true} if at least one holiday is observed on {@code date}
     * @since 2.2.0
     */
    public boolean isHoliday(final LocalDate date) {
        return !holidaysOn(date).isEmpty();
    }

    /**
     * Determine if the given date is a business day: neither a weekend day nor
     * a day on which a holiday is observed. Early-close days are business days.
     *
     * @param date date to check
     * @return {@code true} if {@code date} is a business day on this calendar
     * @since 2.2.0
     */
    public boolean isBusinessDay(final LocalDate date) {
        return !isWeekend(date) && !isHoliday(date);
    }

    /**
     * Get the first business day strictly after the given date.
     *
     * @param date starting date (need not be a business day)
     * @return next business day after {@code date}
     * @throws IllegalStateException if no business day exists within
     *         {@value #MAX_CONSECUTIVE_NON_BUSINESS_DAYS} days
     * @since 2.2.0
     */
    public LocalDate nextBusinessDay(final LocalDate date) {
        return step(requireNonNull(date, DATE_NOT_NULL), 1);
    }

    /**
     * Get the last business day strictly before the given date.
     *
     * @param date starting date (need not be a business day)
     * @return previous business day before {@code date}
     * @throws IllegalStateException if no business day exists within
     *         {@value #MAX_CONSECUTIVE_NON_BUSINESS_DAYS} days
     * @since 2.2.0
     */
    public LocalDate previousBusinessDay(final LocalDate date) {
        return step(requireNonNull(date, DATE_NOT_NULL), -1);
    }

    /**
     * Get the given date if it is a business day, otherwise the next business
     * day after it (the "following" business day convention).
     *
     * @param date date to adjust
     * @return {@code date} or the first business day after it
     * @since 2.2.0
     */
    public LocalDate nextOrSameBusinessDay(final LocalDate date) {
        return isBusinessDay(date) ? date : nextBusinessDay(date);
    }

    /**
     * Get the given date if it is a business day, otherwise the last business
     * day before it (the "preceding" business day convention).
     *
     * @param date date to adjust
     * @return {@code date} or the last business day before it
     * @since 2.2.0
     */
    public LocalDate previousOrSameBusinessDay(final LocalDate date) {
        return isBusinessDay(date) ? date : previousBusinessDay(date);
    }

    /**
     * Move the given date by a number of business days. The start date itself
     * is never counted: {@code addBusinessDays(d, 1)} is the same as
     * {@link #nextBusinessDay(LocalDate) nextBusinessDay(d)}, and a negative
     * count moves backwards. A count of zero returns {@code date} unchanged,
     * even if it is not a business day; combine with
     * {@link #nextOrSameBusinessDay(LocalDate)} if it should be adjusted.
     *
     * <p>For any business day {@code d},
     * {@code businessDaysBetween(d, addBusinessDays(d, n)) == n}.</p>
     *
     * @param date starting date (need not be a business day)
     * @param businessDays number of business days to move; may be negative
     * @return the resulting date
     * @throws IllegalStateException if no business day exists within
     *         {@value #MAX_CONSECUTIVE_NON_BUSINESS_DAYS} days
     * @since 2.2.0
     */
    public LocalDate addBusinessDays(final LocalDate date, final int businessDays) {
        LocalDate result = requireNonNull(date, DATE_NOT_NULL);
        final int direction = Integer.signum(businessDays);
        for (int i = 0; i != businessDays; i += direction) {
            result = step(result, direction);
        }
        return result;
    }

    /**
     * Count the business days in the half-open range {@code [startInclusive, endExclusive)}.
     * If {@code endExclusive} is before {@code startInclusive}, the result is
     * the negated count of business days in {@code [endExclusive, startInclusive)}.
     *
     * @param startInclusive first date of the range
     * @param endExclusive day after the last date of the range
     * @return number of business days in the range, negative if the range is reversed
     * @since 2.2.0
     */
    public int businessDaysBetween(final LocalDate startInclusive, final LocalDate endExclusive) {
        requireNonNull(startInclusive, "Argument 'startInclusive' cannot be null");
        requireNonNull(endExclusive, "Argument 'endExclusive' cannot be null");
        final boolean reversed = endExclusive.isBefore(startInclusive);
        final LocalDate from = reversed ? endExclusive : startInclusive;
        final LocalDate to = reversed ? startInclusive : endExclusive;
        int count = 0;
        for (LocalDate d = from; d.isBefore(to); d = d.plusDays(1)) {
            if (isBusinessDay(d)) count++;
        }
        return reversed ? -count : count;
    }

    private LocalDate step(final LocalDate from, final int direction) {
        LocalDate d = from;
        for (int i = 0; i < MAX_CONSECUTIVE_NON_BUSINESS_DAYS; i++) {
            d = d.plusDays(direction);
            if (isBusinessDay(d)) return d;
        }
        throw new IllegalStateException("No business day found within " + MAX_CONSECUTIVE_NON_BUSINESS_DAYS
            + " days " + (direction > 0 ? "after " : "before ") + from + " on calendar " + code);
    }

    private Map<LocalDate, List<HolidayDate>> observedDates(final int year) {
        return observedByYear.computeIfAbsent(year, y -> calculate(y).stream()
            .collect(Collectors.groupingBy(HolidayDate::getDate,
                Collectors.collectingAndThen(Collectors.toList(), List::copyOf))));
    }

    // -------------------------------------------------------------------------
    // Merge
    // -------------------------------------------------------------------------

    /**
     * Merge the given {@code HolidayCalendar} object with this one.
     *
     * @param other holiday calendar to be merged
     * @return union of this holiday calendar and the specified calendar
     */
    public HolidayCalendar merge(final HolidayCalendar other) {
        if (null == other || this == other || this.equals(other)) return this;
        final String mergedCode = this.code + "/" + other.getCode();
        final String mergedName = this.name + " + " + other.getName();
        final DateRoll combinedDateRoll = d -> this.dateRoll.rollToObservedDate(other.getDateRoll().rollToObservedDate(d));
        final Set<DayOfWeek> mergedWeekendDays = new HashSet<>(this.weekendDays);
        mergedWeekendDays.addAll(other.getWeekendDays());
        final Set<Holiday> mergedHolidays = new HashSet<>(this.holidays);
        mergedHolidays.addAll(other.getHolidays());
        return new HolidayCalendar(mergedCode, mergedName, combinedDateRoll, mergedWeekendDays, mergedHolidays);
    }

    @Override
    public String toString() {
        return "HolidayCalendar[code='" + code + "', name='" + name + "']";
    }

}
