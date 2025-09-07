package com.example.codebuddypro.core;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

import org.yaml.snakeyaml.Yaml;

public class ProjectScanner {
  public ProjectContext buildContext(Path root) throws Exception {
    ProjectContext ctx = new ProjectContext();
    ctx.projectRoot = root;

    List<Path> all = new ArrayList<>();
    Files.walk(root).forEach(all::add);

    ctx.javaFiles = all.stream()
    	    .filter(p -> p.toString().endsWith(".java"))
    	    .collect(Collectors.toList()); // 변경

	ctx.jspFiles = all.stream().filter(p -> p.toString().endsWith(".jsp")).collect(Collectors.toList());

	ctx.mybatisXmlFiles = all.stream()
	    .filter(p -> p.toString().matches(".*mapper.*\\.xml$|.*mappers?.*\\.xml$"))
	    .collect(Collectors.toList());

	ctx.xmlFiles = all.stream()
	    .filter(p -> p.toString().endsWith(".xml"))
	    .collect(Collectors.toList());

	ctx.pomXml = all.stream()
	    .filter(p -> p.getFileName().toString().equals("pom.xml"))
	    .findFirst().orElse(null);

	Path propsPath = root.resolve("src/main/resources/application.properties");
	Path ymlPath   = root.resolve("src/main/resources/application.yml");

    ctx.properties = Map.of();
    if (Files.exists(propsPath)) {
      var props = new java.util.Properties();
      try (var in = Files.newInputStream(propsPath)) { props.load(in); }
      Map<String,String> m = new HashMap<>();
      for (var e : props.entrySet()) m.put(e.getKey().toString(), e.getValue().toString());
      ctx.properties = m;
    }

    ctx.yaml = Map.of();
    if (Files.exists(ymlPath)) {
      try (var in = Files.newInputStream(ymlPath)) {
        Object obj = new Yaml().load(in);
        if (obj instanceof Map) ctx.yaml = (Map<String,Object>) obj;
      }
    }
    return ctx;
  }
}
