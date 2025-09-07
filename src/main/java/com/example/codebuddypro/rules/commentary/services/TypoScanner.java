package com.example.codebuddypro.rules.commentary.services;

import com.example.codebuddypro.core.ProjectContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

public class TypoScanner {

    public static class TypoStats {
        public int jsTypos;
        public int javaTypos;
    }

    private static final Map<String, String> JS_TYPO = new LinkedHashMap<String, String>() {{
        put("succes\\s*:", "success:");
        put("methd\\s*:", "method:");
        put("dat[aA]Type\\s*:", "dataType:");
        put("\\$\\.ajx\\s*\\(", "$.ajax(");
    }};
    private static final Map<String, String> JAVA_TYPO = new LinkedHashMap<String, String>() {{
        put("@PathVaraible", "@PathVariable");
        put("@ReqeustParam", "@RequestParam");
        put("@RequstBody", "@RequestBody");
        put("@ReponseBody", "@ResponseBody");
    }};

    public TypoStats scan(ProjectContext ctx) {
        TypoStats s = new TypoStats();
        s.jsTypos = count(ctx.jspFiles, JS_TYPO.keySet());
        s.javaTypos = count(ctx.javaFiles, JAVA_TYPO.keySet());
        return s;
    }

    private int count(List<Path> files, Collection<String> patterns) {
        int c = 0;
        if (files == null) return 0;
        for (Path f : files) {
            try {
                String content = Files.readString(f);
                for (String pat : patterns) {
                    if (Pattern.compile(pat).matcher(content).find()) c++;
                }
            } catch (Exception ignore) { }
        }
        return c;
    }
}
