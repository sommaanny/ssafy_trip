DELETE FROM plan_item_benefits WHERE benefit_id BETWEEN 1 AND 50;
UPDATE plan_items SET place_id = NULL WHERE place_id BETWEEN 1 AND 50;
DELETE FROM place_benefits WHERE place_id BETWEEN 1 AND 50 OR benefit_id BETWEEN 1 AND 50;
DELETE FROM benefits WHERE id BETWEEN 1 AND 50;
DELETE FROM places WHERE id BETWEEN 1 AND 50;

INSERT INTO places (id, name, category, region, address, latitude, longitude, description, theme, base_cost, source_url)
VALUES
    (1, '녹색도시체험센터', 'ACCOMMODATION', '강릉', '강원특별자치도 강릉시 난설헌로 131', 37.7898368, 128.9079113, '강릉관광개발공사가 운영하는 숙박/체험 시설입니다. 객실 감면 행사 게시글과 연결됩니다.', '숙박', 100000, 'https://www.gtdc.or.kr/pub/Ezen.do'),
    (2, '안목여행자센터', 'TOURIST_SPOT', '강릉', '강원특별자치도 강릉시 창해로14번길 51-4', 37.7721014, 128.9479475, '안목해변 일대 야간관광 및 커피 체험 프로그램 운영 장소입니다.', '관광', 0, 'https://www.gtdc.or.kr/pub/bbsevent/9419.do'),
    (3, '강릉오죽한옥마을', 'ACCOMMODATION', '강릉', '강원특별자치도 강릉시 죽헌길 114', 37.7769227, 128.8764410, '오죽권 전통문화, 미식관광, 축제 프로그램이 열리는 한옥 숙박/체험 시설입니다.', '전통문화', 80000, 'https://www.gtdc.or.kr/pub/ojuk.do'),
    (4, '오죽헌', 'TOURIST_SPOT', '강릉', '강원특별자치도 강릉시 운정동 643', 37.7900100, 128.8862700, '오죽클러스터 전통문화축제의 주요 행사 권역입니다.', '역사', 0, 'https://www.gtdc.or.kr/pub/bbsevent/9351.do'),
    (5, '강릉 바다내음캠핑장', 'ACCOMMODATION', '강릉', '강원특별자치도 강릉시 강동면 율곡로 1616', 37.7242329, 128.9696711, '강릉관광개발공사가 운영하는 해안 캠핑 시설입니다.', '캠핑', 30000, 'https://www.gtdc.or.kr/pub/autocamping.do'),
    (6, '강릉 희망하우스', 'ACCOMMODATION', '강릉', '강원특별자치도 강릉시 강동면 율곡로 1616', 37.7242329, 128.9696711, '강릉 바다내음캠핑장 권역의 숙박형 시설로 시숙 이벤트 게시글과 연결됩니다.', '숙박', 70000, 'https://www.gtdc.or.kr/pub/bbsevent/9390.do'),
    (7, '강릉 월화거리', 'FESTIVAL', '강릉', '강원특별자치도 강릉시 금성로 11', 37.7535669, 128.8973105, '강릉 도심 축제와 야간관광 행사가 열리는 거리형 관광지입니다.', '축제', 0, 'https://www.gtdc.or.kr/pub/bbsevent/9277.do'),
    (8, '강릉과학산업진흥원 본관', 'EXPERIENCE', '강릉', '강원특별자치도 강릉시 과학단지로 106-11', 37.7945953, 128.8530435, '강릉커피분석공정센터 교육 공고와 연결되는 기관 시설입니다.', '커피', 0, 'https://www.gsipa.or.kr/html/about/location.html'),
    (9, '숲사랑홍보관', 'TOURIST_SPOT', '강릉', '강원특별자치도 강릉시 사천면 미노길 1', 37.8216559, 128.8495923, 'ON빛 포레스트 미디어아트관 관련 게시글과 연결되는 물리 시설입니다.', '전시', 0, 'https://www.gtdc.or.kr/pub/bbsevent/9405.do');

