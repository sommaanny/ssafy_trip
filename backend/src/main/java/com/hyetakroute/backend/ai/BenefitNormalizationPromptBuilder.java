package com.hyetakroute.backend.ai;

import org.springframework.stereotype.Component;

@Component
class BenefitNormalizationPromptBuilder {

    String build(RawBenefitDocumentForNormalization document) {
        String rawText = truncate(document.rawText(), 12_000);
        String rawHtml = truncate(document.rawHtml(), 4_000);
        String images = truncate(document.imageUrlsJson(), 2_000);

        return """
                너는 국내 여행 할인/혜택 데이터를 정제하는 백엔드 파이프라인이다.
                아래 원문은 공식/공공 웹페이지의 상세 본문이다.
                목록 제목만 보지 말고 상세 본문 기준으로 실제 할인 혜택인지 판단하라.

                JSON 객체만 응답하라. 마크다운, 설명, 주석은 절대 포함하지 마라.

                스키마:
                {
                  "isBenefit": true,
                  "title": "혜택명",
                  "benefitType": "LOCAL_COUPON|LOCAL_EVENT|FREE_EVENT|STAY_EVENT|DIGITAL_TOUR_CARD|OTHER",
                  "region": "지역명",
                  "placeName": "장소명 또는 null",
                  "targetCategory": "ACCOMMODATION|TOURIST_SPOT|EXPERIENCE|FESTIVAL|TRANSPORT|FOOD|SHOPPING|OTHER",
                  "discountType": "AMOUNT|RATE|FREE|CASHBACK|INFO|UNKNOWN",
                  "discountValue": 0,
                  "startDate": "yyyy-MM-dd 또는 null",
                  "endDate": "yyyy-MM-dd 또는 null",
                  "conditionText": "할인 조건, 제외 조건, 가격표",
                  "applyMethod": "신청/사용 방법",
                  "officialUrl": "공식 상세 URL",
                  "calculationType": "AUTO|REFERENCE|EXTERNAL_REQUIRED",
                  "confidenceScore": 0.0
                }

                규칙:
                - 실제 금액 차감, 요율 할인, 무료, 캐시백처럼 비용에 영향을 주면 isBenefit=true.
                - 단순 모집/행사 안내이고 금액 할인 정보가 없으면 isBenefit=false, discountType="INFO", calculationType="REFERENCE".
                - 할인액/할인율이 명확하면 calculationType="AUTO".
                - 외부 신청/쿠폰 발급이 필요해도 금액이 명확하면 calculationType="EXTERNAL_REQUIRED" 또는 "AUTO" 중 서비스 비용 계산에 바로 반영 가능한 쪽을 선택한다.
                - discountValue는 AMOUNT면 원 단위 정수, RATE면 퍼센트 정수, FREE/INFO/UNKNOWN이면 0.
                - 날짜를 연도 없이 월/일만 알 수 있으면 publishedAt의 연도를 기준으로 추정하되 확실하지 않으면 null.

                메타데이터:
                - rawDocumentId: %d
                - sourceUrl: %s
                - title: %s
                - publishedAt: %s

                본문 텍스트:
                %s

                본문 HTML 일부:
                %s

                이미지 메타데이터:
                %s
                """.formatted(
                document.id(),
                document.sourceUrl(),
                document.title(),
                document.publishedAt(),
                rawText,
                rawHtml,
                images
        );
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
