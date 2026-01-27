package com.example.identityService.ultil;

import java.time.LocalDateTime;

public class DateTimeUtil {

    public static LocalDateTime today() {
        return LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    public static LocalDateTime startOfMonth() {
        return LocalDateTime.now().withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    public static LocalDateTime endOfMonth() {
        LocalDateTime now = LocalDateTime.now();
        return now.withDayOfMonth(now.toLocalDate().lengthOfMonth())
                .withHour(23).withMinute(59).withSecond(59);
    }
}
