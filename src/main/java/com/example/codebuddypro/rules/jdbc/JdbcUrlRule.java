package com.example.codebuddypro.rules.jdbc;

import com.example.codebuddypro.core.*;
import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*;

public class JdbcUrlRule implements Rule {
  public String id() { return "JDBC_001"; }
  public String name() { return "JDBC URL & 필수키 점검"; }
  public String description() { return "spring.datasource.url/username/driver 및 뷰 리졸버 키 점검"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();
    Path propsPath = ctx.projectRoot.resolve("src/main/resources/application.properties");
    if (!Files.exists(propsPath)) return out;

    TextFile tf = TextFile.load(propsPath);
    Map<String,String> required = new LinkedHashMap<>();
    required.put("spring.mvc.view.prefix", "/WEB-INF/views/");
    required.put("spring.mvc.view.suffix", ".jsp");
    required.put("spring.datasource.url", "jdbc:postgresql://localhost:5432/app");
    required.put("spring.datasource.username", "postgres");
    required.put("spring.datasource.driver-class-name", "org.postgresql.Driver");

    for (var e : required.entrySet()) {
      String key = e.getKey(), val = e.getValue();
      int lineFound = findKeyLine(tf, key);
      if (lineFound == -1) {
        int lastLine = tf.lineOffsets.size();
        Fix fx = new Fix();
        fx.description = "필수 키 추가: " + key;
        fx.loc = new Location(rel(ctx, propsPath), lastLine, 1, lastLine, 1);
        fx.original = ""; fx.replacement = key + "=" + val + System.lineSeparator();
        fx.beforeCtx = ""; fx.afterCtx = "";
        fx.originalPreview = "(없음)"; fx.replacementPreview = key + "=" + val;

        out.add(Finding.of(id(), Severity.WARNING, rel(ctx, propsPath), lastLine, 1,
          "필수 키 누락: " + key, "기본값으로 추가합니다.", fx));
      }
    }
    return out;
  }
  private static String rel(ProjectContext ctx, Path p){ return ctx.projectRoot.relativize(p).toString().replace("\\","/"); }
  private static int findKeyLine(TextFile tf, String key){
    for (int i=1;i<=tf.lineOffsets.size();i++){ String line=tf.lineText(i).trim(); if(line.startsWith(key+"=")||line.startsWith(key+":")) return i; }
    return -1;
  }
}
