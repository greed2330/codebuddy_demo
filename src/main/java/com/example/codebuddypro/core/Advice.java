package com.example.codebuddypro.core;

public class Advice {
  public String file;
  public int line;
  public String message;
  public String rationale;
  public String example;
  
  

  public Advice() {
	super();
}

//생성자 추가
  public Advice(String file, int line, String message, String rationale, String example) {
      this.file = file;
      this.line = line;
      this.message = message;
      this.rationale = rationale;
      this.example = example;
  }
  
  // Getter 메소드 추가
  public String getFile() { return file; }
  public int getLine() { return line; }
  public String getMessage() { return message; }
  public String getRationale() { return rationale; }
  public String getExample() { return example; }
}