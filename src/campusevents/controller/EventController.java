package campusevents.controller;

import campusevents.model.CampusEventFacade;
import campusevents.model.RegistrationException;
import campusevents.model.participant.ParticipantType;
import campusevents.model.policy.PriorityPolicy;
import campusevents.view.ConsoleView;
import java.time.LocalDate;
import java.util.Set;

public class EventController {

    private ConsoleView view;
    private CampusEventFacade facade;
    private CommandInvoker invoker;

    public EventController(ConsoleView view,
                           CampusEventFacade facade,
                           CommandInvoker invoker) {
        this.view = view;
        this.facade = facade;
        this.invoker = invoker;
    }

    public void createEvent(String title, LocalDate date, int capacity,
                            boolean waitlistAllowed, PriorityPolicy policy) {
        try {
            facade.createEvent(title, date, capacity, waitlistAllowed, policy);
            view.showMessage("Event created: " + title);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void createEvent(String title, LocalDate date, int capacity,
                            boolean waitlistAllowed, PriorityPolicy policy,
                            Set<ParticipantType> audience) {
        try {
            facade.createEvent(title, date, capacity, waitlistAllowed, policy, audience);
            view.showMessage("Event created: " + title + " (only " + audience + ")");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void updateEvent(String eventId, String title, LocalDate date, int capacity) {
        try {
            facade.updateEvent(eventId, title, date, capacity);
            view.showMessage("Event updated: " + eventId);
        } catch (RegistrationException | IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void searchEvents(String keyword) {
        view.showEvents(facade.searchEvents(keyword));
    }

    public void register(String participantId, String eventId) {
        try {
            invoker.run(new RegisterCommand(facade, participantId, eventId));
            view.showMessage("Registration request completed.");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void cancel(String participantId, String eventId) {
        try {
            invoker.run(new CancelCommand(facade, participantId, eventId));
            view.showMessage("Registration cancelled.");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void markAttendance(String participantId, String eventId) {
        try {
            invoker.run(new AttendanceCommand(facade, participantId, eventId));
            view.showMessage("Attendance marked.");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void closeRegistration(String eventId) {
        try {
            facade.closeRegistration(eventId);
            view.showMessage("Registration closed.");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void undoLast() {
        try {
            invoker.undoLast();
            view.showMessage("Undo completed.");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }
}