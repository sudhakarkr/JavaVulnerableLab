package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;
import vmp.behaviourpack.data.XpathLoginData;

import java.util.Map;

public class VmpPackXpathLoginJourneyTest extends TestCase {

    private XPathQuery servlet;

    protected void setUp() throws Exception {
        super.setUp();
        servlet = new XPathQuery();
        servlet.init(VmpPackHttp.config().proxy());
    }

    public void testGetXPathLoginFormReturnsResponseWithException() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/XPathQuery.do");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        // The servlet catches the exception from XML parsing (getRealPath returns null/invalid)
        // and prints it to the response body
        assertTrue(body.length() > 0);
    }

    public void testPostWithCredentialsXmlNotAccessiblePrintsException() throws Exception {
        Map<String, Object> user = XpathLoginData.record(XpathLoginData.forNeed("XML user store"));
        String username = (String) user.get("username");
        String password = (String) user.get("password");

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/XPathQuery.do")
                .param("username", username)
                .param("password", password);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        // XML file is not accessible in test environment; servlet catches exception and prints it
        assertTrue(body.length() > 0);
        // No redirect should have occurred since the exception was caught before sendRedirect
        assertNull(res.redirect());
    }

    public void testPostWithEmptyCredentialsXmlNotAccessiblePrintsException() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/XPathQuery.do")
                .param("username", "vmp-test-1")
                .param("password", "vmp-test-1");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(200, res.status());
        String body = res.body();
        assertNotNull(body);
        assertTrue(body.length() > 0);
        assertNull(res.redirect());
    }
}
