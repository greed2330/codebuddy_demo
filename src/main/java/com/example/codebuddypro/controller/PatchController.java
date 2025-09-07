package com.example.codebuddypro.controller;

import com.example.codebuddypro.core.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*; import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.nio.charset.StandardCharsets; import java.util.List;

@Controller
public class PatchController {

  @Autowired private ScanController scan;

  @GetMapping("/patch/download")
  public ResponseEntity<byte[]> downloadPatch() throws Exception {
    ProjectContext ctx = scan.getLastCtx();
    List<Finding> list = scan.getLastFindings();
    String diff = (ctx==null || list.isEmpty())
      ? "# no fixes\n"
      : QuickFixEngine.buildUnifiedDiff(ctx.projectRoot, list);

    HttpHeaders h = new HttpHeaders();
    h.setContentType(MediaType.TEXT_PLAIN);
    h.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=codebuddy.patch");
    return new ResponseEntity<>(diff.getBytes(StandardCharsets.UTF_8), h, HttpStatus.OK);
  }
}
