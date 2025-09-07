package com.example.codebuddypro.core;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class ProjectContext {
  public Path projectRoot;
  public Map<String, String> properties;
  public Map<String, Object> yaml;
  public List<java.nio.file.Path> javaFiles;
  public List<java.nio.file.Path> jspFiles;
  public List<java.nio.file.Path> mybatisXmlFiles;
  public List<java.nio.file.Path> xmlFiles;
  public Path pomXml;
}
