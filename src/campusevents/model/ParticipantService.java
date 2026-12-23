package campusevents.model;

import campusevents.model.participant.Participant;
import campusevents.model.participant.Staff;
import campusevents.model.participant.Student;
import java.util.HashMap;
import java.util.Map;

public class ParticipantService {

    private Map<String, Participant> participants = new HashMap<>();

    public Participant createStudent(String id, String name) {
        validateParticipant(id,name);

        if (participants.containsKey(id)) {
            throw new IllegalArgumentException("Participant ID already exists");
        }

        Participant student = new Student(id, name);
        participants.put(id, student);

        return student;
    }

    public Participant createStaff(String id, String name) {
        validateParticipant(id, name);

        if (participants.containsKey(id)) {
            throw new IllegalArgumentException("Participant ID already exists");
        }

        Participant staff = new Staff(id, name);
        participants.put(id, staff);

        return staff;
    }

    private void validateParticipant(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid participant ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid participant name");
        }
    }

    public Participant findById(String id) {
        return participants.get(id);
    }
}