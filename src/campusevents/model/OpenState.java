package campusevents.model;

public class OpenState implements EventState {
    @Override
    public void register(Event e, Registration r) {
        r.confirm();
        e.addRegistration(r);
        if (e.getAvailableSeats() == 0) {
            e.setState(new FullState());
        }
    }

    @Override
    public void cancel(Event e, Registration r) {
        e.releaseRegistration(r);
    }

    @Override
    public void close(Event e) {
        e.setState(new ClosedState());
    }

    @Override
    public void capacityChanged(Event e) {
        if (e.getAvailableSeats() == 0) {
            e.setState(new FullState());
        }
    }

    @Override
    public boolean canPromote() {
        return true;
    }

    @Override
    public String getName() {
        return "OPEN";
    }
}
