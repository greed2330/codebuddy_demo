package com.example.codebuddypro.rules.typo;

import com.example.codebuddypro.core.*;
import com.example.codebuddypro.parsers.TextFile;

import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 흔한 오타를 단순 휴리스틱으로 잡아주는 조언 규칙 (Java 11 호환)
 */
public class SimpleTypoAdviceRule implements AdviceRule {

    // JSP/JS 쪽에서 자주 나는 오타
    private static final Map<String, String> JS_TYPO;
    // Java/Spring 애노테이션 오타
    private static final Map<String, String> JAVA_TYPO;

    static {
        Map<String, String> js = new LinkedHashMap<>();
        js.put("succes\\s*:", "success:");
        js.put("methd\\s*:", "method:");
        js.put("dat[aA]Type\\s*:", "dataType:");
        js.put("\\$\\.ajx\\s*\\(", "$.ajax(");
        JS_TYPO = Collections.unmodifiableMap(js);

        Map<String, String> jv = new LinkedHashMap<>();
        jv.put("@PathVaraible", "@PathVariable");
        jv.put("@ReqeustParam", "@RequestParam");
        jv.put("@RequstBody", "@RequestBody");
        jv.put("@ReponseBody", "@ResponseBody");
        JAVA_TYPO = Collections.unmodifiableMap(jv);
    }

    @Override public String id() { return "ADVICE_TYPO"; }
    @Override public String name() { return "단순 오타 휴리스틱"; }
    @Override public String description() { return "코드 내 흔한 오타를 감지하고 수정안을 제시합니다."; }

    @Override
    public List<Advice> suggest(ProjectContext ctx) throws Exception {
        List<Advice> out = new ArrayList<>();
        checkFiles(out, ctx.jspFiles, JS_TYPO);
        checkFiles(out, ctx.javaFiles, JAVA_TYPO);
        return out;
    }

    private void checkFiles(List<Advice> out, List<Path> files, Map<String, String> dict) {
        for (Path file : files) {
            try {
                TextFile tf = TextFile.load(file); // tf.path, tf.content 사용
                String content = tf.content;

                for (Map.Entry<String, String> e : dict.entrySet()) {
                    Pattern p = Pattern.compile(e.getKey());
                    Matcher m = p.matcher(content);

                    if (m.find()) {
                        int line = lineOf(content, m.start());
                        out.add(new Advice(
                                tf.path.getFileName().toString(), // file
                                line,                              // line
                                "오타 의심: '" + e.getKey() + "'", // message
                                "추천: '" + e.getValue() + "'",    // hint
                                ""                                 // snippet(원하면 발췌 추가 가능)
                        ));
                    }
                }
            } catch (Exception ignore) {}
        }
    }

    /** 0-based index를 받아 1-based 라인 번호로 변환 */
    private int lineOf(String content, int idx) {
        if (idx <= 0) return 1;
        int line = 1;
        for (int i = 0; i < idx && i < content.length(); i++) {
            if (content.charAt(i) == '\n') line++;
        }
        return line;
    }
}
