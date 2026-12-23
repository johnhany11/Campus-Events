package campusevents.model.observer;

import campusevents.model.EventChange;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Concrete observer: keeps a numbered, permanent record of every event change. */
public class AuditLog extends EventObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onEventChanged(EventChange change) {
        String entry = String.format("#%d %-18s event=%s participant=%s seats=%d",
            entries.size() + 1, change.getType(), change.getEventId(),
            change.getParticipantId().isEmpty() ? "-" : change.getParticipantId(),
            change.getAvailableSeats());
        entries.add(entry);
        System.out.println("[AuditLog] " + entry);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
