/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;

/**
 * What the synchronizers need from a CArtAgO artifact or a Jason internal
 * action: package, class, superclass, the @OPERATION methods and the
 * observable properties it defines. Read with the JDK parser.
 */
public class JavaClassInfo {

    /** A parameter: type and name as written. */
    public record Param(String type, String name) {}

    /** An operation of an artifact (a method with @OPERATION). */
    public record Operation(String name, List<Param> params) {}

    /** An observable property defined with defineObsProperty("name", values...). */
    public record ObsProperty(String name, List<String> values) {}

    private static final Pattern OBS = Pattern.compile("defineObsProperty\\s*\\(\\s*\"([^\"]+)\"\\s*((?:,[^;]*?)?)\\)\\s*;");

    public final File file;
    public final String packageName;
    public final String className;
    public final String superclass;
    public final List<Operation> operations = new ArrayList<>();
    public final List<ObsProperty> properties = new ArrayList<>();

    private JavaClassInfo(File file, String packageName, String className, String superclass) {
        this.file = file;
        this.packageName = packageName;
        this.className = className;
        this.superclass = superclass;
    }

    /** packageName.className */
    public String qualifiedName() {
        return packageName.isEmpty() ? className : packageName + "." + className;
    }

    public boolean isArtifact() {
        return superclass.equals("Artifact") || superclass.equals("cartago.Artifact");
    }

    public boolean isInternalAction() {
        return superclass.endsWith("DefaultInternalAction");
    }

    /** Parses the first top-level class of a file. */
    public static JavaClassInfo parse(File file) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null)
            throw new IOException("the Java compiler is not available: run the editor with a JDK, not a JRE");
        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fm = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, fm, diagnostics, List.of("-proc:none"), null,
                                                          fm.getJavaFileObjects(file));
            for (CompilationUnitTree unit : task.parse()) {
                for (var d : diagnostics.getDiagnostics())
                    if (d.getKind() == javax.tools.Diagnostic.Kind.ERROR)
                        throw new IOException(file.getName() + ":" + d.getLineNumber() + ": " + d.getMessage(null));
                String pkg = unit.getPackageName() == null ? "" : unit.getPackageName().toString();
                for (Tree decl : unit.getTypeDecls()) {
                    if (!(decl instanceof ClassTree))
                        continue;
                    ClassTree cls = (ClassTree) decl;
                    JavaClassInfo info = new JavaClassInfo(file, pkg, cls.getSimpleName().toString(),
                            cls.getExtendsClause() == null ? "" : cls.getExtendsClause().toString());
                    for (Tree member : cls.getMembers()) {
                        if (!(member instanceof MethodTree))
                            continue;
                        MethodTree m = (MethodTree) member;
                        boolean operation = false;
                        for (AnnotationTree a : m.getModifiers().getAnnotations())
                            operation |= a.getAnnotationType().toString().endsWith("OPERATION");
                        if (!operation)
                            continue;
                        List<Param> params = new ArrayList<>();
                        for (VariableTree p : m.getParameters())
                            params.add(new Param(p.getType().toString(), p.getName().toString()));
                        info.operations.add(new Operation(m.getName().toString(), params));
                    }
                    Matcher om = OBS.matcher(text);
                    while (om.find()) {
                        List<String> values = new ArrayList<>();
                        String rest = om.group(2).trim();
                        if (rest.startsWith(","))
                            for (String v : rest.substring(1).split(","))
                                if (!v.isBlank())
                                    values.add(v.trim());
                        if (info.properties.stream().noneMatch(p -> p.name().equals(om.group(1))))
                            info.properties.add(new ObsProperty(om.group(1), values));
                    }
                    return info;
                }
            }
        }
        throw new IOException(file.getName() + ": no class found");
    }
}
