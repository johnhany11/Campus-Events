package campusevents.model;

public enum RegistrationStatus {
    PENDING,      // just created, the event's state has not decided yet
    CONFIRMED,
    WAITLISTED,
    ATTENDED,
    CANCELLED
}
