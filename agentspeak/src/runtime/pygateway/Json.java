// Copied by the IDK (AgentSpeak profile) into every JaCaMo project with Python
// code, and rewritten every time the code is generated: do not edit it.
package pygateway;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The JSON that the Java gateway and the Python runner exchange: numbers,
 * strings, booleans, null, lists (Java arrays and collections) and objects
 * (maps). Other values are sent as their text.
 */
final class Json {

    private Json() {}

    static String write(Object value) {
        StringBuilder sb = new StringBuilder();
        write(value, sb);
        return sb.toString();
    }

    private static void write(Object v, StringBuilder sb) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof Boolean) {
            sb.append(v);
        } else if (v instanceof Double || v instanceof Float) {
            double d = ((Number) v).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                sb.append("null");
            else if (d == Math.rint(d) && Math.abs(d) < 1e15)
                sb.append((long) d); // Jason numbers are doubles: 3.0 is 3 for Python
            else
                sb.append(d);
        } else if (v instanceof Number) {
            sb.append(v);
        } else if (v instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                writeString(String.valueOf(e.getKey()), sb);
                sb.append(':');
                write(e.getValue(), sb);
            }
            sb.append('}');
        } else if (v instanceof Collection) {
            sb.append('[');
            boolean first = true;
            for (Object o : (Collection<?>) v) {
                if (!first) sb.append(',');
                first = false;
                write(o, sb);
            }
            sb.append(']');
        } else if (v.getClass().isArray()) {
            sb.append('[');
            for (int i = 0; i < Array.getLength(v); i++) {
                if (i > 0) sb.append(',');
                write(Array.get(v, i), sb);
            }
            sb.append(']');
        } else {
            writeString(v.toString(), sb);
        }
    }

    private static void writeString(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20)
                        sb.append(String.format("\\u%04x", (int) c));
                    else
                        sb.append(c);
            }
        }
        sb.append('"');
    }

    /** Reads a JSON value: Map, List, String, Integer, Long, Double, Boolean or null. */
    static Object read(String text) {
        Reader r = new Reader(text);
        Object v = r.value();
        r.spaces();
        if (r.pos != text.length())
            throw r.error("unexpected text");
        return v;
    }

    private static final class Reader {
        final String s;
        int pos;

        Reader(String s) {
            this.s = s;
        }

        IllegalArgumentException error(String what) {
            return new IllegalArgumentException("bad JSON from Python (" + what + " at " + pos + "): " + s);
        }

        void spaces() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos)))
                pos++;
        }

        Object value() {
            spaces();
            if (pos >= s.length())
                throw error("end of text");
            char c = s.charAt(pos);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (s.startsWith("null", pos)) { pos += 4; return null; }
            if (s.startsWith("NaN", pos)) { pos += 3; return Double.NaN; }
            if (s.startsWith("Infinity", pos)) { pos += 8; return Double.POSITIVE_INFINITY; }
            if (s.startsWith("-Infinity", pos)) { pos += 9; return Double.NEGATIVE_INFINITY; }
            return number();
        }

        Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            pos++;
            spaces();
            if (s.charAt(pos) == '}') { pos++; return m; }
            while (true) {
                spaces();
                String key = string();
                spaces();
                if (s.charAt(pos++) != ':') throw error("':' expected");
                m.put(key, value());
                spaces();
                char c = s.charAt(pos++);
                if (c == '}') return m;
                if (c != ',') throw error("',' expected");
            }
        }

        List<Object> array() {
            List<Object> l = new ArrayList<>();
            pos++;
            spaces();
            if (s.charAt(pos) == ']') { pos++; return l; }
            while (true) {
                l.add(value());
                spaces();
                char c = s.charAt(pos++);
                if (c == ']') return l;
                if (c != ',') throw error("',' expected");
            }
        }

        String string() {
            if (s.charAt(pos) != '"') throw error("string expected");
            pos++;
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c != '\\') { sb.append(c); continue; }
                char e = s.charAt(pos++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u': sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; break;
                    default: sb.append(e);
                }
            }
        }

        Object number() {
            int start = pos;
            while (pos < s.length() && "+-0123456789.eE".indexOf(s.charAt(pos)) >= 0)
                pos++;
            String n = s.substring(start, pos);
            if (n.isEmpty()) throw error("value expected");
            if (n.contains(".") || n.contains("e") || n.contains("E"))
                return Double.parseDouble(n);
            try {
                long l = Long.parseLong(n);
                return l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE ? (Object) (int) l : (Object) l;
            } catch (NumberFormatException e) {
                return Double.parseDouble(n);
            }
        }
    }
}