INSERT INTO benefits (id, title, benefit_type, region, target_category, discount_type, discount_value, start_date, end_date, condition_text, apply_method, official_url, calculation_type, source_name, source_url)
VALUES
    (1, '녹색도시체험센터 비수기(3월~6월) 객실 30% 특별 감면 안내', 'LOCAL_COUPON', '강릉', 'ACCOMMODATION', 'RATE', 30, '2026-01-28', NULL, '녹색도시체험센터 비수기 객실 감면 게시글 기준입니다. 세부 조건과 운영 여부는 공식 게시글을 확인해야 합니다.', '공식 게시글 확인 후 예약/신청', 'https://www.gtdc.or.kr/pub/bbsevent/9397.do', 'AUTO', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9397.do'),
    (2, '[야간관광 체험안내] 체즈베 별빛 영감소 체험프로그램 운영', 'LOCAL_EVENT', '강릉', 'TOURIST_SPOT', 'INFO', 0, '2026-03-18', NULL, '장소가 안목여행자센터 일원으로 명시된 야간관광 체험 프로그램입니다.', '공식 게시글 확인 후 참여/신청', 'https://www.gtdc.or.kr/pub/bbsevent/9419.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9419.do'),
    (3, '[야간관광 체험 안내] 체즈베 레인보우 체험프로그램 운영', 'LOCAL_EVENT', '강릉', 'TOURIST_SPOT', 'INFO', 0, '2025-07-10', NULL, '안목권 야간관광 체험 프로그램입니다. 세부 장소와 일정은 공식 게시글을 확인해야 합니다.', '공식 게시글 확인 후 참여/신청', 'https://www.gtdc.or.kr/pub/bbsevent/9275.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9275.do'),
    (4, '[2025년도 오죽클러스터 관광 활성화 사업] 오죽클러스터 전통문화축제 운영', 'LOCAL_EVENT', '강릉', 'FESTIVAL', 'INFO', 0, '2025-10-29', NULL, '오죽헌 및 오죽한옥마을 일원에서 진행되는 전통문화축제입니다.', '공식 게시글 확인 후 방문', 'https://www.gtdc.or.kr/pub/bbsevent/9351.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9351.do'),
    (5, '강릉에서 즐기는 첫 빵축제&포럼 <빵 굽는 마을 오죽> 행사 안내', 'LOCAL_EVENT', '강릉', 'FESTIVAL', 'INFO', 0, '2025-10-02', NULL, '오죽한옥마을 일원에서 진행되는 빵축제/포럼 게시글 기준입니다.', '공식 게시글 확인 후 방문', 'https://www.gtdc.or.kr/pub/bbsevent/9331.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9331.do'),
    (6, '[관광거점도시] 강릉의 식탁 프로그램 운영 안내', 'LOCAL_EVENT', '강릉', 'TOURIST_SPOT', 'INFO', 0, '2025-05-28', NULL, '강릉오죽한옥마을 내에서 진행되는 미식관광 프로그램입니다.', '공식 게시글 확인 후 참여/신청', 'https://www.gtdc.or.kr/pub/bbsevent/9234.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9234.do'),
    (7, '[시숙 행사] 강릉 바다내음캠핑장 시숙 행사 운영 알림(완료)', 'STAY_EVENT', '강릉', 'ACCOMMODATION', 'INFO', 0, '2025-02-26', NULL, '강릉 바다내음캠핑장 시숙 행사 게시글 기준입니다.', '공식 게시글 확인', 'https://www.gtdc.or.kr/pub/bbsevent/9164.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9164.do'),
    (8, '[시숙 모집 안내] 강릉 희망하우스 시숙 이벤트', 'STAY_EVENT', '강릉', 'ACCOMMODATION', 'INFO', 0, '2026-01-19', NULL, '강릉 희망하우스 시숙 이벤트 게시글 기준입니다.', '공식 게시글 확인 후 참여/신청', 'https://www.gtdc.or.kr/pub/bbsevent/9390.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9390.do'),
    (9, '[2025 대한민국 밤밤페스타] 2025 강릉 밤밤페스타 행사 개최', 'LOCAL_EVENT', '강릉', 'FESTIVAL', 'INFO', 0, '2025-07-14', NULL, '월화거리 일대 야간관광 행사 게시글 기준입니다.', '공식 게시글 확인 후 방문', 'https://www.gtdc.or.kr/pub/bbsevent/9277.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9277.do'),
    (10, '[타 기관 홍보협조] 강릉커피분석공정센터 커피장비 2차 교육 공고(강릉과학산업진흥원)', 'LOCAL_EVENT', '강릉', 'EXPERIENCE', 'INFO', 0, '2025-09-03', NULL, '강릉과학산업진흥원 본관 내 강릉커피분석공정센터 교육 공고입니다.', '공식 게시글 확인 후 신청', 'https://www.gtdc.or.kr/pub/bbsevent/9317.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9317.do'),
    (11, '[설 연휴 3일 무료개방] 강릉에 새롭게 켜진 빛의 공간, ON빛 포레스트 미디어아트관(2. 15~17.)', 'FREE_EVENT', '강릉', 'TOURIST_SPOT', 'FREE', 0, '2026-02-13', NULL, '숲사랑홍보관 기반 미디어아트관 무료개방 게시글 기준입니다.', '공식 게시글 확인 후 방문', 'https://www.gtdc.or.kr/pub/bbsevent/9405.do', 'REFERENCE', '강릉관광개발공사 행사안내', 'https://www.gtdc.or.kr/pub/bbsevent/9405.do');

INSERT INTO place_benefits (place_id, benefit_id)
VALUES
    (1, 1),
    (2, 2),
    (2, 3),
    (3, 4),
    (4, 4),
    (3, 5),
    (3, 6),
    (5, 7),
    (6, 8),
    (7, 9),
    (8, 10),
    (9, 11);
