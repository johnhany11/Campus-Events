package campusevents.model;

/** State pattern: what an event does depends on its registration status. */
public interface EventState {
    void register(Event e, Registration r);

    void cancel(Event e, Registration r);

    void close(Event e);

    /** Called after the capacity changed, so the state can switch Open <-> Full. */
    void capacityChanged(Event e);

    /** True only when a free seat may be given to someone on the waitlist. */
    boolean canPromote();

    String getName();
}
