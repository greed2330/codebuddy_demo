<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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