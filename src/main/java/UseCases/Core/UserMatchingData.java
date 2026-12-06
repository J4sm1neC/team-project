package UseCases.Core;

import java.util.HashSet;

/**
 * Data structure storing all matching system related information
 */
public class UserMatchingData {
    private final String username;
    private HashSet<String> seenOthers;
    private HashSet<String> collisions;
    private HashSet<String> outgoings;
    private HashSet<String> incomings;
    private String preferredAge;
    private String preferredDepartment;
    private String preferredGender;

    public UserMatchingData(String username) {
        this.username = username;
        this.seenOthers = new HashSet<>();
        this.collisions = new HashSet<>();
        this.outgoings = new HashSet<>();
        this.incomings = new HashSet<>();
    }

    public String getUsername() {
        return username;
    }

    public HashSet<String> getSeenOthers() {
        return seenOthers;
    }

    public void setSeenOthers(HashSet<String> seenOthers) {
        this.seenOthers = seenOthers;
    }

    public void addSeenOthers(String seenUsername) {
        seenOthers.add(seenUsername);
    }

    public HashSet<String> getCollisions() {
        return collisions;
    }

    public void setCollisions(HashSet<String> collisions) {
        this.collisions = collisions;
    }

    public void addCollision(String collision) {
        collisions.add(collision);
    }

    public HashSet<String> getOutgoings() {
        return outgoings;
    }

    public void setOutgoings(HashSet<String> outgoings) {
        this.outgoings = outgoings;
    }

    public void addOutgoing(String outgoing) {
        outgoings.add(outgoing);
    }

    public void removeOutgoing(String outgoing) {
        outgoings.remove(outgoing);
    }

    public HashSet<String> getIncomings() {
        return incomings;
    }

    public void setIncomings(HashSet<String> incomings) {
        this.incomings = incomings;
    }

    public void addIncoming(String incoming) {
        incomings.add(incoming);
    }

    public void removeIncoming(String incoming) {
        incomings.remove(incoming);
    }

    public String getPreferredAge() {
        return preferredAge;
    }

    public void setPreferredAge(String preferredAge) {
        this.preferredAge = preferredAge;
    }

    public String getPreferredDepartment() {
        return preferredDepartment;
    }

    public void setPreferredDepartment(String preferredDepartment) {
        this.preferredDepartment = preferredDepartment;
    }

    public String getPreferredGender() {
        return preferredGender;
    }

    public void setPreferredGender(String preferredGender) {
        this.preferredGender = preferredGender;
    }
}
