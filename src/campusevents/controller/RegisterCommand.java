package campusevents.controller;

import campusevents.model.CampusEventFacade;
import campusevents.model.RegistrationException;

public class RegisterCommand implements Command {

    private CampusEventFacade facade;
    private String participantId;
    private String eventId;

    public RegisterCommand(CampusEventFacade facade,
                           String participantId,
                           String eventId) {
        this.facade = facade;
        this.participantId = participantId;
        this.eventId = eventId;
    }

    @Override
    public void execute() throws RegistrationException {
        facade.register(participantId, eventId);
    }

    @Override
    public void undo() throws RegistrationException {
        facade.cancel(participantId, eventId);
    }
}