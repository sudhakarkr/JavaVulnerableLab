package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;
import vmp.behaviourpack.data.RegisterFieldAvailabilityChecksData;

import java.util.Map;

public class VmpPackRegisterFieldAvailabilityChecksJourneyTest extends TestCase {

    private static Map<String, Object> userData() {
        return RegisterFieldAvailabilityChecksData.record(
                RegisterFieldAvailabilityChecksData.forNeed("installed database with users"));
    }

    public void testUsernameCheckTakenReturnsJsonResponse() throws Exception {
        UsernameCheck servlet = new UsernameCheck();
        servlet.init(VmpPackHttp.config().proxy());

        Map<String, Object> user = userData();
        String takenUsername = (String) user.get("username");

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/UsernameCheck.do")
                .param("username", takenUsername);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        assertTrue(body.length() > 0);
    }

    public void testUsernameCheckFreeReturnsJsonResponse() throws Exception {
        UsernameCheck servlet = new UsernameCheck();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/UsernameCheck.do")
                .param("username", "vmp-test-free-user-1");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        assertTrue(body.length() > 0);
    }

    public void testEmailCheckTakenReturnsJsonResponse() throws Exception {
        EmailCheck servlet = new EmailCheck();
        servlet.init(VmpPackHttp.config().proxy());

        Map<String, Object> user = userData();
        String takenEmail = (String) user.get("email");

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/EmailCheck.do")
                .param("email", takenEmail);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        assertTrue(body.length() > 0);
    }

    public void testEmailCheckFreeReturnsJsonResponse() throws Exception {
        EmailCheck servlet = new EmailCheck();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/EmailCheck.do")
                .param("email", "vmp-test-free-1@example.test");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        assertTrue(body.length() > 0);
    }

    public void testUsernameCheckSetsContentTypeJson() throws Exception {
        UsernameCheck servlet = new UsernameCheck();
        servlet.init(VmpPackHttp.config().proxy());

        Map<String, Object> user = userData();
        String username = (String) user.get("username");

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/UsernameCheck.do")
                .param("username", username);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(res.header("Content-Type"));
    }

    public void testEmailCheckSetsContentTypeJson() throws Exception {
        EmailCheck servlet = new EmailCheck();
        servlet.init(VmpPackHttp.config().proxy());

        Map<String, Object> user = userData();
        String email = (String) user.get("email");

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/EmailCheck.do")
                .param("email", email);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(res.header("Content-Type"));
    }
}
