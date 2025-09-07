<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="ko">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>CodeBuddy Pro</title>

  <!-- 전역 스타일 -->
  <link rel="stylesheet" href="/resources/css/codebuddy.css"/>

  <!-- 전역 스크립트 -->
<script>
	(function(){
	  // 파일 경로 복사
	  document.addEventListener('click', function(e){
	    const btn = e.target.closest('button[data-copy]');
	    if(!btn) return;
	    const text = btn.getAttribute('data-copy') || '';
	    navigator.clipboard.writeText(text).then(()=>{
	      btn.textContent = '복사됨';
	      setTimeout(()=> btn.textContent = '복사', 1200);
	    });
	  });

	  // scan_form: 로컬 저장/불러오기
	  const rememberBtn = document.getElementById('rememberPathBtn');
	  const loadBtn = document.getElementById('loadPathBtn');
	  const pathInput = document.getElementById('projectPath');

	  if(rememberBtn && pathInput){
	    rememberBtn.addEventListener('click', ()=>{
	      localStorage.setItem('codebuddy.lastPath', pathInput.value.trim());
	      rememberBtn.textContent = '저장됨';
	      setTimeout(()=> rememberBtn.textContent = '현재 경로 저장', 1200);
	    });
	  }
	  if(loadBtn && pathInput){
	    loadBtn.addEventListener('click', ()=>{
	      const v = localStorage.getItem('codebuddy.lastPath') || '';
	      if(v) pathInput.value = v;
	    });
	  }
	})();
</script>
</head>
<body>
<header class="cb-header">
  <div class="cb-container">
    <a class="brand" href="${pageContext.request.contextPath}/scan">CodeBuddy Pro</a>
    <nav class="nav">
      <a class="nav-link" href="${pageContext.request.contextPath}/scan">새 스캔</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/report">리포트</a>
    </nav>
  </div>
</header>

<main class="cb-container">
  <!-- 각 JSP가 실제 콘텐츠를 렌더링 -->
</main>

<footer class="cb-footer">
  <div class="cb-container">
    <span>© CodeBuddy Pro</span>
    <span class="muted">JDK 11 / Spring Boot / JSP</span>
  </div>
</footer>
</body>
</html>
