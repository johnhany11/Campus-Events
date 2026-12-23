package campusevents.model;

import campusevents.model.policy.PriorityPolicy;
import java.util.ArrayList;
import java.util.List;

/** Holds waiting registrations; the PriorityPolicy (Strategy) decides who is next. */
public class Waitlist {
    private final List<Registration> waiting = new ArrayList<>();
    private final PriorityPolicy policy;

    public Waitlist(PriorityPolicy policy) {
        this.policy = policy;
    }

    public void add(Registration r) {
        waiting.add(r);
    }

    public void remove(Registration r) {
        waiting.remove(r);
    }

    /** Removes and returns the registration the policy picks, or null if empty. */
    public Registration pollNext() {
        if (waiting.isEmpty()) {
            return null;
        }
        Registration next = policy.selectNext(waiting);
        waiting.remove(next);
        return next;
    }

    public boolean isEmpty() {
        return waiting.isEmpty();
    }

    public int size() {
        return waiting.size();
    }
}
