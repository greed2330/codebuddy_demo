package com.example.codebuddypro.rules.typo;

import com.example.codebuddypro.core.Finding;
import com.example.codebuddypro.core.Fix;
import com.example.codebuddypro.core.ProjectContext;
import com.example.codebuddypro.core.Rule;
import com.example.codebuddypro.core.Severity;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDK 11 호환 버전
 * - record, switch-expression 등 최신 문법 사용하지 않음
 * - 각 진단 항목에 가능한 경우 Fix(수정안)까지 채워 넣음
 */
public class AjaxRestMismatchRule implements Rule {

    // ====== 작은 DTO들 (record 대신 일반 클래스로) =================================
    public static final class Endpoint {
        private final String method;
        private final String path;
        private final Set<String> consumes;
        private final Set<String> produces;
        private final boolean requestBody;

        public Endpoint(String method, String path, Set<String> consumes, Set<String> produces, boolean requestBody) {
            this.method = method;
            this.path = path;
            this.consumes = consumes;
            this.produces = produces;
            this.requestBody = requestBody;
        }
        public String getMethod() { return method; }
        public String getPath() { return path; }
        public Set<String> getConsumes() { return consumes; }
        public Set<String> getProduces() { return produces; }
        public boolean isRequestBody() { return requestBody; }
    }

    public static final class AjaxCall {
        private final String file;            // JSP 파일명
        private final String path;            // 호출 URL
        private final String method;          // GET/POST/...
        private final String contentType;     // Content-Type 헤더값
        private final boolean hasContentTypeHeader;
        private final boolean usesJsonStringify;
        private final String snippet;         // 주변 코드 일부 (힌트용)

        public AjaxCall(String file, String path, String method, String contentType,
                        boolean hasContentTypeHeader, boolean usesJsonStringify, String snippet) {
            this.file = file;
            this.path = path;
            this.method = method;
            this.contentType = contentType;
            this.hasContentTypeHeader = hasContentTypeHeader;
            this.usesJsonStringify = usesJsonStringify;
            this.snippet = snippet;
        }
        public String getFile() { return file; }
        public String getPath() { return path; }
        public String getMethod() { return method; }
        public String getContentType() { return contentType; }
        public boolean isHasContentTypeHeader() { return hasContentTypeHeader; }
        public boolean isUsesJsonStringify() { return usesJsonStringify; }
        public String getSnippet() { return snippet; }

        public boolean isStateChanging() {
            return Set.of("POST","PUT","PATCH","DELETE").contains(method.toUpperCase(Locale.ROOT));
        }
        public boolean hasCsrfHeader() {
            String s = snippet == null ? "" : snippet.toLowerCase(Locale.ROOT);
            return s.contains("x-csrf") || s.contains("xsrf") || s.contains("csrf-token");
        }
    }

    public static final class Mapping {
        private final String method;
        private final String path;
        private final Set<String> consumes;
        private final Set<String> produces;
        private final boolean requestBody;

        public Mapping(String method, String path, Set<String> consumes, Set<String> produces, boolean requestBody) {
            this.method = method;
            this.path = path;
            this.consumes = consumes;
            this.produces = produces;
            this.requestBody = requestBody;
        }
        public String getMethod() { return method; }
        public String getPath() { return path; }
        public Set<String> getConsumes() { return consumes; }
        public Set<String> getProduces() { return produces; }
        public boolean isRequestBody() { return requestBody; }
    }

    // ====== Rule 메타 ======
    @Override public String id() { return "API_REST_001"; }
    @Override public String name() { return "AJAX ↔ REST 불일치 점검"; }
    @Override public String description() { return "클라이언트(AJAX)와 서버(REST) 간 스펙 불일치를 점검합니다."; }

