import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class StaticRelationsExtractor {

    public static void main(String[] args) throws Exception {

        if (args.length < 2) {
            System.err.println("Usage: java StaticRelationsExtractor <src_root> <output_root>");
            System.exit(1);
        }

        Path srcRoot = Paths.get(args[0]);
        Path outRoot = Paths.get(args[1]);

        if (!Files.exists(srcRoot)) {
            System.err.println("Source directory not found: " + srcRoot);
            System.exit(1);
        }

        Files.createDirectories(outRoot);

        List<String[]> parentChild   = new ArrayList<>();
        List<String[]> interfaceImpl = new ArrayList<>();
        List<String[]> interfaceExt  = new ArrayList<>();
        List<String[]> staticMethods = new ArrayList<>();

        JavaParser parser = new JavaParser();

        Files.walk(srcRoot)
                .filter(p -> p.toString().endsWith(".java"))
                .forEach(file -> {
                    try {
                        String src = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                        Optional<CompilationUnit> res = parser.parse(src).getResult();
                        if (!res.isPresent()) return;

                        CompilationUnit cu = res.get();
                        String pkg = cu.getPackageDeclaration()
                                .map(PackageDeclaration::getNameAsString)
                                .orElse("");

                        for (ClassOrInterfaceDeclaration decl :
                                cu.findAll(ClassOrInterfaceDeclaration.class)) {

                            String fqName = buildFQName(decl, pkg);

                            // extends
                            decl.getExtendedTypes().forEach(ext ->
                                    parentChild.add(new String[]{ext.getNameAsString(), fqName}));

                            // implements
                            if (!decl.isInterface()) {
                                decl.getImplementedTypes().forEach(impl ->
                                        interfaceImpl.add(new String[]{impl.getNameAsString(), fqName}));
                            }

                            // interface extends interface
                            if (decl.isInterface()) {
                                decl.getExtendedTypes().forEach(ext ->
                                        interfaceExt.add(new String[]{ext.getNameAsString(), fqName}));
                            }

                            // static methods
                            for (MethodDeclaration m : decl.getMethods()) {
                                if (m.getModifiers().contains(Modifier.staticModifier())) {
                                    staticMethods.add(new String[]{fqName, m.getNameAsString()});
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                });

        writeRelationsJson(outRoot.resolve("relations.json"),
                parentChild, interfaceImpl, interfaceExt, staticMethods);

        System.out.println("Static extraction completed → " + outRoot.toAbsolutePath());
    }

    private static String buildFQName(ClassOrInterfaceDeclaration decl, String pkg) {
        Deque<String> names = new ArrayDeque<>();
        Node cur = decl;
        while (cur != null) {
            if (cur instanceof ClassOrInterfaceDeclaration) {
                names.push(((ClassOrInterfaceDeclaration) cur).getNameAsString());
            }
            Optional<Node> p = cur.getParentNode();
            if (!p.isPresent() || p.get() instanceof CompilationUnit) break;
            cur = p.get();
        }
        return pkg.isEmpty() ? String.join(".", names) : pkg + "." + String.join(".", names);
    }

    private static void writeRelationsJson(
            Path out,
            List<String[]> parentChild,
            List<String[]> interfaceImpl,
            List<String[]> interfaceExt,
            List<String[]> staticMethods) throws IOException {

        try (BufferedWriter bw = Files.newBufferedWriter(out)) {
            bw.write("{\n");

            writeArr(bw, "parent_child", parentChild, "parent", "child");
            writeArr(bw, "interface_implementation", interfaceImpl, "interface", "implementation");
            writeArr(bw, "interface_extends", interfaceExt, "parent_interface", "child_interface");
            writeArr(bw, "static_methods", staticMethods, "class", "method");

            bw.write("  \"dynamic_method_calls\": [],\n");
            bw.write("  \"dynamic_field_writes\": [],\n");
            bw.write("  \"dynamic_creator_instance\": [],\n");
            bw.write("  \"class_equal\": []\n");

            bw.write("}\n");
        }
    }

    private static void writeArr(
            BufferedWriter bw,
            String name,
            List<String[]> rows,
            String k1,
            String k2) throws IOException {

        bw.write("  \"" + name + "\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            bw.write("    {\"" + k1 + "\": \"" + r[0] + "\", \"" + k2 + "\": \"" + r[1] + "\"}");
            if (i < rows.size() - 1) bw.write(",");
            bw.write("\n");
        }
        bw.write("  ],\n");
    }
}
