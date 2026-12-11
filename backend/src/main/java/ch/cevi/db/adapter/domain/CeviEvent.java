package ch.cevi.db.adapter.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

public record CeviEvent(String id, String name, String description, String applicationLink, LocalDateTime startsAt,
                        LocalDateTime finishAt, String group, String location, String kind, CeviEventType eventType,
                        int participantsCount, Integer maximumParticipants, LocalDate applicationOpeningAt, LocalDate applicationClosingAt,
                        String state) {
    /** Events are held in Switzerland, so "today" is always evaluated in this zone. */
    public static final ZoneId ZONE = ZoneId.of("Europe/Zurich");

    public CeviEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name, () -> "Name mustn't be null for event " + id);
        Objects.requireNonNull(description, () -> "Description mustn't be null für event " + id);
        Objects.requireNonNull(applicationLink, () -> "Application Link mustn't be null for event " + id);
        Objects.requireNonNull(startsAt, () -> "Start mustn't be null for event " + id);
        Objects.requireNonNull(group, () -> "Group mustn't be null for event " + id);
        Objects.requireNonNull(location, () -> "Location mustn't be null for event " + id);
        if (participantsCount < 0) {
            throw new IllegalArgumentException("The participantCount must be at least 0");
        }
        if (maximumParticipants != null && maximumParticipants < 0) {
            throw new IllegalArgumentException("The maximum participants must be at least 0 if set");
        }
    }

    public CeviEvent withKind(String kind) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public CeviEvent withParticipantsCount(Integer participantsCount) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public CeviEvent withMaximumParticipants(Integer maximumParticipants) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public CeviEvent withApplicationOpeningAt(LocalDate applicationOpeningAt) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public CeviEvent withApplicationClosingAt(LocalDate applicationClosingAt) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public CeviEvent withState(String state) {
        return new CeviEvent(id, name, description, applicationLink, startsAt, finishAt, group, location, kind, eventType, participantsCount, maximumParticipants, applicationOpeningAt, applicationClosingAt, state);
    }

    public boolean hasLimitedCapacity() {
        return maximumParticipants != null;
    }

    public boolean hasAvailablePlaces() {
        return this.maximumParticipants() == null || this.maximumParticipants() > this.participantsCount();
    }

    public boolean isApplicationOpen() {
        if (this.eventType == CeviEventType.COURSE) {
            return "application_open".equals(this.state);
        }
        LocalDate today = LocalDate.now(ZONE);
        return (this.applicationClosingAt == null || !today.isAfter(this.applicationClosingAt)) &&
                (this.applicationOpeningAt == null || !today.isBefore(this.applicationOpeningAt));
    }
}
