package campusevents.controller;

import campusevents.model.CampusEventFacade;
import campusevents.model.RegistrationException;

public class AttendanceCommand implements Command {

    private CampusEventFacade facade;
    private String participantId;
    private String eventId;

    public AttendanceCommand(CampusEventFacade facade,
                             String participantId,
                             String eventId) {
        this.facade = facade;
        this.participantId = participantId;
        this.eventId = eventId;
    }

    @Override
    public void execute() throws RegistrationException {
        facade.markAttendance(participantId, eventId);
    }

    @Override
    public void undo() throws RegistrationException {
        facade.unmarkAttendance(participantId, eventId);
    }
}
