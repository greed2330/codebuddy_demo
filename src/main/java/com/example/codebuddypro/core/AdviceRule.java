package com.example.codebuddypro.core;
import java.util.List;

public interface AdviceRule {
  String id();
  String name();
  String description();
  List<Advice> suggest(ProjectContext ctx) throws Exception;
}
