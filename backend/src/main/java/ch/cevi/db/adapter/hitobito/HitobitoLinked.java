package ch.cevi.db.adapter.hitobito;

import java.util.Arrays;
import java.util.Objects;

public record HitobitoLinked(HitobitoEventDate[] event_dates, HitobitoGroup[] groups, HitobitoEventKind[] event_kinds) {
    public HitobitoLinked {
        Objects.requireNonNull(event_dates);
        Objects.requireNonNull(groups);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HitobitoLinked(HitobitoEventDate[] dates, HitobitoGroup[] grps, HitobitoEventKind[] kinds)
                && Arrays.equals(event_dates, dates)
                && Arrays.equals(groups, grps)
                && Arrays.equals(event_kinds, kinds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(event_dates), Arrays.hashCode(groups), Arrays.hashCode(event_kinds));
    }

    @Override
    public String toString() {
        return "HitobitoLinked[event_dates=" + Arrays.toString(event_dates) + ", groups=" + Arrays.toString(groups)
                + ", event_kinds=" + Arrays.toString(event_kinds) + "]";
    }
}
