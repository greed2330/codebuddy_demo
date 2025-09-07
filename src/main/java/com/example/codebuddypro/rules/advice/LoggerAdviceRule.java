package com.example.codebuddypro.rules.advice;

import com.example.codebuddypro.core.*; import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*;

public class LoggerAdviceRule implements AdviceRule {
  public String id(){ return "ADV_LOGGER"; }
  public String name(){ return "System.out 대신 로거 사용"; }
  public String description(){ return "표준 출력 대신 로깅 프레임워크 권장"; }

  public List<Advice> suggest(ProjectContext ctx) throws Exception {
    List<Advice> out = new ArrayList<>();
    for (Path java : ctx.javaFiles) {
      TextFile tf = TextFile.load(java);
      for (int i=1;i<=tf.lineOffsets.size();i++) {
        String line = tf.lineText(i);
        if (line.contains("System.out.println(")) {
          Advice adv = new Advice();
          adv.file = ctx.projectRoot.relativize(java).toString().replace("\\","/");
          adv.line = i;
          adv.message = "System.out.println 사용을 감지했습니다.";
          adv.rationale = "로깅 레벨/출력제어/포맷/추적에 유리한 Logger로 전환하세요.";
          adv.example = "private static final Logger log = LoggerFactory.getLogger(클래스명.class);\nlog.info(\"메시지\");";
          out.add(adv);
        }
      }
    }
    return out;
  }
}
