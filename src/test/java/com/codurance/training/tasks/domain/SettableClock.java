package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Reloj de pruebas: nos deja decidir en qué día estamos y cambiarlo cuando queramos. */
public final class SettableClock extends Clock {
    private Instant now;

    public SettableClock(String isoDate) {
        setDate(isoDate);
    }

    public void setDate(String isoDate) {
        now = Instant.parse(isoDate + "T10:00:00Z");
    }

    @Override
    public ZoneId getZone() {
        return ZoneId.of("UTC");
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
