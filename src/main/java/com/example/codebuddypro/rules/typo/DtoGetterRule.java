package com.example.codebuddypro.rules.typo;

import com.example.codebuddypro.core.*;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class DtoGetterRule implements Rule {
    @Override public String id() { return "API_DTO_001"; }
    @Override public String name() { return "DTO Getter 누락 점검"; }
    @Override public String description() { return "JSP EL/JSON 직렬화를 위한 getter 누락을 감지합니다."; }

    @Override
    public List<Finding> check(ProjectContext ctx) throws Exception {
        List<Finding> findings = new ArrayList<>();

        for (Path javaFile : ctx.javaFiles) {
            try {
                String content = Files.readString(javaFile);
                CompilationUnit cu = StaticJavaParser.parse(content);

                cu.findAll(ClassOrInterfaceDeclaration.class).forEach(cls -> {
                    String className = cls.getNameAsString();
                    if (!className.matches(".*(Dto|VO|Request|Response)$")) return;

                    // Lombok/record 예외
                    boolean hasLombokGetter = cls.getAnnotations().stream()
                            .map(a -> a.getNameAsString())
                            .anyMatch(n -> Set.of("Data","Getter","Value").contains(n));
                    boolean isRecord = cls.isRecordDeclaration();

                    if (hasLombokGetter || isRecord) return;

                    var fields = cls.getFields().stream()
                            .filter(fd -> !fd.isStatic()) // static 제외
                            .flatMap(fd -> fd.getVariables().stream()
                                    .map(v -> Map.entry(v.getNameAsString(), fd.isPublic())))
                            .filter(e -> !e.getValue()) // public 필드 제외
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toSet());

                    var getters = cls.getMethods().stream()
                            .filter(m -> m.getParameters().isEmpty())
                            .map(m -> m.getNameAsString())
                            .collect(Collectors.toSet());

                    List<String> missing = new ArrayList<>();
                    for (String field : fields) {
                        String cap = Character.toUpperCase(field.charAt(0)) + field.substring(1);
                        if (!getters.contains("get" + cap) && !getters.contains("is" + cap)) {
                            missing.add(field);
                        }
                    }

                    if (!missing.isEmpty()) {
                        findings.add(Finding.of(
                                id(), Severity.WARNING,
                                ctx.projectRoot.relativize(javaFile).toString().replace("\\", "/"),
                                1, 1,
                                String.format("%s: getter 누락 → %s", className, String.join(", ", missing)),
                                "JSP EL/JSON 직렬화 실패 가능. 해당 필드에 getter를 추가하세요.", null
                        ));
                    }
                });
            } catch (Exception ignore) {}
        }
        return findings;
    }
}

