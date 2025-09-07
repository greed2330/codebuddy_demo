package com.example.codebuddypro.rules.commentary.services;

import com.example.codebuddypro.core.ProjectContext;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class DtoGetterInspector {

    public static class DtoStats {
        public int totalDtos;
        public int missingCount;
        public List<String> sampleIssues = new ArrayList<String>();
    }

    public DtoStats inspect(ProjectContext ctx) {
        DtoStats stats = new DtoStats();
        List<Path> javaFiles = ctx.javaFiles == null ? Collections.<Path>emptyList() : ctx.javaFiles;

        for (Path javaFile : javaFiles) {
            try {
                String content = Files.readString(javaFile);
                CompilationUnit cu = StaticJavaParser.parse(content);
                List<ClassOrInterfaceDeclaration> classes =
                        cu.findAll(ClassOrInterfaceDeclaration.class);

                for (ClassOrInterfaceDeclaration cls : classes) {
                    String className = cls.getNameAsString();
                    if (!className.matches(".*(Dto|VO|Request|Response)$")) continue;

                    stats.totalDtos++;

                    Set<String> fields = new HashSet<String>();
                    cls.getFields().forEach(fd -> fd.getVariables()
                            .forEach(v -> fields.add(v.getNameAsString())));

                    Set<String> getters = new HashSet<String>();
                    cls.getMethods().forEach(m -> {
                        if (m.getParameters().isEmpty()) {
                            getters.add(m.getNameAsString());
                        }
                    });

                    List<String> missing = new ArrayList<String>();
                    for (String f : fields) {
                        if (f == null || f.isEmpty()) continue;
                        String cap = Character.toUpperCase(f.charAt(0)) + f.substring(1);
                        if (!getters.contains("get" + cap) && !getters.contains("is" + cap)) {
                            missing.add(f);
                        }
                    }
                    if (!missing.isEmpty()) {
                        stats.missingCount++;
                        if (stats.sampleIssues.size() < 3) {
                            stats.sampleIssues.add(className + " → " + preview(missing));
                        }
                    }
                }
            } catch (Exception ignore) { }
        }
        return stats;
    }

    private String preview(List<String> xs) {
        if (xs.size() <= 3) return String.join(", ", xs);
        return xs.subList(0, 3).toString().replace("[", "").replace("]", "") + " …";
    }
}
