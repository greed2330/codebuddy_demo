package com.example.codebuddypro.rules.mvc;

import com.example.codebuddypro.core.*; import java.nio.file.*; import java.util.*;

public class ViewResolverBeanRule implements Rule {
  public String id(){ return "MVC_002"; }
  public String name(){ return "InternalResourceViewResolver Bean 확인"; }
  public String description(){ return "XML 기반 MVC에서 뷰 리졸버 존재 여부 점검"; }

  public List<Finding> check(ProjectContext ctx) throws Exception {
    List<Finding> out = new ArrayList<>();
    for (Path xml : ctx.xmlFiles) {
      String p = xml.toString().replace("\\","/");
      String txt = Files.readString(xml);
      if (txt.contains("org.springframework.web.servlet.view.InternalResourceViewResolver")) return out;
    }
    out.add(Finding.of(id(), Severity.WARNING, null, null, null,
      "뷰 리졸버 Bean을 찾지 못했습니다.", "XML에서 InternalResourceViewResolver를 등록하세요.", null));
    return out;
  }
}
