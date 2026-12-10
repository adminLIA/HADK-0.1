// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.service.tool.ToolExecutionResult;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The remote MCP servers of the model (MCPServer with Location remote): the
 * environment of another node. Each one is described in
 * src/resources/harness/mcp/&lt;server&gt;.properties: its transport, its endpoint
 * and the operations it exposes (HExposes), with the names of their
 * parameters, so that the positional arguments of the agent become the named
 * arguments of the MCP tool. Only those operations can be called. One client
 * per server, opened on the first call and closed when the JVM ends.
 */
final class Mcp {

    private static final Map<String, McpClient> CLIENTS = new ConcurrentHashMap<>();
    private static final AtomicLong IDS = new AtomicLong();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            for (McpClient c : CLIENTS.values())
                try {
                    c.close();
                } catch (Exception e) {
                    // closing
                }
        }));
    }

    private Mcp() {
    }

    /** Calls operation op of the server with the arguments, in the order of its parameters: the result, as text. */
    static String call(String server, String op, List<Object> args) throws Exception {
        Config s = Config.mcp(server);
        if (!s.list("tools").contains(op))
            throw new IllegalArgumentException(op + " is not an operation that MCP server " + server
                                               + " exposes in the model (HExposes)");
        List<String> params = s.list("tool." + op + ".params");
        if (params.size() != args.size())
            throw new IllegalArgumentException(op + " of MCP server " + server + " takes " + params.size()
                                               + " arguments " + params + ", not " + args.size());
        Map<String, Object> named = new LinkedHashMap<>();
        for (int i = 0; i < params.size(); i++)
            named.put(params.get(i), args.get(i));
        ToolExecutionResult r = client(s).executeTool(ToolExecutionRequest.builder()
                .id("hadk" + IDS.incrementAndGet()).name(op).arguments(Json.write(named)).build());
        if (r.isError())
            throw new IllegalStateException(r.resultText());
        return r.resultText();
    }

    static long timeoutMs(String server) {
        return Config.mcp(server).number("timeout", 30) * 1000L;
    }

    private static McpClient client(Config s) {
        try {
            return connect(s);
        } catch (RuntimeException e) {
            Throwable root = e;
            while (root.getCause() != null && root.getCause() != root)
                root = root.getCause();
            throw new IllegalStateException("cannot reach MCP server " + s.id + " at " + s.get("endpoint") + " ("
                                            + root.getClass().getSimpleName()
                                            + (root.getMessage() == null ? "" : ": " + root.getMessage()) + ")", e);
        }
    }

    private static McpClient connect(Config s) {
        return CLIENTS.computeIfAbsent(s.id, id -> {
            Duration timeout = Duration.ofSeconds(s.number("timeout", 30));
            String endpoint = s.get("endpoint");
            McpTransport transport = s.get("transport", "http").equals("stdio")
                ? StdioMcpTransport.builder().command(words(endpoint)).build()
                : StreamableHttpMcpTransport.builder().url(endpoint).timeout(timeout).build();
            DefaultMcpClient.Builder b = DefaultMcpClient.builder().key(id).clientName("hadk").transport(transport)
                .toolExecutionTimeout(timeout).initializationTimeout(timeout);
            if (!s.get("protocolVersion").isEmpty())
                b.protocolVersion(s.get("protocolVersion"));
            return b.build();
        });
    }

    /** The words of a command line; "quoted words" may have spaces. */
    private static List<String> words(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder w = new StringBuilder();
        boolean quoted = false, any = false;
        for (char ch : line.toCharArray()) {
            if (ch == '"') {
                quoted = !quoted;
                any = true;
            } else if (Character.isWhitespace(ch) && !quoted) {
                if (any)
                    result.add(w.toString());
                w.setLength(0);
                any = false;
            } else {
                w.append(ch);
                any = true;
            }
        }
        if (any)
            result.add(w.toString());
        return result;
    }
}
