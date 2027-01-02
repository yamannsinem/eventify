package com.eventify.event;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

public final class EventSpecifications {

    public record DateWindow(LocalDate start, LocalDate endExclusive) {
    }

    private EventSpecifications() {
    }

    public static Specification<Event> matching(EventSearch search, LocalDateTime now) {
        return (root, query, cb) -> {
            Join<Event, Artist> artist = root.join("artist");
            Join<Event, Venue> venue = root.join("venue");
            Join<Event, Category> category = root.join("category");
            List<Predicate> rules = new ArrayList<>();
            rules.add(cb.greaterThan(root.get("startsAt"), now));
            if (hasText(search.q())) {
                String pattern = "%" + TurkishText.key(search.q()) + "%";
                rules.add(cb.or(
                        cb.like(plain(cb, root.get("title")), pattern),
                        cb.like(plain(cb, artist.get("name")), pattern),
                        cb.like(plain(cb, venue.get("name")), pattern),
                        cb.like(plain(cb, venue.get("city")), pattern),
                        cb.like(plain(cb, category.get("name")), pattern)));
            }
            if (hasText(search.city())) {
                rules.add(cb.equal(plain(cb, venue.get("city")), TurkishText.key(search.city())));
            }
            if (hasText(search.category())) {
                rules.add(cb.equal(plain(cb, category.get("name")), TurkishText.key(search.category())));
            }
            if (search.free()) {
                rules.add(cb.equal(root.get("price"), 0));
                rules.add(cb.or(cb.isNull(root.get("frontPrice")), cb.equal(root.get("frontPrice"), 0)));
                rules.add(cb.or(cb.isNull(root.get("middlePrice")), cb.equal(root.get("middlePrice"), 0)));
            }
            addWindow(rules, cb, root.get("startsAt"), window(search.when(), now.toLocalDate()));
            addWindow(rules, cb, root.get("startsAt"), range(search.from(), search.to()));
            return cb.and(rules.toArray(Predicate[]::new));
        };
    }

    public static DateWindow window(String when, LocalDate today) {
        if (when == null) {
            return new DateWindow(null, null);
        }
        return switch (when) {
            case "today" -> new DateWindow(today, today.plusDays(1));
            case "tomorrow" -> new DateWindow(today.plusDays(1), today.plusDays(2));
            case "weekend" -> {
                LocalDate saturday = today.getDayOfWeek() == DayOfWeek.SUNDAY
                        ? today.minusDays(1)
                        : today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
                yield new DateWindow(saturday, saturday.plusDays(2));
            }
            case "week" -> new DateWindow(null, today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).plusDays(1));
            case "month" -> new DateWindow(today.withDayOfMonth(1), today.withDayOfMonth(1).plusMonths(1));
            case "nextmonth" -> new DateWindow(today.withDayOfMonth(1).plusMonths(1), today.withDayOfMonth(1).plusMonths(2));
            default -> new DateWindow(null, null);
        };
    }

    public static DateWindow range(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            return new DateWindow(to, from.plusDays(1));
        }
        return new DateWindow(from, to == null ? null : to.plusDays(1));
    }

    private static void addWindow(List<Predicate> rules, CriteriaBuilder cb, Expression<LocalDateTime> startsAt, DateWindow window) {
        if (window.start() != null) {
            rules.add(cb.greaterThanOrEqualTo(startsAt, window.start().atStartOfDay()));
        }
        if (window.endExclusive() != null) {
            rules.add(cb.lessThan(startsAt, window.endExclusive().atStartOfDay()));
        }
    }

    private static Expression<String> plain(CriteriaBuilder cb, Expression<String> value) {
        return cb.lower(cb.function("translate", String.class, value,
                cb.literal(TurkishText.UPPER_AND_SPECIAL), cb.literal(TurkishText.PLAIN)));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
