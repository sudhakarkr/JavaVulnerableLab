package org.cysecurity.cspf.jvl.model.orm;

import junit.framework.TestCase;

public class VmpPackUsersUnitTest extends TestCase {

    // getAbout: returns null initially, then returns set value
    public void testGetAboutInitiallyNull() {
        Users users = new Users();
        assertNull(users.getAbout());
    }

    public void testGetAboutAfterSetAbout() {
        Users users = new Users();
        users.setAbout("This is about text");
        assertEquals("This is about text", users.getAbout());
    }

    public void testGetAboutEmptyString() {
        Users users = new Users();
        users.setAbout("");
        assertEquals("", users.getAbout());
    }

    // getId: returns null initially, returns value set via package-private field
    public void testGetIdInitiallyNull() {
        Users users = new Users();
        assertNull(users.getId());
    }

    public void testGetIdAfterFieldSet() {
        Users users = new Users();
        users.id = 42L;
        assertEquals(Long.valueOf(42L), users.getId());
    }

    public void testGetIdAfterFieldSetZero() {
        Users users = new Users();
        users.id = 0L;
        assertEquals(Long.valueOf(0L), users.getId());
    }

    // getUsername: returns null initially, then returns set value
    public void testGetUsernameInitiallyNull() {
        Users users = new Users();
        assertNull(users.getUsername());
    }

    public void testGetUsernameAfterSetUsername() {
        Users users = new Users();
        users.setUsername("testuser");
        assertEquals("testuser", users.getUsername());
    }

    public void testGetUsernameEmptyString() {
        Users users = new Users();
        users.setUsername("");
        assertEquals("", users.getUsername());
    }

    // setAbout: sets the about field
    public void testSetAboutSetsField() {
        Users users = new Users();
        users.setAbout("some about");
        assertEquals("some about", users.about);
    }

    public void testSetAboutNull() {
        Users users = new Users();
        users.setAbout("initially set");
        users.setAbout(null);
        assertNull(users.about);
    }

    public void testSetAboutOverwrite() {
        Users users = new Users();
        users.setAbout("first");
        users.setAbout("second");
        assertEquals("second", users.about);
    }

    // setUsername: sets the username field
    public void testSetUsernameSetsField() {
        Users users = new Users();
        users.setUsername("alice");
        assertEquals("alice", users.username);
    }

    public void testSetUsernameNull() {
        Users users = new Users();
        users.setUsername("bob");
        users.setUsername(null);
        assertNull(users.username);
    }

    public void testSetUsernameOverwrite() {
        Users users = new Users();
        users.setUsername("first");
        users.setUsername("second");
        assertEquals("second", users.username);
    }

    // setId is private — tested via getId + direct field access above
    // id field direct set and getId consistency
    public void testIdFieldAndGetIdConsistency() {
        Users users = new Users();
        users.id = 999L;
        assertEquals(Long.valueOf(999L), users.getId());
    }
}
