package com.example.codebuddypro.rules.jsp;

import com.example.codebuddypro.core.*;
import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*; import java.util.regex.*;

public class JstlCommentInsideChooseRule implements Rule {
  private static final Pattern CHOOSE = Pattern.compile("<c:choose>([\\s\\S]*?)</c:choose>", Pattern.CASE_INSENSITIVE);
  private static final Pattern HTML_COMMENT = Pattern.compile("<!--([\\s\\S]*?)-->", Pattern.CASE_INSENSITIVE);

  public String id() { return "JSP_001"; }
  public String name() { return "JSTL choose 내부 HTML 주석 금지"; }
  public String description() { return "<c:choose> 내부 HTML 주석을 JSP 주석으로 교체"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();
    for (Path jsp : ctx.jspFiles) {
      TextFile tf = TextFile.load(jsp);
      Matcher choose = CHOOSE.matcher(tf.content);
      while (choose.find()) {
        int chooseStart = choose.start(1);
        int chooseEnd   = choose.end(1);
        Matcher cmt = HTML_COMMENT.matcher(tf.content.substring(chooseStart, chooseEnd));
        while (cmt.find()) {
          int absStart = chooseStart + cmt.start();
          int absEnd   = chooseStart + cmt.end();
          int line = lineOf(tf, absStart);
          int col  = colOf(tf, absStart);
          String html = cmt.group(0), inner = cmt.group(1);
          String jspComment = "<%--" + inner + "--%>";

          Fix fix = new Fix();
          fix.description = "HTML 주석을 JSP 주석으로 교체";
          fix.loc = new Location(rel(ctx, jsp), line, col, line, col + html.length());
          fix.original = html; fix.replacement = jspComment;
          fix.beforeCtx = ""; fix.afterCtx = "";
          fix.originalPreview = trunc(html);
          fix.replacementPreview = trunc(jspComment);

          out.add(Finding.of(id(), Severity.WARNING, rel(ctx, jsp), line, col,
            "<c:choose> 내부에 HTML 주석이 있습니다.",
            "JSP 주석(<%-- --%>)을 사용하세요.", fix));
        }
      }
    }
    return out;
  }
  private static String rel(ProjectContext ctx, Path p){ return ctx.projectRoot.relativize(p).toString().replace("\\","/"); }
  private static int lineOf(TextFile tf, int pos){ int line=1; for (int i=1;i<tf.lineOffsets.size();i++) if (tf.lineOffsets.get(i)<=pos) line=i+1; else break; return line; }
  private static int colOf(TextFile tf, int pos){ int line=1; for (int i=1;i<tf.lineOffsets.size();i++) if (tf.lineOffsets.get(i)<=pos) line=i+1; else break; int start=tf.lineOffsets.get(line-1); return pos - start + 1; }
  private static String trunc(String s){ return s.length()>60 ? s.substring(0,57)+"..." : s; }
}
