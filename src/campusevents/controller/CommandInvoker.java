package campusevents.controller;

import campusevents.model.RegistrationException;
import java.util.ArrayDeque;
import java.util.Deque;

public class CommandInvoker {

    private Deque<Command> commandHistory = new ArrayDeque<>();

    public void run(Command command) throws RegistrationException {
        command.execute();
        commandHistory.push(command);
    }

     public void undoLast() throws RegistrationException {
        if (commandHistory.isEmpty()) {
            throw new RegistrationException("Nothing to undo.");
        }

        Command lastCommand = commandHistory.pop();
        lastCommand.undo();
    }
}