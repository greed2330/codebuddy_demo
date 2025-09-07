package com.example.codebuddypro.core;

import com.example.codebuddypro.parsers.TextFile;
import java.nio.file.*; import java.util.*;

public class QuickFixEngine {
  public static String buildUnifiedDiff(Path projectRoot, List<Finding> findings) throws Exception {
    Map<Path, List<Fix>> byFile = new LinkedHashMap<>();
    for (Finding f : findings) {
      if (f.fix == null || f.file == null) continue;
      Path p = projectRoot.resolve(f.file).normalize();
      byFile.computeIfAbsent(p, k -> new ArrayList<>()).add(f.fix);
    }

    StringBuilder sb = new StringBuilder();
    for (var e : byFile.entrySet()) {
      Path file = e.getKey();
      List<Fix> fixes = e.getValue();
      fixes.sort(Comparator.comparingInt(a -> a.loc.lineStart*100000 + a.loc.colStart));

      TextFile tf = TextFile.load(file);
      sb.append("--- a/").append(projectRoot.relativize(file)).append("\n");
      sb.append("+++ b/").append(projectRoot.relativize(file)).append("\n");

      for (Fix fx : fixes) {
        int startPos = tf.pos(fx.loc.lineStart, fx.loc.colStart);
        int endPos   = tf.pos(fx.loc.lineEnd,   fx.loc.colEnd);
        String line  = tf.lineText(fx.loc.lineStart);

        sb.append("@@ -").append(fx.loc.lineStart).append(",1 +")
          .append(fx.loc.lineStart).append(",1 @@\n");
        sb.append("-").append(line).append("\n");
        String newLine = line.substring(0, fx.loc.colStart-1) + fx.replacement + line.substring(fx.loc.colEnd-1);
        sb.append("+").append(newLine).append("\n");
      }
    }
    return sb.toString();
  }
}
