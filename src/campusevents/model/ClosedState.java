package campusevents.model;

public class ClosedState implements EventState {
    @Override
    public void register(Event e, Registration r) {
        throw new RegistrationException("Registration for '" + e.getTitle() + "' is closed.");
    }

    @Override
    public void cancel(Event e, Registration r) {
        e.releaseRegistration(r); // people may still leave, but nobody is promoted
    }

    @Override
    public void close(Event e) {
        throw new RegistrationException("Invalid status change: '" + e.getTitle() + "' is already closed.");
    }

    @Override
    public void capacityChanged(Event e) {
        // stays closed
    }

    @Override
    public boolean canPromote() {
        return false;
    }

    @Override
    public String getName() {
        return "CLOSED";
    }
}
