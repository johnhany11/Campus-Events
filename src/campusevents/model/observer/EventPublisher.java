package campusevents.model.observer;

import campusevents.model.EventChange;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject in the Observer pattern. Notifies all subscribed observers when an
 * event change occurs.
 */
public class EventPublisher {
    private final List<EventObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(EventObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(EventObserver observer) {
        observers.remove(observer);
    }

    public void publish(EventChange change) {
        for (EventObserver observer : observers) {
            observer.onEventChanged(change);
        }
    }
}
