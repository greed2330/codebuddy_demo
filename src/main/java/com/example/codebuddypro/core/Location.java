package com.example.codebuddypro.core;

public class Location {
  public String file;
  public int lineStart;   public int colStart;
  public int lineEnd;     public int colEnd;

  public Location() {}
  public Location(String file, int lineStart, int colStart, int lineEnd, int colEnd) {
    this.file=file; this.lineStart=lineStart; this.colStart=colStart; this.lineEnd=lineEnd; this.colEnd=colEnd;
  }
}
