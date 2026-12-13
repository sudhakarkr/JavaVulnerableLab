package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;

public class VmpPackInternalPageForwardJourneyTest extends TestCase {

    private ForwardMe servlet;

    protected void setUp() throws Exception {
        super.setUp();
        servlet = new ForwardMe();
        servlet.init(VmpPackHttp.config().proxy());
    }

    public void testGetWithLocationForwardsToInternalResource() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/ForwardMe")
                .param("location", "/index.jsp");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals("/index.jsp", req.forwardedTo());
    }

    public void testGetWithoutLocationReturnsErrorMessage() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/ForwardMe");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(req.forwardedTo());
        assertTrue(res.body().contains("Location Parameter is missing"));
    }

    public void testPostWithLocationForwardsToInternalResource() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/ForwardMe")
                .param("location", "/index.jsp");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertEquals("/index.jsp", req.forwardedTo());
    }

    public void testPostWithoutLocationReturnsErrorMessage() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/ForwardMe");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        assertNull(req.forwardedTo());
        assertTrue(res.body().contains("Location Parameter is missing"));
    }
}
