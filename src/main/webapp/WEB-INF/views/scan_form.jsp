<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<jsp:include page="layout.jsp"/>

<section class="cb-section">
  <article class="card">
    <div class="card-body">
      <h2 class="title">프로젝트 스캔</h2>
      <p class="muted">프로젝트 루트 경로를 입력하고 스캔을 시작하세요.</p>

      <form class="stack gap" method="post" action="${pageContext.request.contextPath}/scan">
        <label class="label">프로젝트 경로</label>
        <input class="input" type="text" name="projectPath" id="projectPath" placeholder="D:\workspace\my-app" required/>
        <div class="row">
          <button class="btn primary" type="submit">스캔 실행</button>
          <button class="btn" type="button" id="rememberPathBtn">현재 경로 저장</button>
          <button class="btn outline" type="button" id="loadPathBtn">저장된 경로 불러오기</button>
        </div>
      </form>
    </div>
  </article>
</section>
