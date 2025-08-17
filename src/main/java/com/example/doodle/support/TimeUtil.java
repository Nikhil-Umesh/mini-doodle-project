package com.example.doodle.support;

import java.time.*;

/** Time helpers for consistent UTC normalization. */
public class TimeUtil {
    public static Instant toUtc(OffsetDateTime odt) { return odt == null ? null : odt.toInstant(); }
}
