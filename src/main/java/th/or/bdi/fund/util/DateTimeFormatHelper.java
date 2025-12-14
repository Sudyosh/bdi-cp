package th.or.bdi.fund.util;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.chrono.ThaiBuddhistChronology;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateTimeFormatHelper {

    public static DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            .withLocale(new Locale("th"))
            .withChronology(ThaiBuddhistChronology.INSTANCE);

    public static DateTimeFormatter documentDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")
            .withLocale(new Locale("th"))
            .withChronology(ThaiBuddhistChronology.INSTANCE);

    public static String formatDate(java.sql.Date date) {
        if (date == null) {
            return "วันที่ไม่ถูกต้อง";
        }

        LocalDate localDate = date.toLocalDate();

        return format.format(localDate);
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return format.format(date);
    }

    public static Integer convertToEraYear(Integer year) {
        var t = year + 543;
        return t;
    }

    public static LocalDate convertTimestampToLocalDate(Timestamp timestamp) {
        Instant instant = timestamp.toInstant();
        LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate;
    }
}
