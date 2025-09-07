package com.example.codebuddypro.core;

public class Fix {
  public String description;
  public Location loc;
  public String original;
  public String replacement;
  public String beforeCtx;
  public String afterCtx;
  public String originalPreview;
  public String replacementPreview;

  // Getter 메소드 추가
  public String getDescription() { return description; }
  public Location getLoc() { return loc; }
  public String getOriginal() { return original; }
  public String getReplacement() { return replacement; }
  public String getBeforeCtx() { return beforeCtx; }
  public String getAfterCtx() { return afterCtx; }
  public String getOriginalPreview() { return originalPreview; }
  public String getReplacementPreview() { return replacementPreview; }
}
