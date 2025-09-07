package com.example.codebuddypro.rules.mybatis;

import com.example.codebuddypro.core.*; import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*; import java.util.regex.*;

public class MapperSyncRule implements Rule {
  private static final Pattern METHOD = Pattern.compile("\\b(\\w+)\\s*\\(");
  private static final Pattern XML_ID = Pattern.compile("<(select|insert|update|delete)\\s+id\\s*=\\s*\"([^\"]+)\"");

  public String id(){ return "MB_001"; }
  public String name(){ return "MyBatis Mapper/Interface 동기화"; }
  public String description(){ return "인터페이스 메소드와 XML id 불일치 자동 보정"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();

    Map<String, Set<String>> ifaceMethods = new HashMap<>();
    for (Path java : ctx.javaFiles) {
      String txt = Files.readString(java);
      if (!txt.contains("interface") || !txt.contains("Mapper")) continue;
      Set<String> methods = new HashSet<>(); Matcher m = METHOD.matcher(txt);
      while (m.find()) methods.add(m.group(1));
      ifaceMethods.put(base(java), methods);
    }

    for (Path xml : ctx.mybatisXmlFiles) {
      TextFile tf = TextFile.load(xml);
      Set<String> ids = new HashSet<>(); Matcher m = XML_ID.matcher(tf.content);
      while (m.find()) ids.add(m.group(2));

      String base = base(xml);
      Set<String> methods = ifaceMethods.getOrDefault(base, Set.of());
      for (String meth : methods) if (!ids.contains(meth)) {
        int insLine = findClosingMapperLine(tf); if (insLine==-1) insLine = tf.lineOffsets.size();
        String stub = "  <select id=\"" + meth + "\" resultType=\"map\">\n    /* TODO */ SELECT 1\n  </select>\n";

        Fix fx = new Fix();
        fx.description = "XML에 누락된 id 추가: " + meth;
        fx.loc = new Location(rel(ctx, xml), insLine, 1, insLine, 1);
        fx.original=""; fx.replacement=stub; fx.beforeCtx=""; fx.afterCtx="";
        fx.originalPreview="(없음)"; fx.replacementPreview="<select id=\""+meth+"\"> ...";

        out.add(Finding.of(id(), Severity.ERROR, rel(ctx, xml), insLine, 1,
          "인터페이스 메서드에 대응하는 XML id 없음: " + meth, "XML에 동일 id를 추가합니다.", fx));
      }
    }
    return out;
  }
  private static String base(Path p){ String n=p.getFileName().toString(); int i=n.lastIndexOf('.'); return (i>0)? n.substring(0,i):n; }
  private static int findClosingMapperLine(TextFile tf){ for(int i=tf.lineOffsets.size(); i>=1; i--) if(tf.lineText(i).contains("</mapper>")) return i; return -1; }
  private static String rel(ProjectContext ctx, Path p){ return ctx.projectRoot.relativize(p).toString().replace("\\","/"); }
}
