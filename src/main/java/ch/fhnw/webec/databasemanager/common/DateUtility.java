package ch.fhnw.webec.databasemanager.common;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtility {

    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("dd.MM.yyyy HH:mm").format(date);
    }

    public static String formatDateOnly(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("dd.MM.yyyy").format(date);
    }
}
