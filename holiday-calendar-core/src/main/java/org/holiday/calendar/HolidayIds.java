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

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import static java.util.Objects.requireNonNull;

/**
 * Utilities for the stable identifiers carried by every {@link Holiday}.
 *
 * <p>A holiday id is a lowercase, hyphen-separated slug such as
 * {@code new-years-day} or {@code eid-al-fitr}. It is unique within one
 * {@link HolidayCalendar} and is meant to stay the same across releases, so
 * that callers (for example API clients) can store it and refer back to it
 * even if the display name of the holiday is corrected later. When a
 * holiday's name changes, set its id explicitly with
 * {@link Holiday.HolidayBuilder#id(String)} to keep the old value.</p>
 *
 * <p>To refer to a holiday across calendars, combine the calendar code and the
 * holiday id with {@link #qualify(String, String)}, e.g. {@code US:new-years-day}.</p>
 *
 * @since 2.2.0
 */
public final class HolidayIds {

    /**
     * Format every holiday id must follow: one or more runs of lowercase ASCII
     * letters and digits, separated by single hyphens.
     */
    public static final String ID_FORMAT = "[a-z0-9]+(-[a-z0-9]+)*";

    /** Separator between calendar code and holiday id in a qualified id. */
    public static final char QUALIFIER_SEPARATOR = ':';

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern APOSTROPHES = Pattern.compile("['\u2019`]");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private HolidayIds() {}

    /**
     * Derive a holiday id from a holiday name: accents are removed,
     * apostrophes dropped, letters lowercased and every other run of
     * non-alphanumeric characters replaced by a single hyphen. For example
     * {@code "New Year's Day"} becomes {@code new-years-day} and
     * {@code "Fête nationale"} becomes {@code fete-nationale}.
     *
     * @param name holiday name
     * @return slug derived from the name
     * @throws IllegalArgumentException if the name has no ASCII letters or digits
     *         once accents are removed (for example a name written only in a
     *         non-Latin script); such holidays need an explicit id
     */
    public static String fromName(String name) {
        requireNonNull(name, "Argument 'name' cannot be null");
        String s = Normalizer.normalize(name, Normalizer.Form.NFKD);
        s = DIACRITICS.matcher(s).replaceAll("");
        s = APOSTROPHES.matcher(s).replaceAll("");
        s = s.toLowerCase(Locale.ROOT);
        s = NON_ALNUM.matcher(s).replaceAll("-");
        s = trimHyphens(s);
        if (s.isEmpty()) {
            throw new IllegalArgumentException(
                "Cannot derive a holiday id from name '" + name + "'; set one explicitly");
        }
        return s;
    }

    /**
     * Determine whether the given string is a well-formed holiday id.
     *
     * @param id candidate id
     * @return {@code true} if {@code id} is non-null and follows {@link #ID_FORMAT}
     */
    public static boolean isValid(String id) {
        if (id == null || id.isEmpty()) return false;
        char previous = '-';  // treat start as after a hyphen, so a leading hyphen fails
        for (int i = 0; i < id.length(); i++) {
            final char c = id.charAt(i);
            final boolean alnum = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
            if (!alnum && (c != '-' || previous == '-')) return false;
            previous = c;
        }
        return previous != '-';
    }

    /**
     * Check that the given string is a well-formed holiday id.
     *
     * @param id candidate id
     * @return the same id
     * @throws IllegalArgumentException if the id is not well formed
     */
    public static String requireValid(String id) {
        if (!isValid(id)) {
            throw new IllegalArgumentException(
                "Invalid holiday id '" + id + "'; must match " + ID_FORMAT);
        }
        return id;
    }

    /**
     * Build a calendar-qualified id, e.g. {@code US:new-years-day}.
     *
     * @param calendarCode code of the calendar, e.g. {@code US} or {@code XNYS}
     * @param holidayId id of a holiday on that calendar
     * @return qualified id
     */
    public static String qualify(String calendarCode, String holidayId) {
        requireNonNull(calendarCode, "Argument 'calendarCode' cannot be null");
        return calendarCode + QUALIFIER_SEPARATOR + requireValid(holidayId);
    }

    /**
     * Resolve the id a holiday should carry: the explicit id if one was
     * given, otherwise one derived from the name.
     */
    static String resolve(String explicitId, String name) {
        return explicitId != null ? requireValid(explicitId) : fromName(name);
    }

    private static String trimHyphens(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) == '-') start++;
        while (end > start && s.charAt(end - 1) == '-') end--;
        return s.substring(start, end);
    }

}
