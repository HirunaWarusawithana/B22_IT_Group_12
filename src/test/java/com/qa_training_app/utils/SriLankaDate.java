package com.qa_training_app.utils;

import java.time.LocalDate;
import java.time.ZoneId;

/** The application uses Sri Lanka days in its date filters (SRS v2.2, section 4.9). */
public final class SriLankaDate {

    private SriLankaDate() {
    }

    /** Today in Sri Lanka in the format yyyy-MM-dd, also when the computer is in another time zone. */
    public static String today() {
        return LocalDate.now(ZoneId.of("Asia/Colombo")).toString();
    }
}
