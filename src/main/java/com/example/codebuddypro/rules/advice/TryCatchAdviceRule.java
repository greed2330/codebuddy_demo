package com.example.codebuddypro.rules.advice;

import com.example.codebuddypro.core.*; import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*; import java.util.regex.*;

public class TryCatchAdviceRule implements AdviceRule {
  private static final Pattern DB_CALL = Pattern.compile("PreparedStatement|ResultSet|executeQuery|executeUpdate");

  public String id(){ return "ADV_TRYCATCH"; }
  public String name(){ return "DB 호출 예외처리 권장"; }
  public String description(){ return "DB 작업은 try-catch로 감싸는 게 안전합니다"; }

  public List<Advice> suggest(ProjectContext ctx) throws Exception {
    List<Advice> out = new ArrayList<>();
    for (Path java : ctx.javaFiles) {
      TextFile tf = TextFile.load(java);
      for (int i=1;i<=tf.lineOffsets.size();i++) {
        String line = tf.lineText(i);
        if (DB_CALL.matcher(line).find() && !line.contains("try")) {
          Advice adv = new Advice();
          adv.file = ctx.projectRoot.relativize(java).toString().replace("\\","/");
          adv.line = i;
          adv.message = "DB 호출이 try-catch로 감싸져 있지 않습니다.";
          adv.rationale = "SQLException 등 예외를 안전히 처리하고 로그를 남기세요.";
          adv.example = "try {\n  // DB 코드\n} catch (SQLException e) {\n  // 로그 및 사용자 친화적 처리\n}";
          out.add(adv);
        }
      }
    }
    return out;
  }
}