    // ====== 핵심 로직 ======
    @Override
    public List<Finding> check(ProjectContext ctx) throws Exception {
        Map<String, Endpoint> endpoints = collectEndpoints(ctx.javaFiles);
        List<AjaxCall> ajaxCalls = collectAjaxCalls(ctx.jspFiles);

        List<Finding> findings = new ArrayList<>();

        for (AjaxCall call : ajaxCalls) {
            final String key = key(call.getMethod(), call.getPath());
            Endpoint match = endpoints.get(key);

            // 1) 같은 path는 있는데 method가 다른 경우 힌트 제공
            if (match == null) {
                String normPath = normalize(call.getPath());
                Endpoint any = findByPathOnly(endpoints, normPath);
                if (any != null) {
                    findings.add(Finding.of(
                            id(), Severity.ERROR, call.getFile(), 1, 1,
                            "엔드포인트 불일치: " + call.getMethod().toUpperCase(Locale.ROOT) + " " + normPath +
                                    " (서버는 " + any.getMethod() + " " + any.getPath() + " 만 존재)",
                            hintWithSnippet("HTTP 메서드/경로를 서버와 일치시키세요.", call.getSnippet()),
                            tryFix("HTTP 메서드 수정",
                                    // jQuery / fetch 두 경우 모두를 아우를 수 있게 대표 예시만
                                    "method: \"" + any.getMethod() + "\"")
                    ));
                } else {
                    findings.add(Finding.of(
                            id(), Severity.ERROR, call.getFile(), 1, 1,
                            "엔드포인트 없음: " + call.getMethod().toUpperCase(Locale.ROOT) + " " + normPath,
                            hintWithSnippet("서버에 해당 경로가 없습니다. 컨트롤러 매핑을 추가하거나 클라이언트 URL을 수정하세요.",
                                    call.getSnippet()),
                            null
                    ));
                }
                continue;
            }

            // 2) 메서드가 다르면 오류 + fix 제안
            if (!match.getMethod().equalsIgnoreCase(call.getMethod())) {
                findings.add(Finding.of(
                        id(), Severity.ERROR, call.getFile(), 1, 1,
                        "HTTP 메서드 불일치: 클라이언트=" + call.getMethod() + ", 서버=" + match.getMethod(),
                        hintWithSnippet("클라이언트와 서버의 HTTP 메서드를 일치시키세요.", call.getSnippet()),
                        tryFix("HTTP 메서드 수정", "method: \"" + match.getMethod() + "\"")
                ));
            }

            // 3) JSON 전송인데 stringify 누락
            boolean clientSendsJson = call.getContentType() != null &&
                    call.getContentType().toLowerCase(Locale.ROOT).contains("application/json");

            if (match.isRequestBody() && clientSendsJson && !call.isUsesJsonStringify()) {
                findings.add(Finding.of(
                        id(), Severity.WARNING, call.getFile(), 1, 1,
                        "JSON Body 직렬화 누락",
                        hintWithSnippet("JSON 전송 시 body/data에 JSON.stringify(...)가 필요합니다.", call.getSnippet()),
                        tryFix("JSON 직렬화 추가", "data: JSON.stringify(yourData)")
                ));
            }

            // 4) JSON 전송인데 Content-Type 헤더 누락
            if (call.isUsesJsonStringify() && !call.isHasContentTypeHeader()) {
                findings.add(Finding.of(
                        id(), Severity.INFO, call.getFile(), 1, 1,
                        "Content-Type 헤더 누락",
                        hintWithSnippet("JSON 전송 시 headers에 'Content-Type: application/json'을 지정하세요.", call.getSnippet()),
                        tryFix("Content-Type 헤더 추가", "headers: { 'Content-Type': 'application/json' }")
                ));
            }

            // 5) 상태변경 요청인데 CSRF 헤더가 의심스럽게 없음
            if (call.isStateChanging() && !call.hasCsrfHeader()) {
                findings.add(Finding.of(
                        id(), Severity.WARNING, call.getFile(), 1, 1,
                        "CSRF 보호 헤더 누락 가능성",
                        hintWithSnippet("POST/PUT/PATCH/DELETE 요청에는 CSRF 토큰이 필요할 수 있습니다.", call.getSnippet()),
                        tryFix("CSRF 헤더 추가", "headers: { 'X-CSRF-TOKEN': token }")
                ));
            }
        }

        return findings;
    }

