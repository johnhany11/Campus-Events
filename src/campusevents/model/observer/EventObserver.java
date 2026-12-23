package campusevents.model.observer;

import campusevents.model.EventChange;

/**
 * Observer in the Observer pattern. Concrete observers react to event changes.
 */
public abstract class EventObserver {
    public abstract void onEventChanged(EventChange change);
}
