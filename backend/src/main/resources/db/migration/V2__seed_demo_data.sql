INSERT INTO places (id, name, category, region, address, latitude, longitude, description, theme, base_cost, source_url)
VALUES
    (1, '오죽헌', 'TOURIST_SPOT', '강릉', '강원 강릉시 율곡로3139번길 24', 37.7791280, 128.8784970, '율곡 이이와 신사임당의 흔적을 볼 수 있는 강릉 대표 관광지', '관광', 12000, 'https://www.gn.go.kr/museum/index.do'),
    (2, '강릉 커피축제', 'FESTIVAL', '강릉', '강원 강릉시 일원', 37.7521750, 128.8758360, '강릉 커피 문화를 즐길 수 있는 지역 축제', '축제', 40000, 'https://www.gncf.or.kr'),
    (3, '강릉 게스트하우스', 'ACCOMMODATION', '강릉', '강원 강릉시 경강로 일대', 37.7550920, 128.8966280, '친구 여행자가 숙박 항목으로 추가하기 좋은 강릉 숙소 예시', '숙박', 120000, 'https://korean.visitkorea.or.kr');

INSERT INTO benefits (id, title, benefit_type, region, target_category, discount_type, discount_value, start_date, end_date, condition_text, apply_method, official_url, calculation_type, source_name, source_url)
VALUES
    (1, '오죽헌 입장료 할인', 'ADMISSION_DISCOUNT', '강릉', 'TOURIST_SPOT', 'AMOUNT', 2000, '2026-06-01', '2026-06-30', '현장 제시 시 입장료 일부 할인', '영수증에서 바로 차감', 'https://www.gn.go.kr/museum/index.do', 'AUTO', '강릉시', 'https://www.gn.go.kr/museum/index.do'),
    (2, '강릉 커피축제 체험 쿠폰', 'LOCAL_COUPON', '강릉', 'FESTIVAL', 'AMOUNT', 30000, '2026-06-01', '2026-06-30', '축제 체험 프로그램 참여 시 쿠폰 적용', '영수증에서 바로 차감', 'https://www.gncf.or.kr', 'AUTO', '강릉문화재단', 'https://www.gncf.or.kr'),
    (3, '강릉페이 캐시백 안내', 'LOCAL_CURRENCY', '강릉', 'FESTIVAL', 'CASHBACK', 0, '2026-06-01', '2026-12-31', '강릉페이 사용 시 일부 가맹점 캐시백 가능', '참고 정보', 'https://www.gn.go.kr', 'REFERENCE', '강릉시', 'https://www.gn.go.kr'),
    (4, '강원 숙박 할인권', 'STAY_DISCOUNT', '강릉', 'ACCOMMODATION', 'AMOUNT', 30000, '2026-06-01', '2026-06-30', '공식 페이지에서 할인권 신청 후 사용 가능', '공식 페이지 신청 필요', 'https://korean.visitkorea.or.kr', 'EXTERNAL_REQUIRED', '대한민국 구석구석', 'https://korean.visitkorea.or.kr');

INSERT INTO place_benefits (place_id, benefit_id)
VALUES
    (1, 1),
    (2, 2),
    (2, 3),
    (3, 4);

INSERT INTO crawl_sources (id, source_name, source_type, base_url, crawl_method, enabled)
VALUES
    (1, '대한민국 구석구석', 'KTO', 'https://korean.visitkorea.or.kr', 'CRAWL', TRUE),
    (2, '여행가는 달', 'TRAVEL_MONTH', 'https://travelmonth.visitkorea.or.kr', 'CRAWL', TRUE),
    (3, '지자체 문화관광 사이트', 'LOCAL_GOV', 'https://www.gn.go.kr', 'CRAWL', TRUE),
    (4, '공공데이터포털', 'PUBLIC_DATA', 'https://www.data.go.kr', 'API', TRUE);
