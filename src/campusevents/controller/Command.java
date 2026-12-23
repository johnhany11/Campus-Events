package campusevents.controller;

import campusevents.model.RegistrationException;

public interface Command {
    void execute() throws RegistrationException;
    void undo() throws RegistrationException;
}