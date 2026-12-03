// Copied by the IDK (AgentSpeak profile) into every JaCaMo project with Python
// code, and rewritten every time the code is generated: do not edit it.
package pygateway;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Gateway between the Java code of a JaCaMo project and a Python module of
 * src/python: it runs the module in a Python process (src/python/jacamo_gateway.py)
 * and calls its functions, one at a time, exchanging a line of JSON:
 *
 *   Java   → Python   {"call": "inc", "args": [1, "a"]}
 *   Python → Java     {"ok": true, "result": 2, "events": [...]}
 *                     {"ok": false, "error": "ZeroDivisionError: ..."}
 *
 * The events are what the function asked to its artifact with jacamo_api:
 * update (or define) an observable property, or signal the agents.
 *
 * The artifacts (generated classes of src/env/tools) start a process each
 * (start), so every artifact has its own copy of the state of the module.
 * The internal actions of a library share one (shared). The process ends
 * with the artifact (close) or with the application.
 *
 * Python command: the environment variable JACAMO_PYTHON or the Java property
 * jacamo.python; by default python3 (python on Windows).
 */
public final class PythonGateway implements AutoCloseable {

    /** Folder of the Python code, relative to the folder of the project. */
    public static final String PYTHON_DIR = "src/python";

    /** Something an artifact must do after a call: update a property or signal. */
    public static final class Event {
        public final String type;
        public final String name;
        public final Object[] values;

        Event(String type, String name, Object[] values) {
            this.type = type;
            this.name = name;
            this.values = values;
        }

        public boolean isSignal() {
            return "signal".equals(type);
        }
    }

    /** The answer to a call: the value the function returned and its events. */
    public static final class Reply {
        public final Object result;
        public final List<Event> events;

        Reply(Object result, List<Event> events) {
            this.result = result;
            this.events = events;
        }

        /**
         * The values of the output parameters of an operation: the result if it
         * has one, the elements of the list (tuple) returned if it has several.
         */
        public Object[] outputs(int count) throws PythonError {
            if (count == 0)
                return new Object[0];
            if (count == 1)
                return new Object[] {result};
            if (result instanceof Object[] && ((Object[]) result).length == count)
                return (Object[]) result;
            throw new PythonError("the function must return " + count + " values (a tuple), one for each output "
                                  + "parameter, but it returned " + Json.write(result));
        }
    }

    /** The Python code failed, or its process could not run. */
    public static final class PythonError extends Exception {
        public PythonError(String message) {
            super(message);
        }
    }

    private static final Map<String, PythonGateway> SHARED = new HashMap<>();

    private final String module;
    private final Process process;
    private final BufferedWriter toPython;
    private final BufferedReader fromPython;
    private final Set<String> functions = new HashSet<>();
    private boolean closed;

    /** A new Python process for a module of src/python (for an artifact). */
    public static PythonGateway start(String module) throws PythonError {
        return new PythonGateway(module);
    }

    /** The Python process of a module shared by all its users (for internal actions). */
    public static PythonGateway shared(String module) throws PythonError {
        synchronized (SHARED) {
            PythonGateway g = SHARED.get(module);
            if (g == null || g.closed) {
                g = new PythonGateway(module);
                SHARED.put(module, g);
            }
            return g;
        }
    }

