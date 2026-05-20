import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * DynamicRelationsExtractor
 *
 * Supports JIVE-style CSV traces with columns:
 * Thread, Step, Actor, Event Type, Details
 *
 * JDK 8 compatible
 */
public class DynamicRelationsExtractor {

    public static void main(String[] args) throws Exception {

        if (args.length < 4) {
            System.err.println("Usage:");
            System.err.println("java DynamicRelationsExtractor <pattern> <trace_csv> <data_root> <output_root>");
            System.exit(1);
        }

        String pattern = args[0];
        String traceCsvPath = args[1];
        String dataRoot = args[2];
        String outputRoot = args[3];

        Path staticRelationsPath =
                Paths.get(dataRoot, "output", "relations.json");

        if (!Files.exists(staticRelationsPath)) {
            throw new RuntimeException("❌ Static relations.json NOT FOUND: " + staticRelationsPath);
        }

        // -------------------------------
        // Load static relations.json
        // -------------------------------
        JSONObject root;
        try (BufferedReader br = Files.newBufferedReader(staticRelationsPath, StandardCharsets.UTF_8)) {
            root = new JSONObject(new org.json.JSONTokener(br));
        }

        JSONArray dynCalls = new JSONArray();
        JSONArray dynWrites = new JSONArray();
        JSONArray dynCreators = new JSONArray();

        int methodCalls = 0;
        int fieldWrites = 0;
        int creators = 0;

        // -------------------------------
        // Parse trace CSV
        // -------------------------------
        try (BufferedReader br = Files.newBufferedReader(Paths.get(traceCsvPath), StandardCharsets.UTF_8)) {

            String line;
            while ((line = br.readLine()) != null) {

                // Very important: CSV is quoted
                String[] cols = splitCsv(line);
                if (cols.length < 5) continue;

                String eventType = cols[3].trim();
                String details = cols[4];

                // -------------------------------
                // Method Call
                // -------------------------------
                if (eventType.equals("Method Call")) {

                    // Example:
                    // caller=SYSTEM, target=bridgepatterns1.RemoteDemo#main:1
                    String caller = extract(details, "caller=");
                    String target = extract(details, "target=");

                    if (target.contains("#")) {
                        String[] t = target.split("#");
                        String cls = t[0];
                        String meth = t[1];

                        JSONObject o = new JSONObject();
                        o.put("caller_obj", caller);
                        o.put("caller_meth", "");
                        o.put("callee_obj", cls);
                        o.put("callee_meth", meth);

                        dynCalls.put(o);
                        methodCalls++;
                    }
                }

                // -------------------------------
                // Variable Write
                // -------------------------------
                else if (eventType.equals("Variable Write")) {

                    // Example:
                    // context=bridgepatterns1.RemoteDemo#main:1, args=...
                    String context = extract(details, "context=");

                    JSONObject o = new JSONObject();
                    o.put("container_obj", context);
                    o.put("contained_obj", details);

                    dynWrites.put(o);
                    fieldWrites++;
                }

                // -------------------------------
                // Method Entered → Creator-instance heuristic
                // -------------------------------
                else if (eventType.equals("Method Entered")) {

                    JSONObject o = new JSONObject();
                    o.put("creator_obj", cols[0]);
                    o.put("creator_meth", "");
                    o.put("instance_obj", "<void>");
                    o.put("returned_flag", "1");

                    dynCreators.put(o);
                    creators++;
                }
            }
        }

        // -------------------------------
        // Merge into root JSON
        // -------------------------------
        root.put("dynamic_method_calls", dynCalls);
        root.put("dynamic_field_writes", dynWrites);
        root.put("dynamic_creator_instance", dynCreators);

        // -------------------------------
        // Write merged relations.json
        // -------------------------------
        Path outDir = Paths.get(outputRoot, pattern, "trace");
        Files.createDirectories(outDir);

        Path outFile = outDir.resolve("relations.json");
        try (BufferedWriter bw = Files.newBufferedWriter(outFile, StandardCharsets.UTF_8)) {
            bw.write(root.toString(2));
        }

        System.out.println("✅ Dynamic relations merged successfully");
        System.out.println("  Method calls     : " + methodCalls);
        System.out.println("  Field writes     : " + fieldWrites);
        System.out.println("  Creator-instance : " + creators);
        System.out.println("  Output           : " + outFile);
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------

    private static String extract(String text, String key) {
        int i = text.indexOf(key);
        if (i == -1) return "";
        int start = i + key.length();
        int end = text.indexOf(",", start);
        if (end == -1) end = text.length();
        return text.substring(start, end).trim();
    }

    // CSV-safe split for quoted JIVE format
    private static String[] splitCsv(String line) {
        List<String> tokens = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().replace("\"", "").trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().replace("\"", "").trim());
        return tokens.toArray(new String[0]);
    }
}
