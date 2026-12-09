package org.example;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DateDemo {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 6, 15);
        LocalTime time = LocalTime.of(14, 30);
        LocalDateTime dateTime = LocalDateTime.of(2024, 6, 15, 14, 30);
        ZonedDateTime zoned = ZonedDateTime.of(dateTime, ZoneId.of("Europe/Warsaw"));
        OffsetDateTime withOffset = OffsetDateTime.of(dateTime, ZoneOffset.of("+02:00"));
        Instant instant = Instant.now();

        Duration duration = Duration.ofHours(2);
        Period period = Period.ofMonths(3);


        System.out.println(date);
        LocalDate today = LocalDate.now();
        System.out.println(today);
        LocalDate withEnum = LocalDate.of(1990, Month.JUNE, 15);
        LocalDate parsed = LocalDate.parse("2024-01-15");


        date.getYear();
        date.getMonth();
        date.getDayOfMonth(); // 15
        System.out.println(date.getDayOfWeek());
        date.getDayOfYear();
        date.lengthOfMonth();
        date.lengthOfYear();
        date.isLeapYear();

        date.plusDays(1);
        date.plusWeeks(1);
        date.plusMonths(1);
        date.plusYears(1);

        System.out.println(date.withDayOfMonth(1));
        System.out.println(date.withMonth(1));
        System.out.println(date.withYear(2026));
        System.out.println(date.withDayOfYear(date.lengthOfYear()));


        System.out.println(date.with(TemporalAdjusters.firstDayOfMonth()));
        System.out.println(date.with(TemporalAdjusters.lastDayOfMonth()));
        System.out.println(date.with(TemporalAdjusters.firstDayOfNextMonth()));
        System.out.println(date.with(TemporalAdjusters.next(DayOfWeek.FRIDAY)));
        System.out.println(date.with(TemporalAdjusters.previous(DayOfWeek.FRIDAY)));
        System.out.println(date.with(TemporalAdjusters.firstInMonth(DayOfWeek.FRIDAY)));
        System.out.println(date.with(TemporalAdjusters.lastInMonth(DayOfWeek.FRIDAY)));


        System.out.println(date.isBefore(today));
        System.out.println(date.isAfter(today));
        System.out.println(date.isEqual(today));
        System.out.println(date.compareTo(today));

        List<LocalDate> dates = new ArrayList<>(List.of(today, date));
        Collections.sort(dates);
        System.out.println(dates);

        Period age = Period.between(date, today);

        System.out.println(age.getDays());
        System.out.println(age.getYears());
        System.out.println(age.getMonths());

        long days = ChronoUnit.DAYS.between(date, today);
        System.out.println(days);
        System.out.println(ChronoUnit.WEEKS.between(date, today));
        System.out.println(ChronoUnit.MONTHS.between(date, today));
        System.out.println(ChronoUnit.YEARS.between(date, today));



        LocalTime now = LocalTime.now();
        LocalTime meeting = LocalTime.of(14, 30);
        LocalTime parsedTime = LocalTime.parse("14:30:45");
        now.getHour();
        now.getSecond();
        now.getMinute();
        now.getNano();

        now.plusHours(1);
        long minutes = ChronoUnit.MINUTES.between(meeting, now);

        LocalDateTime a = LocalDateTime.now();
        LocalDateTime a1 = LocalDateTime.now().withHour(18);
        LocalDateTime b = LocalDateTime.of(2024, 6, 15, 14, 30);
        LocalDateTime c = LocalDateTime.of(LocalDate.of(2024, 6, 15), LocalTime.of(14, 30));
        LocalDateTime d = LocalDateTime.parse("2024-06-15T14:30:45");


        a.toLocalDate();
        b.toLocalTime();

        b.plusDays(10);
        b.withHour(9).withMinute(10);


        Duration elapsed = Duration.between(a1, a);
        System.out.println(elapsed.toHours());
        System.out.println(elapsed.toMinutes());
        System.out.println(elapsed.toSeconds());
        System.out.println(elapsed.toMinutesPart());
        System.out.println(a);
        System.out.println(a1);


        Duration twoHours = Duration.ofHours(2);
        Duration halfHour = Duration.ofMinutes(30);
        Duration total = twoHours.plus(halfHour);

        Clock fixedClock = Clock.fixed(Instant.parse("2024-06-15T14:30:00Z"),
                ZoneId.of("Europe/Warsaw"));

        System.out.println(LocalDate.now(fixedClock));

        ZoneId warsaw = ZoneId.of("Europe/Warsaw");
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        ZoneId newYork = ZoneId.of("America/New_York");


        System.out.println(ZoneId.systemDefault());

        ZoneId.getAvailableZoneIds();


        ZonedDateTime inWarsaw = ZonedDateTime.of(2024, 6, 15, 14, 30, 0, 0, warsaw);
        System.out.println(inWarsaw);

        System.out.println(inWarsaw.withZoneSameInstant(tokyo)); // godzina sie zmienia, moment(instant) zostaje
        System.out.println(inWarsaw.withZoneSameLocal(tokyo)); // godzina zostaje, moment(instant) sie zmienia

        Instant instantNow = Instant.now();
        System.out.println(instantNow);
        System.out.println(instantNow.toEpochMilli());

        Instant fromMillis = Instant.ofEpochMilli(System.currentTimeMillis());
        System.out.println(fromMillis);

        Instant instant1 = inWarsaw.toInstant();
        ZonedDateTime backedToZoned = instant1.atZone(warsaw);



        // 31 marca 2024 - noc zmiany czasu w Polsce
        ZonedDateTime before = ZonedDateTime.of(2024, 3, 31, 1, 30, 0, 0, warsaw);
        System.out.println(before);
        ZonedDateTime after = before.plusHours(2);

        System.out.println(after);

        ZonedDateTime missingHour = ZonedDateTime.of(2024, 3, 31, 2, 30, 0, 0, warsaw);
        System.out.println(missingHour);
        // 06/08/2024


        LocalDate date1 = LocalDate.of(2024, 6, 6);
        LocalDateTime dt = LocalDateTime.of(2024, 6, 15, 14, 30, 45);
        date1.format(DateTimeFormatter.ISO_LOCAL_DATE);
        dt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        dt.format(DateTimeFormatter.ISO_DATE_TIME);

        DateTimeFormatter polish = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        System.out.println(date1.format(polish));
        DateTimeFormatter withTime = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        System.out.println(dt.format(withTime));


        DateTimeFormatter full = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy HH:mm", Locale.forLanguageTag("pl"));

        System.out.println(dt.format(full));

        DateTimeFormatter american = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a", Locale.US);
        System.out.println(dt.format(american));

        ZonedDateTime zdt = ZonedDateTime.of(dt, warsaw);
        DateTimeFormatter zonedFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm Z");
        System.out.println(zdt.format(zonedFormat));


        LocalDate date2 = LocalDate.parse("15.06.2024", polish);
        System.out.println(date2);



        DateTimeFormatter flexible = new DateTimeFormatterBuilder()
                .appendOptional(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                .appendOptional(DateTimeFormatter.ofPattern("d.M.yyyy"))
                .appendOptional(DateTimeFormatter.ISO_LOCAL_DATE)
                .toFormatter();


        System.out.println(LocalDate.parse("15.06.2024", flexible));
        System.out.println(LocalDate.parse("5.6.2025", flexible));
        System.out.println(LocalDate.parse("2024-06-15", flexible));



        LocalDate from = LocalDate.of(2024, 6, 10);
        LocalDate to = LocalDate.of(2024, 6, 16);

        from.datesUntil(to.plusDays(1))
                .filter(val -> val.getDayOfWeek() != DayOfWeek.SATURDAY && val.getDayOfWeek() != DayOfWeek.SUNDAY)
                .forEach(val -> System.out.println(val + " " + val.getDayOfWeek()));


















    }
}
