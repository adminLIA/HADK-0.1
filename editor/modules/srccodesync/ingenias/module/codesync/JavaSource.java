/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.codesync;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.lang.model.element.Modifier;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.Trees;

/**
 * The parts of a Java source file the synchronizer needs (methods, fields,
 * imports and their positions), read with the JDK parser so that any Java
 * version is understood.
 */
public class JavaSource {

    /** A parameter of a method: type and name as written in the code. */
    public record Param(String type, String name) {}

    /** A method of the class; start/end are its character positions in the file. */
    public record MethodInfo(String name, String result, List<Param> params,
                             boolean isPublic, boolean isStatic, boolean isAbstract,
                             boolean overrides, boolean constructor, long start, long end) {

        /** Signature used to compare methods: name and parameter types. */
        public String signature() {
            StringBuilder sb = new StringBuilder(name).append('(');
            for (int i = 0; i < params.size(); i++)
                sb.append(i > 0 ? "," : "").append(Types.normalize(params.get(i).type()));
            return sb.append(')').toString();
        }
    }

    /** A field of the class: type and name as written in the code. */
    public record FieldInfo(String type, String name, boolean isStatic) {}

    public final File file;
    public final String text;
    public final String className;
    public final String superclass;
    public final List<MethodInfo> methods = new ArrayList<>();
    public final List<FieldInfo> fields = new ArrayList<>();
    public final List<String> imports = new ArrayList<>();
    /** Position of the closing brace of the class. */
    public final long classEnd;

    private JavaSource(File file, String text, String className, String superclass, long classEnd) {
        this.file = file;
        this.text = text;
        this.className = className;
        this.superclass = superclass;
        this.classEnd = classEnd;
    }

    /** Parses the first top-level class of a file. */
    public static JavaSource parse(File file) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null)
            throw new IOException("the Java compiler is not available: run the editor with a JDK, not a JRE");
        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fm = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, fm, diagnostics, List.of("-proc:none"), null,
                                                          fm.getJavaFileObjects(file));
            Iterable<? extends CompilationUnitTree> units = task.parse();
            for (var d : diagnostics.getDiagnostics())
                if (d.getKind() == javax.tools.Diagnostic.Kind.ERROR)
                    throw new IOException(file.getName() + ":" + d.getLineNumber() + ": " + d.getMessage(null));
            SourcePositions pos = Trees.instance(task).getSourcePositions();
            for (CompilationUnitTree unit : units) {
                for (Tree decl : unit.getTypeDecls()) {
                    if (!(decl instanceof ClassTree))
                        continue;
                    ClassTree cls = (ClassTree) decl;
                    JavaSource src = new JavaSource(file, text, cls.getSimpleName().toString(),
                            cls.getExtendsClause() == null ? "" : cls.getExtendsClause().toString(),
                            pos.getEndPosition(unit, cls) - 1);
                    for (ImportTree imp : unit.getImports())
                        src.imports.add((imp.isStatic() ? "static " : "") + imp.getQualifiedIdentifier());
                    for (Tree member : cls.getMembers()) {
                        if (member instanceof MethodTree)
                            src.methods.add(method(unit, pos, (MethodTree) member));
                        else if (member instanceof VariableTree) {
                            VariableTree v = (VariableTree) member;
                            src.fields.add(new FieldInfo(v.getType().toString(), v.getName().toString(),
                                    v.getModifiers().getFlags().contains(Modifier.STATIC)));
                        }
                    }
                    return src;
                }
            }
        }
        throw new IOException(file.getName() + ": no class found");
    }

    private static MethodInfo method(CompilationUnitTree unit, SourcePositions pos, MethodTree m) {
        Set<Modifier> flags = m.getModifiers().getFlags();
        boolean overrides = false;
        for (AnnotationTree a : m.getModifiers().getAnnotations())
            overrides |= a.getAnnotationType().toString().endsWith("Override");
        List<Param> params = new ArrayList<>();
        for (VariableTree p : m.getParameters())
            params.add(new Param(p.getType().toString(), p.getName().toString()));
        boolean constructor = m.getReturnType() == null;
        return new MethodInfo(m.getName().toString(), constructor ? "" : m.getReturnType().toString(), params,
                flags.contains(Modifier.PUBLIC), flags.contains(Modifier.STATIC), flags.contains(Modifier.ABSTRACT),
                overrides, constructor, pos.getStartPosition(unit, m), pos.getEndPosition(unit, m));
    }
}
