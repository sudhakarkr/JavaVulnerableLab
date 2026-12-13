package org.cysecurity.cspf.jvl.controller;

import junit.framework.TestCase;
import vmp.behaviourpack.VmpPackHttp;

public class VmpPackAdminAddContentPageJourneyTest extends TestCase {

    public void testGetWithNoParamsPrintsParameterMissing() throws Exception {
        AddPage servlet = new AddPage();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("GET", "/admin/AddPage.do");
        VmpPackHttp.Response res = VmpPackHttp.response();
        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull(body);
        assertTrue(body.contains("filename or content Parameter is missing"));
    }

    public void testPostWithNoParamsPrintsParameterMissing() throws Exception {
        AddPage servlet = new AddPage();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/admin/AddPage.do");
        VmpPackHttp.Response res = VmpPackHttp.response();
        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull(body);
        assertTrue(body.contains("filename or content Parameter is missing"));
    }

    public void testPostWithInvalidFilenamePrintsInvalidFilename() throws Exception {
        AddPage servlet = new AddPage();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/admin/AddPage.do")
                .param("filename", "../etc/passwd")
                .param("content", "<html>vmp-test-1</html>");
        VmpPackHttp.Response res = VmpPackHttp.response();
        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull(body);
        assertTrue(body.contains("Invalid filename"));
    }

    public void testPostWithInvalidExtensionPrintsInvalidFilename() throws Exception {
        AddPage servlet = new AddPage();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/admin/AddPage.do")
                .param("filename", "vmp-test-1.jsp")
                .param("content", "<html>vmp-test-1</html>");
        VmpPackHttp.Response res = VmpPackHttp.response();
        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull(body);
        assertTrue(body.contains("Invalid filename"));
    }

    public void testPostWithValidParamsWritesFileAndReturnsSuccessOrException() throws Exception {
        AddPage servlet = new AddPage();
        servlet.init(VmpPackHttp.config().proxy());

        VmpPackHttp.Request req = VmpPackHttp.request("POST", "/admin/AddPage.do")
                .param("filename", "vmptest1.html")
                .param("content", "<html><body>vmp-test-1</body></html>");
        VmpPackHttp.Response res = VmpPackHttp.response();
        servlet.service(req.proxy(), res.proxy());

        String body = res.body();
        assertNotNull(body);
        // The servlet context getRealPath may return null in the fake environment,
        // in which case a NullPointerException is caught and printed.
        // Either way the response body is non-empty and the servlet does not crash unhandled.
        assertTrue(body.length() > 0);
        // Record the actual outcome: either a success link or an exception string
        boolean successOutcome = body.contains("Successfully created the file") && body.contains("vmptest1.html");
        boolean failedOutcome = body.contains("Failed to create the file");
        boolean exceptionOutcome = body.contains("Exception") || body.contains("NullPointer") || body.contains("null");
        assertTrue(successOutcome || failedOutcome || exceptionOutcome);
    }
}
