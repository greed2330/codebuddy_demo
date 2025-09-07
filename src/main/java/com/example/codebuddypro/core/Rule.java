package com.example.codebuddypro.core;
import java.util.List;

public interface Rule {
  String id();
  String name();
  String description();
  List<Finding> check(ProjectContext ctx) throws Exception;
}
