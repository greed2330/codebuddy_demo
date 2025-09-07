package com.example.codebuddypro.parsers;

import java.nio.file.*;
import java.util.*;

public class TextFile {
  public final Path path;
  public final String content;
  public final List<Integer> lineOffsets;

  private TextFile(Path path, String content, List<Integer> lineOffsets) {
    this.path=path; this.content=content; this.lineOffsets=lineOffsets;
  }
  public static TextFile load(Path p) throws Exception {
    String content = Files.readString(p);
    List<Integer> offs = new ArrayList<>();
    offs.add(0);
    for (int i=0;i<content.length();i++) if (content.charAt(i)=='\n') offs.add(i+1);
    return new TextFile(p, content, offs);
  }
  public int pos(int line1, int col1) {
    int idx = Math.max(1, Math.min(line1, lineOffsets.size())) - 1;
    int start = lineOffsets.get(idx);
    return start + Math.max(1, col1) - 1;
  }
  public String slice(int startPos, int endPos) { return content.substring(startPos, Math.min(endPos, content.length())); }
  public String lineText(int line1) {
    int idx = Math.max(1, Math.min(line1, lineOffsets.size())) - 1;
    int start = lineOffsets.get(idx);
    int end = (idx+1 < lineOffsets.size()) ? lineOffsets.get(idx+1) - 1 : content.length();
    if (end>start && content.charAt(end-1)=='\r') end--;
    return content.substring(start, end);
  }
}
