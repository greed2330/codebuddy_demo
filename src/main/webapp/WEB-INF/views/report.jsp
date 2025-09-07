<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="layout.jsp"/>

<section class="cb-section">

  <!-- 상단: 총평 -->
  <c:if test="${not empty summaryAdvice}">
    <article class="card summary">
      <div class="card-body">
        <div class="summary-head">
          <h2 class="summary-title">프로젝트 총평</h2>
          <span class="badge success">SUMMARY</span>
        </div>
        <p class="summary-message">${summaryAdvice.message}</p>
        <details open>
          <summary>근거/세부 의견</summary>
          <pre class="summary-rationale">${summaryAdvice.rationale}</pre>
        </details>
      </div>
    </article>
  </c:if>

  <!-- 스티키 필터바 -->
  <div class="filter-bar sticky">
    <form class="filter-form" method="get" action="${pageContext.request.contextPath}/report">
      <div class="filter-group">
        <label class="filter-label">심각도</label>
        <select name="severity" class="select">
          <option value="">전체</option>
          <c:forEach var="s" items="${severities}">
            <option value="${s}" <c:if test="${param.severity==s}">selected</c:if>>${s}</option>
          </c:forEach>
        </select>
      </div>
      <div class="filter-group grow">
        <label class="filter-label">검색</label>
        <input class="input" type="text" name="q" value="${param.q}" placeholder="파일/메시지 텍스트 검색"/>
      </div>
      <button class="btn primary" type="submit">필터</button>
      <a class="btn" href="${pageContext.request.contextPath}/patch/download">패치 ZIP 다운로드</a>
    </form>
    <div class="meta">
      <span class="badge neutral">Findings: ${count}</span>
      <span class="badge neutral">Advice: ${adviceCount}</span>
    </div>
  </div>

  <!-- Findings -->
  <h2 class="section-title">진단 결과</h2>
  <c:forEach var="f" items="${findings}">
    <article class="card finding" data-severity="${f.severity}">
      <div class="card-body">
        <div class="row between">
          <h3 class="title">${f.message}</h3>
          <span class="badge ${f.severity}">${f.severity}</span>
        </div>

        <div class="meta-row">
          <div class="meta-item">
            <span class="key">Rule</span>
            <code class="code">${f.ruleId}</code>
          </div>
          <div class="meta-item">
            <span class="key">File</span>
            <code class="code">${f.file}<c:if test="${f.lineStart!=null}">:${f.lineStart}</c:if></code>
            <button class="btn tiny outline" data-copy="${f.file}">복사</button>
          </div>
        </div>

        <c:choose>
          <c:when test="${f.fix!=null}">
            <details class="details">
              <summary>자동 수정 제안</summary>
              <p class="muted">${f.fix.description}</p>
              <pre class="diff">
<c:if test="${not empty f.fix.original}">- ${f.fix.original}</c:if>
+ ${f.fix.replacement}
              </pre>
            </details>
          </c:when>
          <c:otherwise>
            <details class="details">
              <summary>설명 / 힌트</summary>
              <p class="muted"><b>Hint</b> — ${f.hint}</p>
            </details>
          </c:otherwise>
        </c:choose>
      </div>
    </article>
  </c:forEach>

  <!-- Advice -->
  <h2 class="section-title">조언 (Advice)</h2>
  <c:forEach var="a" items="${adviceList}">
    <article class="card advice">
      <div class="card-body">
        <div class="row between">
          <h3 class="title">${a.message}</h3>
          <span class="badge info">ADVICE</span>
        </div>
        <div class="meta-row">
          <div class="meta-item">
            <span class="key">File</span>
            <code class="code">${a.file}:${a.line}</code>
            <button class="btn tiny outline" data-copy="${a.file}">복사</button>
          </div>
        </div>
        <details class="details">
          <summary>근거 보기</summary>
          <p class="muted">${a.rationale}</p>
        </details>
        <details class="details">
          <summary>예시 보기</summary>
          <pre class="diff">${a.example}</pre>
        </details>
      </div>
    </article>
  </c:forEach>
</section>
