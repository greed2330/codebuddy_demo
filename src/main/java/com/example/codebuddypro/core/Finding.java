package com.example.codebuddypro.core;

public class Finding {
  public String ruleId, name, description;
  public Severity severity;
  public String file;
  public Integer lineStart, colStart;
  public String message, hint;
  public Fix fix;

	//Getter 메소드 추가
	 public String getRuleId() { return ruleId; }
	 public String getName() { return name; }
	 public String getDescription() { return description; }
	 public Severity getSeverity() { return severity; }
	 public String getFile() { return file; }
	 public Integer getLineStart() { return lineStart; }
	 public Integer getColStart() { return colStart; }
	 public String getMessage() { return message; }
	 public String getHint() { return hint; }
	 public Fix getFix() { return fix; }
  
  public static Finding of(String ruleId, Severity sev, String file, Integer lineStart,
                           Integer colStart, String msg, String hint, Fix fix) {
    Finding f = new Finding();
    f.ruleId=ruleId; f.severity=sev; f.file=file; f.lineStart=lineStart; f.colStart=colStart;
    f.message=msg; f.hint=hint; f.fix=fix; return f;
  }
}
