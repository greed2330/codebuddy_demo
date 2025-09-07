package com.example.codebuddypro.rules.mvc;

import com.example.codebuddypro.core.*; import java.nio.file.*; import java.util.*;

public class WebXmlDispatcherRule implements Rule {
  public String id(){ return "MVC_001"; }
  public String name(){ return "web.xml DispatcherServlet 확인"; }
  public String description(){ return "web.xml에 DispatcherServlet 등록 여부 점검"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();
    Path webxml = ctx.projectRoot.resolve("src/main/webapp/WEB-INF/web.xml");
    if (!Files.exists(webxml)) return out;
    String txt = Files.readString(webxml);
    if (!txt.contains("org.springframework.web.servlet.DispatcherServlet")) {
      out.add(Finding.of(id(), Severity.ERROR,
        ctx.projectRoot.relativize(webxml).toString().replace("\\","/"),
        1,1, "DispatcherServlet 미등록", "web.xml에 DispatcherServlet을 추가하세요.", null));
    }
    return out;
  }
}
