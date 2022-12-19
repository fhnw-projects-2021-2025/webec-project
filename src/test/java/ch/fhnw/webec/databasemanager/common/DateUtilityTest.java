package ch.fhnw.webec.databasemanager.common;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DateUtilityTest {

    @Test
    public void testFormatDateTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.MARCH, 1, 23, 59);

        assertEquals("", DateUtility.formatDateTime(null));
        assertEquals("01.03.2022 23:59", DateUtility.formatDateTime(calendar.getTime()));
    }

    @Test
    public void testFormatDateOnly() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.MARCH, 1, 23, 59);

        assertEquals("", DateUtility.formatDateOnly(null));
        assertEquals("01.03.2022", DateUtility.formatDateOnly(calendar.getTime()));
    }
}