    // ====== 서버 엔드포인트 스캔 ======
    private Map<String, Endpoint> collectEndpoints(List<Path> javaFiles) {
        Map<String, Endpoint> map = new HashMap<>();
        for (Path javaFile : javaFiles) {
            String content;
            try {
                content = Files.readString(javaFile, StandardCharsets.UTF_8);
            } catch (IOException e) {
                continue;
            }
            try {
                CompilationUnit cu = StaticJavaParser.parse(content);
                boolean restController = cu.findAll(AnnotationExpr.class).stream()
                        .anyMatch(a -> "RestController".equals(a.getNameAsString()));
                if (!restController) continue;

                List<String> classPaths = AnnotationUtil.pathsOnType(cu);
                for (MethodDeclaration md : cu.findAll(MethodDeclaration.class)) {
                    Optional<Mapping> opt = AnnotationUtil.mappingOnMethod(md);
                    if (!opt.isPresent()) continue;
                    Mapping m = opt.get();

                    List<String> bases = classPaths.isEmpty() ? Collections.singletonList("") : classPaths;
                    for (String base : bases) {
                        String full = normalize(base + m.getPath());
                        Endpoint ep = new Endpoint(m.getMethod(), full, m.getConsumes(), m.getProduces(), m.isRequestBody());
                        map.put(key(m.getMethod(), full), ep);
                    }
                }
            } catch (Exception ignore) { /* 파서가 실패해도 다음 파일 진행 */ }
        }
        return map;
    }

    private String key(String method, String path) {
        return method.toUpperCase(Locale.ROOT) + " " + normalize(path);
    }

    private Endpoint findByPathOnly(Map<String, Endpoint> map, String normPath) {
        for (Endpoint ep : map.values()) {
            if (normalize(ep.getPath()).equals(normPath)) return ep;
        }
        return null;
    }

    private String normalize(String p) {
        if (p == null || p.isEmpty()) return "/";
        String out = p.startsWith("/") ? p : ("/" + p);
        return out.replaceAll("//+", "/");
    }

