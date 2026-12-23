package campusevents.model.participant;

public class Student extends Participant {

    public Student(String participantId, String name) {
        super(participantId, name);
    }

    @Override
    public ParticipantType getType() {
        return ParticipantType.STUDENT ;
    }
    
}
