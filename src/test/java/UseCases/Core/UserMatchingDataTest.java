package UseCases.Core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import org.junit.Test;

public class UserMatchingDataTest {
    @Test
    public void initializesMatchingSetsAndAddsUniqueValues() {
        UserMatchingData data = new UserMatchingData("alice");

        assertEquals("alice", data.getUsername());
        assertTrue(data.getSeenOthers().isEmpty());
        assertTrue(data.getCollisions().isEmpty());
        assertTrue(data.getOutgoings().isEmpty());
        assertTrue(data.getIncomings().isEmpty());

        data.addSeenOthers("bob");
        data.addSeenOthers("bob");
        data.addCollision("carol");
        data.addCollision("carol");
        data.addOutgoing("dave");
        data.addOutgoing("dave");
        data.addIncoming("erin");
        data.addIncoming("erin");

        assertEquals(setOf("bob"), data.getSeenOthers());
        assertEquals(setOf("carol"), data.getCollisions());
        assertEquals(setOf("dave"), data.getOutgoings());
        assertEquals(setOf("erin"), data.getIncomings());
    }

    @Test
    public void replacesSetsAndAddsOrRemovesIncomingAndOutgoingValues() {
        UserMatchingData data = new UserMatchingData("alice");
        data.setSeenOthers(setOf("bob"));
        data.setCollisions(setOf("carol"));
        data.setOutgoings(setOf("dave"));
        data.setIncomings(setOf("erin"));

        assertEquals(setOf("bob"), data.getSeenOthers());
        assertEquals(setOf("carol"), data.getCollisions());
        assertEquals(setOf("dave"), data.getOutgoings());
        assertEquals(setOf("erin"), data.getIncomings());

        data.addOutgoing("frank");
        data.removeOutgoing("dave");
        data.removeOutgoing("missing");
        data.addIncoming("grace");
        data.removeIncoming("erin");
        data.removeIncoming("missing");
        assertEquals(setOf("frank"), data.getOutgoings());
        assertEquals(setOf("grace"), data.getIncomings());

        data.setPreferredAge("adult");
        data.setPreferredDepartment("Research");
        data.setPreferredGender("Any");
        assertEquals("adult", data.getPreferredAge());
        assertEquals("Research", data.getPreferredDepartment());
        assertEquals("Any", data.getPreferredGender());
    }

    private static HashSet<String> setOf(String... values) {
        HashSet<String> result = new HashSet<>();
        for (String value : values) {
            result.add(value);
        }
        return result;
    }
}
