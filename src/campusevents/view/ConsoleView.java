package campusevents.view;

import campusevents.model.Event;
import java.util.List;

public class ConsoleView {

    public void showEvents(List<Event> events) {
        if (events.isEmpty()) {
            System.out.println("No events found.");
        }
        for (Event event : events) {
            System.out.println(event);
        }
    }

    public void showMessage(String text) {
        System.out.println(text);
    }

    public void showError(String text) {
        System.out.println("Error: " + text);
    }
}