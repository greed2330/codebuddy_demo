package com.example.codebuddypro.rules.layout;

import com.example.codebuddypro.core.*; import java.nio.file.*; import java.util.*;

public class LayeringPackageRule implements Rule {
  public String id(){ return "LAY_001"; }
  public String name(){ return "레이어/파일명 규칙"; }
  public String description(){ return "controller/service/repository/dao 접미사 권장"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();
    for (Path java : ctx.javaFiles) {
      String path = ctx.projectRoot.relativize(java).toString().replace("\\","/");
      String name = java.getFileName().toString();
      if (path.contains("/controller/") && !name.endsWith("Controller.java"))
        out.add(Finding.of(id(), Severity.INFO, path, 1,1, "컨트롤러는 *Controller.java 권장", "네이밍 일관성", null));
      if (path.contains("/service/") && !(name.endsWith("Service.java")||name.endsWith("ServiceImpl.java")))
        out.add(Finding.of(id(), Severity.INFO, path, 1,1, "서비스는 *Service / *ServiceImpl 권장", "네이밍 일관성", null));
    }
    return out;
  }
}
