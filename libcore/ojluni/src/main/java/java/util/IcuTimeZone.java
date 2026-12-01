package java.util;

/**
 * A {@link TimeZone} backed by the ICU4J zone rules already bundled with libcore.
 *
 * <p>This avoids a second copy of the timezone rules database: {@code java.time} already uses ICU
 * rules through {@code IcuZoneRulesProvider}, and this class does the same for
 * {@code java.util.TimeZone}.
 */
final class IcuTimeZone extends TimeZone {
    private static final long serialVersionUID = -1168250106076828376L;

    private android.icu.util.TimeZone icuZone;

    private IcuTimeZone(String id, android.icu.util.TimeZone icuZone) {
        setID(id);
        this.icuZone = icuZone.cloneAsThawed();
    }

    /** Returns null for unknown IDs so the caller can preserve the GMT fallback. */
    static TimeZone forId(String id) {
        android.icu.util.TimeZone icuZone = android.icu.util.TimeZone.getTimeZone(
                id, android.icu.util.TimeZone.TIMEZONE_ICU);
        if (icuZone == null || "Etc/Unknown".equals(icuZone.getID())) {
            return null;
        }
        return new IcuTimeZone(id, icuZone);
    }

    @Override
    public int getOffset(long date) {
        return icuZone.getOffset(date);
    }

    @Override
    int getOffsets(long date, int[] offsets) {
        int[] icuOffsets = (offsets != null) ? offsets : new int[2];
        icuZone.getOffset(date, false, icuOffsets);
        return icuOffsets[0] + icuOffsets[1];
    }

    @Override
    public int getOffset(int era, int year, int month, int day,
                         int dayOfWeek, int milliseconds) {
        return icuZone.getOffset(era, year, month, day, dayOfWeek, milliseconds);
    }

    @Override
    public void setRawOffset(int offsetMillis) {
        icuZone.setRawOffset(offsetMillis);
    }

    @Override
    public int getRawOffset() {
        return icuZone.getRawOffset();
    }

    @Override
    public int getDSTSavings() {
        return icuZone.getDSTSavings();
    }

    @Override
    public boolean useDaylightTime() {
        return icuZone.useDaylightTime();
    }

    @Override
    public boolean observesDaylightTime() {
        return icuZone.observesDaylightTime();
    }

    @Override
    public boolean inDaylightTime(Date date) {
        return icuZone.inDaylightTime(date);
    }

    @Override
    public boolean hasSameRules(TimeZone other) {
        if (other instanceof IcuTimeZone) {
            return icuZone.hasSameRules(((IcuTimeZone) other).icuZone);
        }
        return super.hasSameRules(other);
    }

    @Override
    public Object clone() {
        IcuTimeZone other = (IcuTimeZone) super.clone();
        other.icuZone = icuZone.cloneAsThawed();
        return other;
    }
}
