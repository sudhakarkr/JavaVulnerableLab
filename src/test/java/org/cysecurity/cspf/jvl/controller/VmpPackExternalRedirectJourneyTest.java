package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;

public class VmpPackExternalRedirectJourneyTest extends TestCase {

    private Open servlet;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        servlet = new Open();
        servlet.init(VmpPackHttp.config().proxy());
    }

    // GET /Open with a url parameter redirects to the supplied URL
    public void testGetWithUrlParameterRedirects() throws Exception {
        String destinationUrl = "http://vmp-test-1.example.com/landing";
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/Open")
                .param("url", destinationUrl);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(destinationUrl, res.redirect());
    }

    // GET /Open without a url parameter returns a message instead of redirecting
    public void testGetWithoutUrlParameterShowsMessage() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/Open");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(res.redirect());
        assertTrue(res.body().contains("Missing url parameter"));
    }

    // POST /Open with a url parameter redirects to the supplied URL
    public void testPostWithUrlParameterRedirects() throws Exception {
        String destinationUrl = "http://vmp-test-1.example.com/post-landing";
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/Open")
                .param("url", destinationUrl);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals(destinationUrl, res.redirect());
    }

    // POST /Open without a url parameter returns a message instead of redirecting
    public void testPostWithoutUrlParameterShowsMessage() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/Open");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(res.redirect());
        assertTrue(res.body().contains("Missing url parameter"));
    }
}
