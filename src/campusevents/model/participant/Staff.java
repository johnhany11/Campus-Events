package campusevents.model.participant;

public class Staff extends Participant {

    public Staff(String participantId, String name) {
        super(participantId, name);
    }

    @Override
    public ParticipantType getType() {
        return ParticipantType.STAFF ;
    }
    
}
