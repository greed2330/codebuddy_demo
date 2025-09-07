package com.example.codebuddypro.rules.commentary;

import com.example.codebuddypro.core.Advice;
import com.example.codebuddypro.core.AdviceRule;
import com.example.codebuddypro.core.ProjectContext;
import com.example.codebuddypro.rules.commentary.model.ProjectSummary;
import com.example.codebuddypro.rules.commentary.services.AjaxUsageScanner;
import com.example.codebuddypro.rules.commentary.services.DtoGetterInspector;
import com.example.codebuddypro.rules.commentary.services.TypoScanner;

import java.util.*;

public class ProjectCommentaryAdviceRule implements AdviceRule {

    @Override public String id()          { return "PROJECT_COMMENTARY"; }
    @Override public String name()        { return "프로젝트 종합 코멘트"; }
    @Override public String description() { return "프로젝트 단위 총평/세부 조언을 1건의 Advice로 제공합니다."; }

    @Override
    public List<Advice> suggest(ProjectContext ctx) throws Exception {
        // 1) 하위 모듈 실행
        DtoGetterInspector.DtoStats dto = new DtoGetterInspector().inspect(ctx);
        AjaxUsageScanner.AjaxStats ajax = new AjaxUsageScanner().scan(ctx);
        TypoScanner.TypoStats typo = new TypoScanner().scan(ctx);

        int javaCount = ctx.javaFiles == null ? 0 : ctx.javaFiles.size();
        int jspCount  = ctx.jspFiles  == null ? 0 : ctx.jspFiles.size();

        // 2) 요약/세부 메시지 구성
        ProjectSummary summary = new ProjectSummary();
        summary.setCounts(javaCount, jspCount);
        summary.setDto(dto);
        summary.setAjax(ajax);
        summary.setTypo(typo);

        String summaryMsg = summary.buildSummaryLine();
        String detailMsg  = summary.buildDetailText();

        Advice rollup = new Advice(
                "_PROJECT_SUMMARY_",
                1,
                summaryMsg,
                detailMsg,
                ""
        );
        return Collections.singletonList(rollup);
    }
}
