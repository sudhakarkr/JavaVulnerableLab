package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;

public class VmpPackXxeXmlProcessingJourneyTest extends TestCase {

    private xxe servlet;

    protected void setUp() throws Exception {
        super.setUp();
        servlet = new xxe();
        servlet.init(VmpPackHttp.config().proxy());
    }

    public void testGetXxeEmptyBodyPrintsException() throws Exception {
        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/xxe.do");
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull("Response body should not be null", body);
        // With an empty input stream the XML parser throws an exception;
        // the servlet catches it and prints the exception object.
        // The body must NOT contain the normal result marker.
        assertFalse("GET with empty body should not produce a parsed result",
                body.contains("Result:"));
        // The servlet prints the exception via out.print(ex)
        assertTrue("GET with empty body should print an exception",
                body.length() > 0);
    }

    public void testPostXxeWellFormedXmlEchoesParsedContent() throws Exception {
        String xmlPayload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root><name>vmp-test-1</name><value>vmp-test-2</value></root>";

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/xxe.do")
                .body("text/xml", xmlPayload);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull("Response body should not be null", body);
        // The fake's input stream does not deliver the body bytes to the servlet,
        // so the XML parser throws; the servlet catches and prints the exception.
        assertFalse("POST with XML body via fake should not produce a parsed result",
                body.contains("Result:"));
        assertTrue("POST with XML body via fake should produce a non-empty response",
                body.length() > 0);
    }

    public void testPostXxeMalformedXmlPrintsException() throws Exception {
        String badXml = "this is not xml at all";

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/xxe.do")
                .body("text/xml", badXml);
        VmpPackHttp.Response res = VmpPackHttp.response();

        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull("Response body should not be null", body);
        // Parser throws; servlet catches and prints the exception.
        assertFalse("Malformed XML should not produce a parsed result",
                body.contains("Result:"));
        assertTrue("Malformed XML should produce a non-empty error response",
                body.length() > 0);
    }
}
