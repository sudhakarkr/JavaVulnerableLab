package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;
import vmp.behaviourpack.data.LoginAndLogoutData;
import java.util.Map;

public class VmpPackLoginAndLogoutJourneyTest extends TestCase {

    private LoginValidator loginServlet;
    private Logout logoutServlet;

    protected void setUp() throws Exception {
        loginServlet = new LoginValidator();
        loginServlet.init(VmpPackHttp.config().proxy());
        logoutServlet = new Logout();
        logoutServlet.init(VmpPackHttp.config().proxy());
    }

    public void testGetLoginPageWithNullUsernameThrowsNullPointerException() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/LoginValidator");
        VmpPackHttp.Response res = VmpPackHttp.response();
        try {
            loginServlet.service(req.proxy(), res.proxy());
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }

    public void testPostLoginWithCredentialsFailsDueToNoDatabase() throws Exception {
        Map<String, Object> user = LoginAndLogoutData.record(LoginAndLogoutData.forNeed("existing user account"));
        String username = (String) user.get("username");
        String password = (String) user.get("password");
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/LoginValidator")
                .param("username", username)
                .param("password", password);
        VmpPackHttp.Response res = VmpPackHttp.response();
        loginServlet.service(req.proxy(), res.proxy());
        String redirect = res.redirect();
        assertNotNull(redirect);
        assertTrue(redirect.contains("login.jsp"));
        assertTrue(redirect.contains("err="));
    }

    public void testPostLoginWithRememberMeFailsDueToNoDatabase() throws Exception {
        Map<String, Object> user = LoginAndLogoutData.record(LoginAndLogoutData.forNeed("existing user account"));
        String username = (String) user.get("username");
        String password = (String) user.get("password");
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/LoginValidator")
                .param("username", username)
                .param("password", password)
                .param("RememberMe", "on");
        VmpPackHttp.Response res = VmpPackHttp.response();
        loginServlet.service(req.proxy(), res.proxy());
        String redirect = res.redirect();
        assertNotNull(redirect);
        assertTrue(redirect.contains("login.jsp"));
        assertTrue(redirect.contains("err="));
    }

    public void testLogoutInvalidatesSessionAndRedirects() throws Exception {
        VmpPackHttp.Session session = VmpPackHttp.session()
                .attribute("isLoggedIn", "1")
                .attribute("user", "casey1");
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/Logout")
                .session(session);
        VmpPackHttp.Response res = VmpPackHttp.response();
        logoutServlet.service(req.proxy(), res.proxy());
        assertTrue(req.session().invalidated());
        String redirect = res.redirect();
        assertNotNull(redirect);
        assertEquals("index.jsp", redirect);
    }
}
