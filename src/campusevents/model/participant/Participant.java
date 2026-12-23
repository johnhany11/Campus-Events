package campusevents.model.participant;

public abstract class Participant {
    private String  participantId ;
    private String name ;

    public Participant(String participantId, String name) {
        this.participantId = participantId;
        this.name = name;
    }
    
    public String getParticipantId() {
        return participantId;
    }

    public String getName() {
        return name;
    }
    
    public abstract ParticipantType getType();
    
}
