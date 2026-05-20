// StaticSynthesizer.java
// Synthesizes dynamic+static relations for projects under pizzaFactory/pima/*
// Adds computed class_equal relations (share_interface, share_parent)
// Writes CSVs and relations.json into output_pmart/<project>/

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.ExplicitConstructorInvocationStmt;
import com.github.javaparser.ast.Node;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class StaticSynthesizer {

    private static final Path PMART_ROOT = Paths.get( "pima");
    private static final Path OUTPUT_BASE = Paths.get("output_pmart");

    public static void main(String[] args) throws Exception {
        if (!Files.exists(PMART_ROOT) || !Files.isDirectory(PMART_ROOT)) {
            System.err.println("PMART root not found: " + PMART_ROOT.toAbsolutePath());
            return;
        }

        JavaParser parser = new JavaParser();

        List<Path> projectDirs = Files.list(PMART_ROOT)
                .filter(Files::isDirectory)
                .collect(Collectors.toList());

        System.out.println("Found " + projectDirs.size() + " projects under " + PMART_ROOT.toAbsolutePath());

        for (Path proj : projectDirs) {
            String projName = proj.getFileName().toString();
            System.out.println("\n=== Synthesizing dynamics for: " + projName + " ===");

            // collect java files
            List<Path> javaFiles = new ArrayList<>();
            Files.walk(proj)
                    .filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(javaFiles::add);

            if (javaFiles.isEmpty()) {
                System.out.println("[SKIP] no java files for " + projName);
                continue;
            }

            Path outFolder = OUTPUT_BASE.resolve(projName);
            Files.createDirectories(outFolder);

            // make these final so lambdas can capture them (we will not reassign the list reference)
            final List<String[]> dynCalls = new ArrayList<>();       // caller_obj, caller_meth, callee_obj, callee_meth
            final List<String[]> dynFields = new ArrayList<>();      // container_obj, contained_obj
            final List<String[]> creators = new ArrayList<>();       // creator_obj, creator_meth, instance_obj, returned_flag

            // accumulate static rows in case static CSVs are not present
            final List<String[]> parentChildRows = new ArrayList<>();   // parent, child
            final List<String[]> interfaceImplRows = new ArrayList<>(); // interface, implementation
            final List<String[]> interfaceExtRows = new ArrayList<>();  // parent_interface, child_interface
            final List<String[]> staticMethodRows = new ArrayList<>();  // class, method

            for (Path file : javaFiles) {
                String src = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                Optional<CompilationUnit> res = parser.parse(src).getResult();
                if (!res.isPresent()) {
                    System.err.println("Failed to parse: " + file);
                    continue;
                }
                CompilationUnit cu = res.get();

                String pkg = cu.getPackageDeclaration().map(PackageDeclaration::getNameAsString).orElse("");

                // collect static facts from AST as well
                for (ClassOrInterfaceDeclaration decl : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                    String fqName = buildFQName(decl, pkg);

                    // Parent-child (extends)
                    if (!decl.getExtendedTypes().isEmpty()) {
                        decl.getExtendedTypes().forEach(ext -> {
                            String parentName = ext.getNameAsString();
                            parentChildRows.add(new String[]{parentName, fqName});
                        });
                    }

                    // Interface extends interface
                    if (decl.isInterface() && !decl.getExtendedTypes().isEmpty()) {
                        decl.getExtendedTypes().forEach(ext -> {
                            String parentIface = ext.getNameAsString();
                            interfaceExtRows.add(new String[]{parentIface, fqName});
                        });
                    }

                    // class implements interface(s)
                    if (!decl.isInterface() && !decl.getImplementedTypes().isEmpty()) {
                        decl.getImplementedTypes().forEach(impl -> {
                            String iface = impl.getNameAsString();
                            interfaceImplRows.add(new String[]{iface, fqName});
                        });
                    }

                    // static methods
                    for (com.github.javaparser.ast.body.MethodDeclaration m : decl.getMethods()) {
                        if (m.getModifiers().contains(com.github.javaparser.ast.Modifier.staticModifier())) {
                            String methodName = m.getNameAsString();
                            staticMethodRows.add(new String[]{fqName, methodName});
                        }
                    }

                    // 1) constructor calls (explicit "this(...)" or "super(...)" inside constructors) - record as creation
                    decl.findAll(ExplicitConstructorInvocationStmt.class).forEach(consStmt -> {
                        String enclosingMeth = enclosingMethodName(consStmt, fqName);
                        String instanceObj = fqName + "_ctor";
                        creators.add(new String[]{fqName, enclosingMeth, instanceObj, "0"});
                    });

                    // 2) 'new' expressions -> creators
                    decl.findAll(ObjectCreationExpr.class).forEach(oce -> {
                        String enclosingMeth = enclosingMethodName(oce, fqName);
                        String typeName = oce.getType().asString();
                        String instanceObj = typeName + "_new";
                        creators.add(new String[]{fqName, enclosingMeth, instanceObj, "0"});
                    });

                    // 3) method call expressions -> dynamic_method_calls (approximate)
                    decl.findAll(MethodCallExpr.class).forEach(mce -> {
                        String enclosingMeth = enclosingMethodName(mce, fqName);
                        String callerObj = fqName;
                        String callerMeth = enclosingMeth;

                        String calleeObj = "";
                        String calleeMeth = mce.getNameAsString();
                        if (mce.getScope().isPresent()) {
                            Expression scope = mce.getScope().get();
                            if (scope instanceof ThisExpr) {
                                calleeObj = fqName;
                            } else if (scope instanceof NameExpr) {
                                calleeObj = ((NameExpr) scope).getNameAsString();
                            } else {
                                calleeObj = scope.toString();
                            }
                        } else {
                            calleeObj = fqName;
                        }

                        dynCalls.add(new String[]{callerObj, callerMeth, calleeObj, calleeMeth});
                    });

                    // 4) assignments / field writes -> dynamic_field_writes
                    decl.findAll(AssignExpr.class).forEach(assign -> {
                        Expression target = assign.getTarget();
                        String container = "";
                        String contained = "";
                        if (target instanceof FieldAccessExpr) {
                            FieldAccessExpr fa = (FieldAccessExpr) target;
                            Expression scope = fa.getScope();
                            container = scope.toString();
                            contained = fa.getNameAsString();
                        } else if (target instanceof NameExpr) {
                            contained = ((NameExpr) target).getNameAsString();
                            container = enclosingClassOrThis(assign, fqName);
                        } else if (target instanceof ArrayAccessExpr) {
                            container = target.toString();
                            contained = "array_element";
                        } else {
                            container = enclosingClassOrThis(assign, fqName);
                            contained = target.toString();
                        }
                        dynFields.add(new String[]{container, contained});
                    });

                    // field initializers -> field writes
                    decl.findAll(com.github.javaparser.ast.body.FieldDeclaration.class).forEach(fd -> {
                        fd.getVariables().forEach(var -> {
                            if (var.getInitializer().isPresent()) {
                                String container = fqName;
                                String contained = var.getNameAsString();
                                dynFields.add(new String[]{container, contained});
                            }
                        });
                    });
                }
            }

            // deduplicate rows in-place (do NOT reassign dynCalls/dynFields/creators)
            dedupInPlace(dynCalls);
            dedupInPlace(dynFields);
            dedupInPlace(creators);

            dedupInPlace(parentChildRows);
            dedupInPlace(interfaceImplRows);
            dedupInPlace(interfaceExtRows);
            dedupInPlace(staticMethodRows);

            // write CSVs
            writeCsv(outFolder.resolve("dynamic_method_calls.csv"),
                    Arrays.asList("caller_obj", "caller_meth", "callee_obj", "callee_meth"), dynCalls);

            writeCsv(outFolder.resolve("dynamic_field_writes.csv"),
                    Arrays.asList("container_obj", "contained_obj"), dynFields);

            writeCsv(outFolder.resolve("dynamic_creator_instance.csv"),
                    Arrays.asList("creator_obj", "creator_meth", "instance_obj", "returned_flag"), creators);

            writeCsv(outFolder.resolve("parent_child.csv"),
                    Arrays.asList("parent", "child"), parentChildRows);

            writeCsv(outFolder.resolve("interface_impl.csv"),
                    Arrays.asList("interface", "implementation"), interfaceImplRows);

            writeCsv(outFolder.resolve("interface_extends.csv"),
                    Arrays.asList("parent_interface", "child_interface"), interfaceExtRows);

            writeCsv(outFolder.resolve("static_methods.csv"),
                    Arrays.asList("class", "static_method"), staticMethodRows);

            // compute class_equal pairs from static facts
            List<String[]> classEqualRows = computeClassEqual(interfaceImplRows, parentChildRows);

            // write relations.json (including class_equal)
            Path relationsJson = outFolder.resolve("relations.json");
            writeRelationsJson(relationsJson,
                    parentChildRows, interfaceImplRows, interfaceExtRows, staticMethodRows,
                    dynCalls, dynFields, creators, classEqualRows);

            System.out.println("[OK] synthesized dynamics for project: " + projName +
                    " (calls=" + dynCalls.size() + " fields=" + dynFields.size() + " creators=" + creators.size() + " class_equal=" + classEqualRows.size() + ")");
        }

        System.out.println("\n[ALL DONE] Static synthesis completed.");
    }

    // ---------------- compute class_equal ----------------
    private static List<String[]> computeClassEqual(List<String[]> interfaceImpl, List<String[]> parentChild) {
        List<String[]> out = new ArrayList<>();

        // 1) share_interface: group implementations by interface
        Map<String, List<String>> implByIface = new HashMap<>();
        for (String[] r : interfaceImpl) {
            if (r.length < 2) continue;
            String iface = r[0];
            String impl = r[1];
            implByIface.computeIfAbsent(iface, k -> new ArrayList<>()).add(impl);
        }
        for (Map.Entry<String, List<String>> e : implByIface.entrySet()) {
            List<String> impls = e.getValue();
            if (impls.size() < 2) continue;
            String iface = e.getKey();
            for (int i = 0; i < impls.size(); ++i) {
                for (int j = i+1; j < impls.size(); ++j) {
                    out.add(new String[]{impls.get(i), impls.get(j), "share_interface:" + iface});
                }
            }
        }

        // 2) share_parent: group children by parent (siblings share parent)
        Map<String, List<String>> childrenByParent = new HashMap<>();
        for (String[] r : parentChild) {
            if (r.length < 2) continue;
            String parent = r[0];
            String child = r[1];
            childrenByParent.computeIfAbsent(parent, k -> new ArrayList<>()).add(child);
        }
        for (Map.Entry<String, List<String>> e : childrenByParent.entrySet()) {
            List<String> children = e.getValue();
            if (children.size() < 2) continue;
            String parent = e.getKey();
            for (int i = 0; i < children.size(); ++i) {
                for (int j = i+1; j < children.size(); ++j) {
                    out.add(new String[]{children.get(i), children.get(j), "share_parent:" + parent});
                }
            }
        }

        // dedup pairs (left,right,reason) while preserving order
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<String[]> deduped = new ArrayList<>();
        for (String[] r : out) {
            String key = r[0] + "||" + r[1] + "||" + r[2];
            if (!seen.contains(key)) {
                seen.add(key);
                deduped.add(r);
            }
        }
        return deduped;
    }

    // ---------------- utility helpers ----------------

    private static void dedupInPlace(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) return;
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<String[]> out = new ArrayList<>();
        for (String[] r : rows) {
            String key = String.join("||", r);
            if (!seen.contains(key)) {
                seen.add(key);
                out.add(r);
            }
        }
        rows.clear();
        rows.addAll(out);
    }

    private static String enclosingMethodName(Node n, String fqClass) {
        Optional<MethodDeclaration> meth = n.findAncestor(MethodDeclaration.class);
        if (meth.isPresent()) {
            return meth.get().getNameAsString();
        }
        Optional<ClassOrInterfaceDeclaration> c = n.findAncestor(ClassOrInterfaceDeclaration.class);
        if (c.isPresent()) {
            return "<clinit>";
        }
        return "<unknown>";
    }

    private static String enclosingClassOrThis(Node n, String fqClass) {
        Optional<ClassOrInterfaceDeclaration> c = n.findAncestor(ClassOrInterfaceDeclaration.class);
        if (c.isPresent()) return fqClass;
        return "this";
    }

    private static String buildFQName(ClassOrInterfaceDeclaration decl, String pkg) {
        Deque<String> names = new ArrayDeque<>();
        Node current = decl;
        while (current != null) {
            if (current instanceof ClassOrInterfaceDeclaration) {
                names.push(((ClassOrInterfaceDeclaration) current).getNameAsString());
            }
            Optional<Node> parent = current.getParentNode();
            if (!parent.isPresent()) break;
            current = parent.get();
            if (current instanceof com.github.javaparser.ast.CompilationUnit) break;
        }
        String joined = String.join(".", names);
        if (pkg != null && !pkg.isEmpty()) {
            return pkg + "." + joined;
        } else {
            return joined;
        }
    }

    private static List<String[]> readCsv(Path file, boolean skipHeader) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            boolean first = true;
            for (String line : lines) {
                if (skipHeader && first) { first = false; continue; }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                rows.add(parts);
            }
        } catch (IOException e) {
            System.err.println("Error reading CSV " + file + ": " + e.getMessage());
        }
        return rows;
    }

    private static void writeCsv(Path outFile, List<String> header, List<String[]> rows) {
        try (BufferedWriter bw = Files.newBufferedWriter(outFile, StandardCharsets.UTF_8)) {
            if (header != null && !header.isEmpty()) {
                bw.write(String.join(",", header));
                bw.newLine();
            }
            for (String[] r : rows) {
                for (int i = 0; i < r.length; ++i) {
                    String f = r[i] == null ? "" : r[i];
                    if (f.contains(",") || f.contains("\"")) {
                        f = "\"" + f.replace("\"", "\"\"") + "\"";
                    }
                    if (i > 0) bw.write(",");
                    bw.write(f);
                }
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing CSV " + outFile + ": " + e.getMessage());
        }
    }

    private static void writeRelationsJson(Path outFile,
                                           List<String[]> parentChild,
                                           List<String[]> interfaceImpl,
                                           List<String[]> interfaceExt,
                                           List<String[]> staticMethods,
                                           List<String[]> dynamicCalls,
                                           List<String[]> dynamicFields,
                                           List<String[]> creatorInstances,
                                           List<String[]> classEqual) {
        try (BufferedWriter bw = Files.newBufferedWriter(outFile, StandardCharsets.UTF_8)) {
            bw.write("{\n");

            // parent_child
            bw.write("  \"parent_child\": [\n");
            for (int i = 0; i < parentChild.size(); i++) {
                String[] r = parentChild.get(i);
                bw.write("    {\"parent\": \"" + esc(r[0]) + "\", \"child\": \"" + esc(r[1]) + "\"}");
                if (i < parentChild.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // interface_implementation
            bw.write("  \"interface_implementation\": [\n");
            for (int i = 0; i < interfaceImpl.size(); i++) {
                String[] r = interfaceImpl.get(i);
                bw.write("    {\"interface\": \"" + esc(r[0]) + "\", \"implementation\": \"" + esc(r[1]) + "\"}");
                if (i < interfaceImpl.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // interface_extends
            bw.write("  \"interface_extends\": [\n");
            for (int i = 0; i < interfaceExt.size(); i++) {
                String[] r = interfaceExt.get(i);
                bw.write("    {\"parent_interface\": \"" + esc(r[0]) + "\", \"child_interface\": \"" + esc(r[1]) + "\"}");
                if (i < interfaceExt.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // static_methods
            bw.write("  \"static_methods\": [\n");
            for (int i = 0; i < staticMethods.size(); i++) {
                String[] r = staticMethods.get(i);
                bw.write("    {\"class\": \"" + esc(r[0]) + "\", \"method\": \"" + esc(r[1]) + "\"}");
                if (i < staticMethods.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // dynamic_method_calls
            bw.write("  \"dynamic_method_calls\": [\n");
            for (int i = 0; i < dynamicCalls.size(); i++) {
                String[] r = dynamicCalls.get(i);
                bw.write("    {\"caller_obj\": \"" + esc(r[0]) +
                        "\", \"caller_meth\": \"" + esc(r[1]) +
                        "\", \"callee_obj\": \"" + esc(r[2]) +
                        "\", \"callee_meth\": \"" + esc(r[3]) + "\"}");
                if (i < dynamicCalls.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // dynamic_field_writes
            bw.write("  \"dynamic_field_writes\": [\n");
            for (int i = 0; i < dynamicFields.size(); i++) {
                String[] r = dynamicFields.get(i);
                bw.write("    {\"container_obj\": \"" + esc(r[0]) +
                        "\", \"contained_obj\": \"" + esc(r[1]) + "\"}");
                if (i < dynamicFields.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // dynamic_creator_instance
            bw.write("  \"dynamic_creator_instance\": [\n");
            for (int i = 0; i < creatorInstances.size(); i++) {
                String[] r = creatorInstances.get(i);
                bw.write("    {\"creator_obj\": \"" + esc(r[0]) +
                        "\", \"creator_meth\": \"" + esc(r[1]) +
                        "\", \"instance_obj\": \"" + esc(r[2]) +
                        "\", \"returned_flag\": \"" + esc(r[3]) + "\"}");
                if (i < creatorInstances.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            // class_equal
            bw.write("  \"class_equal\": [\n");
            for (int i = 0; i < classEqual.size(); i++) {
                String[] r = classEqual.get(i);
                bw.write("    {\"left\": \"" + esc(r[0]) + "\", \"right\": \"" + esc(r[1]) + "\", \"reason\": \"" + esc(r[2]) + "\"}");
                if (i < classEqual.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("  ],\n");

            bw.write("  \"_meta\": { \"synthesized_dynamic\": true }\n");

            bw.write("}\n");

        } catch (IOException e) {
            System.err.println("Error writing JSON " + outFile + ": " + e.getMessage());
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
