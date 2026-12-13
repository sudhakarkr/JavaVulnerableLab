package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;
import vmp.behaviourpack.data.SendMessageBetweenUsersData;

import java.util.Map;

public class VmpPackSendMessageBetweenUsersJourneyTest extends TestCase {

    private SendMessage servlet;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        servlet = new SendMessage();
        servlet.init(VmpPackHttp.config().proxy());
    }

    public void testGetSendMessageFormRedirectsToJsp() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/SendMessage.do");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String redirect = res.redirect();
        assertNotNull("Expected a redirect from GET /SendMessage.do", redirect);
        assertTrue(
            "Redirect should point to SendMessage.jsp",
            redirect.contains("/vulnerability/SendMessage.jsp")
        );
        assertTrue(
            "Redirect should contain a status parameter",
            redirect.contains("status=")
        );
    }

    public void testPostSendMessageWithoutSendParamRedirectsToJsp() throws Exception {
        Map<String, Object> message = SendMessageBetweenUsersData.record(SendMessageBetweenUsersData.forNeed("message text"));

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/SendMessage.do")
            .param("recipient", "vmp-test-1")
            .param("sender", "vmp-test-2")
            .param("subject", "vmp-test-subject")
            .param("msg", (String) message.get("msg"));
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String redirect = res.redirect();
        assertNotNull("Expected a redirect from POST /SendMessage.do without send param", redirect);
        assertTrue(
            "Redirect should point to SendMessage.jsp",
            redirect.contains("/vulnerability/SendMessage.jsp")
        );
        assertTrue(
            "Redirect should contain a status parameter",
            redirect.contains("status=")
        );
    }

    public void testPostSendMessageWithSendParamRedirectsToJspWithStatus() throws Exception {
        Map<String, Object> message = SendMessageBetweenUsersData.record(SendMessageBetweenUsersData.forNeed("message text"));

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/SendMessage.do")
            .param("recipient", "vmp-test-1")
            .param("sender", "vmp-test-2")
            .param("subject", "vmp-test-subject")
            .param("msg", (String) message.get("msg"))
            .param("send", "Send");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String redirect = res.redirect();
        assertNotNull("Expected a redirect from POST /SendMessage.do with send param", redirect);
        assertTrue(
            "Redirect should point to SendMessage.jsp",
            redirect.contains("/vulnerability/SendMessage.jsp")
        );
        assertTrue(
            "Redirect should contain a status parameter",
            redirect.contains("status=")
        );
    }
}
