package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.time.LocalDate;

/** Objeto de valor: un día del calendario (sin hora). Sirve para fechas límite y de creación. */
public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(LocalDate date) {
        this.date = date;
    }

    /** El día de hoy según el reloj que le pasemos (así en los tests podemos fijar la fecha). */
    public static Day today(Clock clock) {
        return new Day(LocalDate.now(clock));
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Day)) {
            return false;
        }
        return date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    /** Formato año-mes-día, por ejemplo 2026-12-05. */
    @Override
    public String toString() {
        return date.toString();
    }
}
