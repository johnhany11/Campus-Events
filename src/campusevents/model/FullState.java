package campusevents.model;

public class FullState implements EventState {
    @Override
    public void register(Event e, Registration r) {
        if (!e.isWaitlistAllowed()) {
            throw new RegistrationException("Event '" + e.getTitle() + "' is full and has no waiting list.");
        }
        r.putOnWaitlist();
        e.addRegistration(r);
        e.getWaitlist().add(r);
    }

    @Override
    public void cancel(Event e, Registration r) {
        boolean freedSeat = r.holdsSeat();
        e.releaseRegistration(r);        // throws first if the cancellation is invalid
        if (freedSeat) {
            e.setState(new OpenState()); // a seat is free again
        }
    }

    @Override
    public void close(Event e) {
        e.setState(new ClosedState());
    }

    @Override
    public void capacityChanged(Event e) {
        if (e.getAvailableSeats() > 0) {
            e.setState(new OpenState());
        }
    }

    @Override
    public boolean canPromote() {
        return false;
    }

    @Override
    public String getName() {
        return "FULL";
    }
}
