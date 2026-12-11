package ch.cevi.db.adapter.hitobito;

import java.util.Arrays;
import java.util.Objects;

public record HitobitoLinks(String[] dates, String[] groups, String kind) {
    public HitobitoLinks {
        Objects.requireNonNull(dates);
        Objects.requireNonNull(groups);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HitobitoLinks(String[] otherDates, String[] otherGroups, String otherKind)
                && Arrays.equals(dates, otherDates)
                && Arrays.equals(groups, otherGroups)
                && Objects.equals(kind, otherKind);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(dates), Arrays.hashCode(groups), kind);
    }

    @Override
    public String toString() {
        return "HitobitoLinks[dates=" + Arrays.toString(dates) + ", groups=" + Arrays.toString(groups)
                + ", kind=" + kind + "]";
    }
}
