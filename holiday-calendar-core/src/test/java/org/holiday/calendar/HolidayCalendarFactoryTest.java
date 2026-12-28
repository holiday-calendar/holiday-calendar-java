package org.holiday.calendar;

import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.*;

public class HolidayCalendarFactoryTest {

    private static final String CODE = "EXAMPLE";
    private static final String INVALID_CODE = "BAD";

    private static final List<String> CONCURRENT_CODES = List.of("AA", "BB", "CC", "DD", "EE", "FF", "GG", "HH");
    private static final int CONCURRENT_ROUNDS = 200;

    @Test
    public void testCreate() {
        HolidayCalendarFactory factory = new HolidayCalendarFactory();
        HolidayCalendar calendar = factory.create(CODE);
        assertNotNull(calendar);
        assertEquals(calendar.getCode(), CODE);
        assertEquals(calendar.getHolidays().size(), 2);
    }

    @Test(expectedExceptions = HolidayCalendarNotFoundException.class)
    public void testCreateInvalidCodeThrowsException() {
        HolidayCalendarFactory factory = new HolidayCalendarFactory();
        factory.create(INVALID_CODE);
        fail("Expected HolidayCalendarNotFoundException to be thrown for code " + INVALID_CODE);
    }

    @Test
    public void testListAvailableCodes() {
        HolidayCalendarFactory factory = new HolidayCalendarFactory();
        List<String> codes = factory.listAvailableCodes();
        assertNotNull(codes);
        assertTrue(codes.contains(CODE));
    }

    @Test
    public void testDataValidThroughAlgorithmicCalendarReturnsEmpty() {
        HolidayCalendarFactory factory = new HolidayCalendarFactory();
        OptionalInt result = factory.dataValidThrough(CODE);
        assertFalse(result.isPresent(),
            "Fully algorithmic calendar should return OptionalInt.empty() from dataValidThrough()");
    }

    @Test(expectedExceptions = HolidayCalendarNotFoundException.class)
    public void testDataValidThroughInvalidCodeThrowsException() {
        HolidayCalendarFactory factory = new HolidayCalendarFactory();
        factory.dataValidThrough(INVALID_CODE);
        fail("Expected HolidayCalendarNotFoundException to be thrown for code " + INVALID_CODE);
    }

    @Test
    public void testNewFactoryIsSafeForConcurrentUse() throws Exception {
        final Thread current = Thread.currentThread();
        final ClassLoader original = current.getContextClassLoader();
        final ClassLoader providers = concurrentProviders(original);
        final int threads = CONCURRENT_CODES.size();
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            for (int round = 0; round < CONCURRENT_ROUNDS; round++) {
                // The factory captures the context class loader when constructed
                current.setContextClassLoader(providers);
                final HolidayCalendarFactory factory = new HolidayCalendarFactory();
                current.setContextClassLoader(original);

                final CyclicBarrier start = new CyclicBarrier(threads);
                final List<Future<?>> results = new ArrayList<>(threads);
                for (int i = 0; i < threads; i++) {
                    final int worker = i;
                    results.add(executor.submit(() -> {
                        start.await(10, TimeUnit.SECONDS);
                        useFactory(factory, worker);
                        return null;
                    }));
                }
                for (Future<?> result : results) {
                    result.get(30, TimeUnit.SECONDS);
                }
            }
        } finally {
            current.setContextClassLoader(original);
            executor.shutdownNow();
        }
    }

    /** Make each kind of call first on some thread, so each one races the others. */
    private static void useFactory(HolidayCalendarFactory factory, int worker) {
        final String code = CONCURRENT_CODES.get(worker);
        for (int call = 0; call < 3; call++) {
            switch ((worker + call) % 3) {
                case 0 -> assertEquals(factory.create(code).getCode(), code);
                case 1 -> assertEquals(factory.getMetadata(code).code(), code);
                default -> assertEquals(factory.listAvailableCodes(), CONCURRENT_CODES);
            }
        }
        assertEquals(factory.listMetadata().stream().map(CalendarMetadata::code).toList(), CONCURRENT_CODES);
    }

    /** A class loader which registers only the providers nested in this test. */
    private static ClassLoader concurrentProviders(ClassLoader parent) {
        return new ClassLoader(parent) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (name.equals("META-INF/services/" + HolidayCalendarService.class.getName())) {
                    return Collections.enumeration(List.of(
                        HolidayCalendarFactoryTest.class.getResource("concurrent-providers.txt")));
                }
                return super.getResources(name);
            }
        };
    }

    private static class ConcurrentProvider extends AbstractHolidayCalendarService {
        ConcurrentProvider(String code) {
            super(code, code + " Holidays");
        }

        @Override
        public HolidayCalendar getHolidayCalendar() {
            return HolidayCalendar.builder().code(getCode()).name(getRegion()).build();
        }
    }

    public static final class AA extends ConcurrentProvider {
        public AA() { super("AA"); }
    }

    public static final class BB extends ConcurrentProvider {
        public BB() { super("BB"); }
    }

    public static final class CC extends ConcurrentProvider {
        public CC() { super("CC"); }
    }

    public static final class DD extends ConcurrentProvider {
        public DD() { super("DD"); }
    }

    public static final class EE extends ConcurrentProvider {
        public EE() { super("EE"); }
    }

    public static final class FF extends ConcurrentProvider {
        public FF() { super("FF"); }
    }

    public static final class GG extends ConcurrentProvider {
        public GG() { super("GG"); }
    }

    public static final class HH extends ConcurrentProvider {
        public HH() { super("HH"); }
    }

}