    private PythonGateway(String module) throws PythonError {
        this.module = module;
        File dir = new File(System.getProperty("user.dir"), PYTHON_DIR);
        File runner = new File(dir, "jacamo_gateway.py");
        File code = new File(dir, module);
        if (!code.isFile())
            throw new PythonError("the Python module " + PYTHON_DIR + "/" + module + " does not exist (run the "
                                  + "application from the folder of the project: ./gradlew run)");
        List<String> cmd = new ArrayList<>();
        cmd.add(pythonCommand());
        cmd.add("-u");
        cmd.add(runner.getAbsolutePath());
        cmd.add(code.getAbsolutePath());
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            // the module runs in the folder of the project, as the agents and artifacts
            pb.directory(new File(System.getProperty("user.dir")));
            // what the module prints (print) goes to the console of the application
            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
            pb.environment().put("PYTHONIOENCODING", "utf-8");
            process = pb.start();
        } catch (IOException e) {
            throw new PythonError("Python cannot run (" + cmd.get(0) + ": " + e.getMessage() + "). Install Python 3 or "
                                  + "give its command in the environment variable JACAMO_PYTHON");
        }
        toPython = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        fromPython = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
        Runtime.getRuntime().addShutdownHook(new Thread(process::destroy));
        Map<String, Object> hello = receive();
        if (!Boolean.TRUE.equals(hello.get("ok"))) {
            close();
            throw new PythonError(PYTHON_DIR + "/" + module + " cannot be loaded: " + hello.get("error"));
        }
        Object fs = hello.get("functions");
        if (fs instanceof Collection)
            for (Object f : (Collection<?>) fs)
                functions.add(String.valueOf(f));
    }

    private static String pythonCommand() {
        String cmd = System.getenv("JACAMO_PYTHON");
        if (cmd == null || cmd.isBlank())
            cmd = System.getProperty("jacamo.python");
        if (cmd == null || cmd.isBlank())
            cmd = System.getProperty("os.name", "").toLowerCase().contains("win") ? "python" : "python3";
        return cmd.trim();
    }

    /** Whether the module has a function with that name. */
    public synchronized boolean has(String function) {
        return functions.contains(function);
    }

    /** The functions of the module that can be called. */
    public synchronized Set<String> functions() {
        return Collections.unmodifiableSet(functions);
    }

    /** Calls a function of the module with the given arguments. */
    public synchronized Reply call(String function, Object... args) throws PythonError {
        if (closed)
            throw new PythonError("the Python process of " + module + " has ended");
        Map<String, Object> request = new HashMap<>();
        request.put("call", function);
        request.put("args", args == null ? new Object[0] : args);
        try {
            toPython.write(Json.write(request));
            toPython.write('\n');
            toPython.flush();
        } catch (IOException e) {
            close();
            throw new PythonError("the Python process of " + module + " has ended (" + e.getMessage() + ")");
        }
        Map<String, Object> answer = receive();
        List<Event> events = new ArrayList<>();
        Object evs = answer.get("events");
        if (evs instanceof Collection)
            for (Object o : (Collection<?>) evs)
                if (o instanceof Map) {
                    Map<?, ?> e = (Map<?, ?>) o;
                    Object values = toJava(e.get("values"));
                    events.add(new Event(String.valueOf(e.get("type")), String.valueOf(e.get("name")),
                                         values instanceof Object[] ? (Object[]) values : new Object[0]));
                }
        if (!Boolean.TRUE.equals(answer.get("ok")))
            throw new PythonError(module + ", " + function + ": " + answer.get("error"));
        return new Reply(toJava(answer.get("result")), events);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> receive() throws PythonError {
        String line;
        try {
            line = fromPython.readLine();
        } catch (IOException e) {
            line = null;
        }
        if (line == null) {
            close();
            throw new PythonError("the Python process of " + module + " has ended (its errors are in the console)");
        }
        Object answer;
        try {
            answer = Json.read(line);
        } catch (RuntimeException e) {
            throw new PythonError(e.getMessage());
        }
        if (!(answer instanceof Map))
            throw new PythonError("unexpected answer from Python: " + line);
        return (Map<String, Object>) answer;
    }

    /**
     * JSON lists become arrays, which CArtAgO gives to the agents as lists, and
     * objects (Python dicts) lists of pairs [[key, value], ...].
     */
    private static Object toJava(Object v) {
        if (v instanceof List) {
            List<?> l = (List<?>) v;
            Object[] a = new Object[l.size()];
            for (int i = 0; i < a.length; i++)
                a[i] = toJava(l.get(i));
            return a;
        }
        if (v instanceof Map) {
            List<Object> pairs = new ArrayList<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet())
                pairs.add(new Object[] {e.getKey(), toJava(e.getValue())});
            return pairs.toArray();
        }
        return v;
    }

    /** Ends the Python process. */
    @Override
    public synchronized void close() {
        if (closed)
            return;
        closed = true;
        try {
            toPython.close();
        } catch (IOException | RuntimeException e) {
            // the process has already ended
        }
        process.destroy();
    }
}
