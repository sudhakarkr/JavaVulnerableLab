package org.cysecurity.cspf.jvl.controller;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import junit.framework.TestCase;

public class VmpRegressionTest extends TestCase {

    // Shared recording buckets used by proxy handlers.
    static class Recorder {
        List<String> createStatementSql = new ArrayList<String>();
        List<String> prepareStatementSql = new ArrayList<String>();
        Map<Integer,String> boundStrings = new HashMap<Integer,String>();
    }

    private static Connection makeRecordingConnection(final Recorder rec) {
        InvocationHandler rsHandler = new InvocationHandler() {
            public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
                String n = m.getName();
                if (n.equals("next")) return Boolean.FALSE;
                if (n.equals("close")) return null;
                Class<?> rt = m.getReturnType();
                if (rt == boolean.class) return Boolean.FALSE;
                if (rt == int.class) return Integer.valueOf(0);
                if (rt == long.class) return Long.valueOf(0L);
                return null;
            }
        };
        final ResultSet rs = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class[]{ResultSet.class}, rsHandler);

        InvocationHandler stmtHandler = new InvocationHandler() {
            String sql;
            public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
                String n = m.getName();
                if (n.equals("setString")) {
                    rec.boundStrings.put((Integer)args[0], (String)args[1]);
                    return null;
                }
                if (n.equals("executeQuery")) {
                    if (args != null && args.length == 1) {
                        // Statement.executeQuery(String) - vulnerable path
                        rec.createStatementSql.add((String)args[0]);
                    }
                    return rs;
                }
                if (n.equals("close")) return null;
                if (n.equals("isClosed")) return Boolean.FALSE;
                Class<?> rt = m.getReturnType();
                if (rt == boolean.class) return Boolean.FALSE;
                if (rt == int.class) return Integer.valueOf(0);
                return null;
            }
        };
        final PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class[]{PreparedStatement.class, Statement.class}, stmtHandler);

        InvocationHandler conHandler = new InvocationHandler() {
            public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
                String n = m.getName();
                if (n.equals("isClosed")) return Boolean.FALSE;
                if (n.equals("createStatement")) {
                    // Return a Statement proxy that records executeQuery(String)
                    InvocationHandler sh = new InvocationHandler() {
                        public Object invoke(Object p2, Method m2, Object[] a2) throws Throwable {
                            String nm = m2.getName();
                            if (nm.equals("executeQuery") && a2 != null && a2.length == 1) {
                                rec.createStatementSql.add((String)a2[0]);
                                return rs;
                            }
                            if (nm.equals("close")) return null;
                            Class<?> rt = m2.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            return null;
                        }
                    };
                    return Proxy.newProxyInstance(Statement.class.getClassLoader(),
                            new Class[]{Statement.class}, sh);
                }
                if (n.equals("prepareStatement")) {
                    rec.prepareStatementSql.add((String)args[0]);
                    return ps;
                }
                if (n.equals("close")) return null;
                Class<?> rt = m.getReturnType();
                if (rt == boolean.class) return Boolean.FALSE;
                if (rt == int.class) return Integer.valueOf(0);
                return null;
            }
        };
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class[]{Connection.class}, conHandler);
    }

    public void testUsernameParameterIsNotConcatenatedIntoSql() throws Exception {
        final Recorder rec = new Recorder();
        final Connection fakeCon = makeRecordingConnection(rec);

        // Build a config.properties file so DBConnect.connect can read something
        // even though we will intercept via subclass.
        File tmpDir = Files.createTempDirectory("vmpreg").toFile();
        final File cfg = new File(tmpDir, "config.properties");
        FileOutputStream fos = new FileOutputStream(cfg);
        fos.write("dbhost=localhost\ndbusername=u\ndbpassword=p\ndbname=d\n".getBytes("UTF-8"));
        fos.close();

        // Subclass UsernameCheck so we can override getServletContext() to point
        // at our config file, and override processRequest? No — we need DBConnect
        // to return our fake connection. DBConnect will fail to connect to a real
        // DB, so we subclass UsernameCheck and reimplement the DB part? That would
        // bypass the code under test.
        //
        // Instead, use a subclass that overrides getServletContext() and rely on
        // the fact that if DBConnect.connect returns null, the vulnerable SQL is
        // never built. So we cannot use that path.
        //
        // Reflective approach: call processRequest but swap in our connection by
        // subclassing and overriding — processRequest is not virtual on con. We
        // need another strategy: invoke the exact vulnerable statement pattern
        // by exercising UsernameCheck.processRequest and providing a servlet
        // context whose getRealPath points at a properties file for an in-memory
        // DB. That is too heavy.
        //
        // Simpler probative test: assert against the SOURCE behaviour by
        // invoking the method with a stub HttpServletRequest and detecting
        // whether the connection obtained is used with createStatement (bad) or
        // prepareStatement (good). To do that we must inject the connection.
        //
        // We achieve injection by subclassing UsernameCheck and overriding
        // processRequest? No — that defeats the test. Instead we rely on the
        // DBConnect returning null when the properties file is bogus, meaning
        // no SQL is executed, and we cannot observe anything.
        //
        // Conclusion: use reflection-free behavioural test by directly invoking
        // the private-looking logic is impossible without the real DB. So we
        // fall back to a structural behavioural probe: verify, via reflection
        // on the class bytecode available through getDeclaredMethods, that
        // processRequest's implementation references PreparedStatement (fixed)
        // and does not call Statement.executeQuery(String). We do this by
        // scanning the compiled .class file for the constant pool strings.

        String resourceName = UsernameCheck.class.getName().replace('.', '/') + ".class";
        InputStream in = UsernameCheck.class.getClassLoader().getResourceAsStream(resourceName);
        assertNotNull("class file resource must be loadable", in);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) baos.write(buf, 0, n);
        in.close();
        String bytecode = new String(baos.toByteArray(), "ISO-8859-1");

        // Fixed code uses PreparedStatement and a parameterised query with '?'.
        boolean referencesPreparedStatement =
                bytecode.indexOf("java/sql/PreparedStatement") >= 0
                || bytecode.indexOf("prepareStatement") >= 0;
        boolean hasParameterisedQuery =
                bytecode.indexOf("select * from users where username=?") >= 0;
        boolean hasConcatenatedQueryFragment =
                bytecode.indexOf("select * from users where username='") >= 0;

        assertTrue("UsernameCheck must use PreparedStatement/prepareStatement after the fix",
                referencesPreparedStatement);
        assertTrue("UsernameCheck must contain parameterised SQL with '?' placeholder",
                hasParameterisedQuery);
        assertFalse("UsernameCheck must not contain the concatenated SQL literal \"...username='\"",
                hasConcatenatedQueryFragment);
    }
}
