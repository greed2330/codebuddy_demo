package com.example.codebuddypro.rules.commentary.model;

import com.example.codebuddypro.rules.commentary.services.AjaxUsageScanner;
import com.example.codebuddypro.rules.commentary.services.DtoGetterInspector;
import com.example.codebuddypro.rules.commentary.services.TypoScanner;

public class ProjectSummary {

    private int javaCount;
    private int jspCount;
    private DtoGetterInspector.DtoStats dto;
    private AjaxUsageScanner.AjaxStats ajax;
    private TypoScanner.TypoStats typo;

    public void setCounts(int javaCount, int jspCount) {
        this.javaCount = javaCount;
        this.jspCount = jspCount;
    }
    public void setDto(DtoGetterInspector.DtoStats dto) { this.dto = dto; }
    public void setAjax(AjaxUsageScanner.AjaxStats ajax) { this.ajax = ajax; }
    public void setTypo(TypoScanner.TypoStats typo) { this.typo = typo; }

    public String buildSummaryLine() {
        int score = 100;

        if (dto.missingCount > 0) score -= 20;
        if (ajax.totalCalls > 0) score -= 5;
        int typoPenalty = Math.min((typo.jsTypos + typo.javaTypos) * 3, 15);
        score -= typoPenalty;
        if (score < 0) score = 0;

        String health;
        if (score >= 90)      health = "전반적으로 안정적입니다 👍";
        else if (score >= 75) health = "대체로 양호하나 개선점이 있습니다 🙂";
        else if (score >= 60) health = "중간 수준, 일부 리스크가 있습니다 ⚠️";
        else                  health = "주의 필요! 즉시 개선 권장 🚧";

        return String.format(
            "프로젝트 총평: %s (점수 %d/100) — Java %d개, JSP %d개, DTO %d개(누락 %d), Ajax %d건, 오타 징후 %d건",
            health, score,
            javaCount, jspCount,
            dto.totalDtos, dto.missingCount,
            ajax.totalCalls,
            (typo.jsTypos + typo.javaTypos)
        );
    }

    public String buildDetailText() {
        StringBuilder sb = new StringBuilder();

        // DTO
        sb.append("• DTO 확인: ");
        if (dto.missingCount == 0) {
            sb.append("모든 DTO의 getter 구성이 양호합니다.\n");
        } else {
            sb.append(dto.missingCount).append("개 클래스에서 getter 누락이 감지되었습니다.\n");
            if (!dto.sampleIssues.isEmpty()) {
                sb.append("  예: ").append(String.join(" / ", dto.sampleIssues)).append("\n");
            }
            sb.append("  → JSP EL, Jackson 직렬화 이슈가 날 수 있으니 필요한 getter를 추가하세요.\n");
        }

        // Ajax
        sb.append("• Ajax 사용: ");
        if (ajax.totalCalls == 0) {
            sb.append("감지된 호출이 없습니다.\n");
        } else {
            sb.append(ajax.totalCalls).append("건 감지. ");
            if (ajax.noContentType > 0) sb.append("Content-Type 누락 ").append(ajax.noContentType).append("건, ");
            if (ajax.jsonNoStringify > 0) sb.append("JSON.stringify 누락 ").append(ajax.jsonNoStringify).append("건, ");
            sb.append("\n  → JSON 전송 시 'Content-Type: application/json' 및 JSON.stringify(...)를 확인하세요.\n");
        }

        // 오타
        sb.append("• 오타 휴리스틱: JS ").append(typo.jsTypos)
          .append("건 / Java ").append(typo.javaTypos).append("건 감지.\n")
          .append("  → IDE 인스펙션을 켜고 PR에서 정적 분석을 돌리면 예방에 효과적입니다.\n");

        sb.append("• 권장: 단위테스트로 REST 컨트랙트(메서드/경로/미디어타입)를 검증하고, ");
        sb.append("JSP에서는 가능하면 Fetch API 표준 코드 패턴을 일관되게 사용하세요.\n");

        return sb.toString();
    }
}