    // ====== 클라이언트 AJAX 스캔 (JSP 내 fetch / $.ajax) ======
    private List<AjaxCall> collectAjaxCalls(List<Path> jspFiles) {
        List<AjaxCall> out = new ArrayList<>();
        for (Path jsp : jspFiles) {
            String s;
            try {
                s = Files.readString(jsp, StandardCharsets.UTF_8);
            } catch (IOException e) {
                continue;
            }

            // fetch("url", { ... })
            Matcher mf = Pattern.compile(
                    "fetch\\s*\\(\\s*['\"]([^'\"]+)['\"]\\s*,\\s*\\{([^}]*)\\}\\s*\\)",
                    Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(s);
            while (mf.find()) {
                String url = mf.group(1);
                String opts = mf.group(2);

                String method = findKV(opts, "method").orElse("GET").replaceAll("[\"']", "");
                String headers = findKV(opts, "headers").orElse("");
                String body = findKV(opts, "body").orElse("");

                out.add(new AjaxCall(
                        jsp.getFileName().toString(),
                        url,
                        method,
                        extractContentType(headers),
                        headers.toLowerCase(Locale.ROOT).contains("content-type"),
                        body.contains("JSON.stringify"),
                        snippet(s, mf.start())
                ));
            }

            // $.ajax({ ... })
            Matcher mj = Pattern.compile(
                    "\\$\\.ajax\\s*\\(\\s*\\{([^}]*)\\}\\s*\\)",
                    Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(s);
            while (mj.find()) {
                String obj = mj.group(1);
                String url = findKV(obj, "url").orElse("");
                String method = findKV(obj, "type")
                        .orElse(findKV(obj, "method").orElse("GET")).replaceAll("[\"']", "");
                String contentType = findKV(obj, "contentType").orElse("");
                String data = findKV(obj, "data").orElse("");

                out.add(new AjaxCall(
                        jsp.getFileName().toString(),
                        url,
                        method,
                        contentType,
                        !contentType.isBlank(),
                        data.contains("JSON.stringify"),
                        snippet(s, mj.start())
                ));
            }
        }
        return out;
    }

    private Optional<String> findKV(String src, String key) {
        // key: value 또는 "key": value 형태 모두 허용
        Pattern p = Pattern.compile("(?i)(?:['\"]?" + Pattern.quote(key) + "['\"]?)\\s*:\\s*([^,}]+)");
        Matcher m = p.matcher(src);
        return m.find() ? Optional.of(m.group(1).trim()) : Optional.empty();
    }

    private String extractContentType(String headersBlock) {
        Matcher m = Pattern.compile("(?i)content-type['\"\\s]*:\\s*['\"]([^'\"]+)['\"]").matcher(headersBlock);
        return m.find() ? m.group(1) : "";
    }

    private String snippet(String src, int start) {
        int a = Math.max(0, start - 80);
        int b = Math.min(src.length(), start + 140);
        String cut = src.substring(a, b).replaceAll("\\s+", " ").trim();
        // 너무 길면 줄이기
        return cut.length() > 240 ? cut.substring(0, 240) + " ..." : cut;
    }

    private String hintWithSnippet(String hint, String snippet) {
        if (snippet == null || snippet.isEmpty()) return hint;
        return hint + " (예: " + snippet + ")";
    }

    // ====== Fix 생성: 프로젝트별 구현 차이를 흡수(리플렉션) ==========================
    private Fix tryFix(String title, String code) {
        try {
            // 1) Fix.of(String,String) 시그니처 시도
            try {
                Method m = Fix.class.getMethod("of", String.class, String.class);
                Object obj = m.invoke(null, title, code);
                return (Fix) obj;
            } catch (NoSuchMethodException ignore) { /* 다음 방식 시도 */ }

            // 2) new Fix(String,String) 생성자 시도
            try {
                Constructor<Fix> c = Fix.class.getConstructor(String.class, String.class);
                return c.newInstance(title, code);
            } catch (NoSuchMethodException ignore) { /* 다음 방식 시도 */ }

            // 3) Fix.of(String) 한 가지 파라미터만 있는 경우 (패치 본문만)
            try {
                Method m = Fix.class.getMethod("of", String.class);
                Object obj = m.invoke(null, code);
                return (Fix) obj;
            } catch (NoSuchMethodException ignore) { /* 생성 불가 */ }
        } catch (Throwable t) {
            // 만들 수 없으면 null 반환
        }
        return null;
    }

    // ====== Annotation 유틸리티 ==================================================
    static final class AnnotationUtil {

        static List<String> pathsOnType(CompilationUnit cu) {
            List<String> out = new ArrayList<>();
            for (AnnotationExpr a : cu.findAll(AnnotationExpr.class)) {
                String n = a.getNameAsString();
                if ("RequestMapping".equals(n)) {
                    String p = extractPath(a).orElse("");
                    out.add(p);
                }
            }
            return out;
        }

        static Optional<Mapping> mappingOnMethod(MethodDeclaration md) {
            for (AnnotationExpr a : md.getAnnotations()) {
                String n = a.getNameAsString();
                String method = null;
                if ("GetMapping".equals(n)) method = "GET";
                else if ("PostMapping".equals(n)) method = "POST";
                else if ("PutMapping".equals(n)) method = "PUT";
                else if ("DeleteMapping".equals(n)) method = "DELETE";
                else if ("PatchMapping".equals(n)) method = "PATCH";
                else if ("RequestMapping".equals(n)) method = extractMethod(a).orElse("GET");

                if (method == null) continue;

                String path = extractPath(a).orElse("");
                Set<String> consumes = extractSet(a, "consumes");
                Set<String> produces = extractSet(a, "produces");
                boolean requestBody = md.getParameters().stream().anyMatch(p ->
                        p.getAnnotations().stream().anyMatch(ann -> "RequestBody".equals(ann.getNameAsString()))
                );

                return Optional.of(new Mapping(method, path, consumes, produces, requestBody));
            }
            return Optional.empty();
        }

        static Optional<String> extractPath(AnnotationExpr a) {
            String s = a.toString();
            Matcher m = Pattern.compile("path\\s*=\\s*\\{?\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) return Optional.of(m.group(1));
            m = Pattern.compile("value\\s*=\\s*\\{?\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) return Optional.of(m.group(1));
            m = Pattern.compile("\\(\\s*\"([^\"]+)\"\\s*\\)").matcher(s);
            if (m.find()) return Optional.of(m.group(1));
            return Optional.of("");
        }

        static Optional<String> extractMethod(AnnotationExpr a) {
            Matcher m = Pattern.compile("method\\s*=\\s*\\{?\\s*RequestMethod\\.([A-Z]+)").matcher(a.toString());
            if (m.find()) return Optional.of(m.group(1));
            return Optional.empty();
        }

        static Set<String> extractSet(AnnotationExpr a, String key) {
            Set<String> set = new HashSet<>();
            String txt = a.toString();

            Matcher m = Pattern.compile(key + "\\s*=\\s*\\{([^}]+)\\}").matcher(txt);
            if (m.find()) {
                String[] parts = m.group(1).split(",");
                for (String t : parts) {
                    String v = t.replace("\"", "").trim();
                    if (!v.isEmpty()) set.add(v);
                }
                return set;
            }
            m = Pattern.compile(key + "\\s*=\\s*\"([^\"]+)\"").matcher(txt);
            if (m.find()) set.add(m.group(1));
            return set;
        }
    }
}
