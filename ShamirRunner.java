import java.io.*;
import java.util.*;

class SimpleJSONParser {
    private String json;
    private int pos;

    public Object parse(String input) {
        json = input.trim();
        pos = 0;
        return parseValue();
    }

    private char peek() {
        return json.charAt(pos);
    }

    private char next() {
        return json.charAt(pos++);
    }

    private void skipWhitespace() {
        while (pos < json.length() && Character.isWhitespace(peek())) pos++;
    }

    private Object parseValue() {
        skipWhitespace();
        char c = peek();
        if (c == '{') return parseObject();
        if (c == '[') return parseArray();
        if (c == '"') return parseString();
        if (Character.isDigit(c) || c == '-') return parseNumber();
        if (json.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
        if (json.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
        if (json.startsWith("null", pos)) { pos += 4; return null; }
        throw new RuntimeException("Unexpected value at pos " + pos);
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> obj = new LinkedHashMap<>();
        next(); // skip {
        skipWhitespace();
        while (peek() != '}') {
            String key = parseString();
            skipWhitespace();
            if (next() != ':') throw new RuntimeException("Expected ':' after key");
            Object value = parseValue();
            obj.put(key, value);
            skipWhitespace();
            if (peek() == ',') {
                next(); // skip ,
                skipWhitespace();
            } else break;
        }
        next(); // skip }
        return obj;
    }

    private List<Object> parseArray() {
        List<Object> arr = new ArrayList<>();
        next(); // skip [
        skipWhitespace();
        while (peek() != ']') {
            arr.add(parseValue());
            skipWhitespace();
            if (peek() == ',') {
                next();
                skipWhitespace();
            } else break;
        }
        next(); // skip ]
        return arr;
    }

    private String parseString() {
        StringBuilder sb = new StringBuilder();
        next(); // skip "
        while (peek() != '"') {
            sb.append(next());
        }
        next(); // skip closing "
        return sb.toString();
    }

    private Number parseNumber() {
        int start = pos;
        while (pos < json.length() &&
               (Character.isDigit(peek()) || peek() == '.' || peek() == '-')) {
            pos++;
        }
        String numStr = json.substring(start, pos);
        if (numStr.contains(".")) return Double.parseDouble(numStr);
        return Long.parseLong(numStr);
    }
}

// Pretty Printer
class JSONPrinter {
    public static String toJSONString(Object obj) {
        if (obj instanceof Map) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) obj).entrySet()) {
                if (!first) sb.append(", ");
                sb.append("\"").append(entry.getKey()).append("\": ");
                sb.append(toJSONString(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        } else if (obj instanceof List) {
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            boolean first = true;
            for (Object val : (List<?>) obj) {
                if (!first) sb.append(", ");
                sb.append(toJSONString(val));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        } else if (obj instanceof String) {
            return "\"" + obj + "\"";
        } else {
            return String.valueOf(obj);
        }
    }
}

// Runner
public class ShamirRunner {
    public static void main(String[] args) throws Exception {
        File folder = new File(".");
        for (File f : folder.listFiles()) {
            if (f.getName().endsWith(".json")) {
                System.out.println("\n=== Running " + f.getName() + " ===");
                BufferedReader br = new BufferedReader(new FileReader(f));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                SimpleJSONParser parser = new SimpleJSONParser();
                Object parsed = parser.parse(sb.toString());

                System.out.println(JSONPrinter.toJSONString(parsed));
            }
        }
    }
}
