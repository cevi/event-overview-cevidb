package ch.cevi.db.adapter.hitobito;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HitobitoRecordsTest {
    private static HitobitoLinks links(String date, String kind) {
        return new HitobitoLinks(new String[]{date}, new String[]{"g1"}, kind);
    }

    private static HitobitoLinked linked(String label) {
        return new HitobitoLinked(
                new HitobitoEventDate[]{new HitobitoEventDate("1", "2030-01-01", "2030-01-02", "Aarau")},
                new HitobitoGroup[]{new HitobitoGroup("g1", "Gruppe")},
                new HitobitoEventKind[]{new HitobitoEventKind("k1", label)});
    }

    @Test
    void links_should_compare_array_content() {
        assertThat(links("d1", "k")).isEqualTo(links("d1", "k"))
                .hasSameHashCodeAs(links("d1", "k"))
                .isNotEqualTo(links("d2", "k"))
                .isNotEqualTo(links("d1", "other"))
                .isNotEqualTo("not a record")
                .hasToString("HitobitoLinks[dates=[d1], groups=[g1], kind=k]");
    }

    @Test
    void links_should_reject_null_arrays() {
        assertThatThrownBy(() -> new HitobitoLinks(null, new String[0], null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new HitobitoLinks(new String[0], null, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void linked_should_compare_array_content() {
        assertThat(linked("a")).isEqualTo(linked("a"))
                .hasSameHashCodeAs(linked("a"))
                .isNotEqualTo(linked("b"))
                .isNotEqualTo("not a record");
        assertThat(linked("a").toString()).contains("event_dates=[", "groups=[", "event_kinds=[");
    }

    @Test
    void linked_should_distinguish_dates_and_groups() {
        var base = linked("a");
        var otherDates = new HitobitoLinked(new HitobitoEventDate[0], base.groups(), base.event_kinds());
        var otherGroups = new HitobitoLinked(base.event_dates(), new HitobitoGroup[0], base.event_kinds());
        assertThat(base).isNotEqualTo(otherDates).isNotEqualTo(otherGroups);
    }

    @Test
    void linked_should_reject_null_arrays() {
        assertThatThrownBy(() -> new HitobitoLinked(null, new HitobitoGroup[0], null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new HitobitoLinked(new HitobitoEventDate[0], null, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void page_should_compare_array_content() {
        HitobitoEventPage a = new HitobitoEventPage(1, 2, "next", new HitobitoEvent[0], linked("a"));
        HitobitoEventPage same = new HitobitoEventPage(1, 2, "next", new HitobitoEvent[0], linked("a"));
        assertThat(a).isEqualTo(same).hasSameHashCodeAs(same)
                .isNotEqualTo(new HitobitoEventPage(2, 2, "next", new HitobitoEvent[0], linked("a")))
                .isNotEqualTo(new HitobitoEventPage(1, 3, "next", new HitobitoEvent[0], linked("a")))
                .isNotEqualTo(new HitobitoEventPage(1, 2, "other", new HitobitoEvent[0], linked("a")))
                .isNotEqualTo(new HitobitoEventPage(1, 2, "next", new HitobitoEvent[0], linked("b")))
                .isNotEqualTo("not a record");
        assertThat(a.toString()).startsWith("HitobitoEventPage[current_page=1, total_pages=2, next_page_link=next");
    }

    @Test
    void page_should_default_missing_linked_and_reject_missing_events() {
        var page = new HitobitoEventPage(1, 1, null, new HitobitoEvent[0], null);
        assertThat(page.linked()).isNotNull();
        assertThat(page.linked().event_dates()).isEmpty();
        assertThatThrownBy(() -> new HitobitoEventPage(1, 1, null, null, null)).isInstanceOf(NullPointerException.class);
    }
}
