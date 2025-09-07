package com.example.codebuddypro.rules.commentary.services;

import com.example.codebuddypro.core.ProjectContext;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AjaxUsageScanner {

    public static class AjaxStats {
        public int totalCalls;
        public int noContentType;
        public int jsonNoStringify;
    }

    private final Pattern fetchPat = Pattern.compile(
            "fetch\\s*\\(\\s*['\"][^'\"]+['\"]\\s*,\\s*\\{([^}]*)\\}\\s*\\)",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
    private final Pattern jqPat = Pattern.compile(
            "\\$\\.ajax\\s*\\(\\s*\\{([^}]*)\\}\\s*\\)",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);

    public AjaxStats scan(ProjectContext ctx) {
        AjaxStats st = new AjaxStats();
        List<Path> jspFiles = ctx.jspFiles == null ? Collections.<Path>emptyList() : ctx.jspFiles;

        for (Path jsp : jspFiles) {
            try {
                String s = Files.readString(jsp, StandardCharsets.UTF_8);

                // fetch
                Matcher mf = fetchPat.matcher(s);
                while (mf.find()) {
                    st.totalCalls++;
                    String opts = mf.group(1);
                    boolean hasCt = containsContentType(opts);
                    boolean sendsJson = hasCt && contains(opts, "application/json");
                    boolean usesStringify = contains(opts, "JSON.stringify");
                    if (!hasCt) st.noContentType++;
                    if (sendsJson && !usesStringify) st.jsonNoStringify++;
                }

                // $.ajax
                Matcher mj = jqPat.matcher(s);
                while (mj.find()) {
                    st.totalCalls++;
                    String opts = mj.group(1);
                    boolean hasCt = kv(opts, "contentType") != null;
                    boolean sendsJson = hasCt && contains(kv(opts, "contentType"), "application/json");
                    boolean usesStringify = contains(opts, "JSON.stringify");
                    if (!hasCt) st.noContentType++;
                    if (sendsJson && !usesStringify) st.jsonNoStringify++;
                }
            } catch (Exception ignore) { }
        }
        return st;
    }

    // ── helpers ──
    private boolean contains(String s, String needle) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }

    private boolean containsContentType(String objLiteral) {
        return Pattern.compile("content-?type\\s*:")
                .matcher(objLiteral.toLowerCase(Locale.ROOT)).find();
    }

    private String kv(String objLiteral, String key) {
        Pattern p = Pattern.compile("(?i)\\b" + Pattern.quote(key) + "\\b\\s*:\\s*([^,}]+)");
        Matcher m = p.matcher(objLiteral);
        if (m.find()) return m.group(1);
        return null;
    }
}
