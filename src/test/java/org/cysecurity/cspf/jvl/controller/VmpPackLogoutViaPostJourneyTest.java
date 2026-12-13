package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;

public class VmpPackLogoutViaPostJourneyTest extends TestCase {

    public void testPostLogoutInvalidatesSessionAndRedirects() throws Exception {
        Logout servlet = new Logout();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Session session = VmpPackHttp.session().attribute("user", "vmp-test-1");
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/Logout")
                .session(session);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals("index.jsp", res.redirect());
        assertTrue("session should have been invalidated", req.session().invalidated());
    }

    public void testPostLogoutWithoutExistingSessionStillRedirects() throws Exception {
        Logout servlet = new Logout();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/Logout");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals("index.jsp", res.redirect());
        assertTrue("session should have been invalidated", req.session().invalidated());
    }
}
