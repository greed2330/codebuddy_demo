package com.example.codebuddypro.controller;

import com.example.codebuddypro.core.*;
import com.example.codebuddypro.rules.jdbc.JdbcUrlRule;
import com.example.codebuddypro.rules.mybatis.MapperSyncRule;
import com.example.codebuddypro.rules.typo.AjaxRestMismatchRule;
import com.example.codebuddypro.rules.typo.DtoGetterRule;
import com.example.codebuddypro.rules.typo.SimpleTypoAdviceRule;
import com.example.codebuddypro.rules.jsp.JstlCommentInsideChooseRule;
import com.example.codebuddypro.rules.layout.LayeringPackageRule;
import com.example.codebuddypro.rules.mvc.ViewResolverBeanRule;
import com.example.codebuddypro.rules.mvc.WebXmlDispatcherRule;
import com.example.codebuddypro.rules.advice.TryCatchAdviceRule;
import com.example.codebuddypro.rules.commentary.ProjectCommentaryAdviceRule;
import com.example.codebuddypro.rules.advice.LoggerAdviceRule;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.util.*;

@Controller
public class ScanController {

  private ProjectContext lastCtx;
  private List<Finding> lastFindings = List.of();
  private List<Advice> lastAdvice = List.of();

  @GetMapping("/scan")
  public String form() { return "scan_form"; }

  @PostMapping("/scan")
  public String doScan(@RequestParam String projectPath) throws Exception {
    ProjectScanner scanner = new ProjectScanner();
    lastCtx = scanner.buildContext(Path.of(projectPath));

    List<Rule> rules = List.of(
      new JstlCommentInsideChooseRule(),
      new JdbcUrlRule(),
      new MapperSyncRule(),
      new LayeringPackageRule(),
      new ViewResolverBeanRule(),
      new WebXmlDispatcherRule(),
      new DtoGetterRule(),
      new AjaxRestMismatchRule()
    );
    List<AdviceRule> adviceRules = List.of(
      new ProjectCommentaryAdviceRule(),
      new TryCatchAdviceRule(),
      new LoggerAdviceRule(),
      new SimpleTypoAdviceRule()
    );

    List<Finding> findings = new ArrayList<>();
    for (Rule r : rules) findings.addAll(r.check(lastCtx));
    findings.sort(Comparator
      .comparing((Finding f) -> f.severity).reversed()
      .thenComparing(f -> f.file==null? "" : f.file)
      .thenComparing(f -> f.lineStart==null? 0 : f.lineStart));

    List<Advice> advice = new ArrayList<>();
    for (AdviceRule ar : adviceRules) advice.addAll(ar.suggest(lastCtx));
    advice.sort(Comparator.comparing((Advice a) -> a.file==null? "" : a.file)
                          .thenComparingInt(a -> a.line));

    this.lastFindings = findings;
    this.lastAdvice = advice;
    return "redirect:/report";
  }

  @GetMapping("/report")
  public String report(Model model,
                       @RequestParam(required=false) String severity,
                       @RequestParam(required=false) String q) {
    List<Finding> list = new ArrayList<>(lastFindings);
    if (severity != null && !severity.isBlank())
      list.removeIf(f -> !f.severity.name().equalsIgnoreCase(severity));
    if (q != null && !q.isBlank()) {
      String k = q.toLowerCase();
      list.removeIf(f -> !(
        (f.file!=null && f.file.toLowerCase().contains(k)) ||
        (f.message!=null && f.message.toLowerCase().contains(k)) ||
        (f.hint!=null && f.hint.toLowerCase().contains(k))
      ));
    }
    model.addAttribute("count", list.size());
    model.addAttribute("findings", list);
    model.addAttribute("severities", Severity.values());

    model.addAttribute("adviceList", lastAdvice);
    model.addAttribute("adviceCount", lastAdvice.size());
    return "report";
  }

  public ProjectContext getLastCtx(){ return lastCtx; }
  public List<Finding> getLastFindings(){ return lastFindings; }
}
