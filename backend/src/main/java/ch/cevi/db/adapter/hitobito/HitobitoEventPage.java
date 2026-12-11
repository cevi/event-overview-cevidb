package ch.cevi.db.adapter.hitobito;

import java.util.Arrays;
import java.util.Objects;

public record HitobitoEventPage(int current_page, int total_pages, String next_page_link, HitobitoEvent[] events, HitobitoLinked linked) {
    public HitobitoEventPage {
        Objects.requireNonNull(events);
        if (linked == null) linked = new HitobitoLinked(new HitobitoEventDate[0], new HitobitoGroup[0], null);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HitobitoEventPage(int page, int total, String next, HitobitoEvent[] evts, HitobitoLinked lnk)
                && current_page == page && total_pages == total
                && Objects.equals(next_page_link, next)
                && Arrays.equals(events, evts)
                && Objects.equals(linked, lnk);
    }

    @Override
    public int hashCode() {
        return Objects.hash(current_page, total_pages, next_page_link, Arrays.hashCode(events), linked);
    }

    @Override
    public String toString() {
        return "HitobitoEventPage[current_page=" + current_page + ", total_pages=" + total_pages
                + ", next_page_link=" + next_page_link + ", events=" + Arrays.toString(events)
                + ", linked=" + linked + "]";
    }
}
