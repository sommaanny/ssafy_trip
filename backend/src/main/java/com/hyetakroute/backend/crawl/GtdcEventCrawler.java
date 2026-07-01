package com.hyetakroute.backend.crawl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Component
class GtdcEventCrawler {

    private static final String BASE_URL = "https://www.gtdc.or.kr";
    private static final String LIST_URL = BASE_URL + "/pub/bbsevent.do";
    private static final String USER_AGENT = "hyetakroute-crawler/0.1 (+https://www.gtdc.or.kr)";
    private static final Pattern DETAIL_PATH = Pattern.compile("/pub/bbsevent/\\d+\\.do");
    private static final DateTimeFormatter LIST_DATE_FORMAT = DateTimeFormatter.ofPattern("yy-MM-dd", Locale.KOREA);

    private final ObjectMapper objectMapper;

    GtdcEventCrawler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    List<CrawlCandidate> crawlList(int pages, int limit) throws IOException {
        Map<String, CrawlCandidate> candidates = new LinkedHashMap<>();
        for (int page = 1; page <= pages && candidates.size() < limit; page++) {
            String pageUrl = page == 1 ? LIST_URL : LIST_URL + "?page=" + page;
            Document document = connect(pageUrl);
            for (Element anchor : document.select("td.cell_subject a[href]")) {
                String href = anchor.attr("href");
                if (!DETAIL_PATH.matcher(href).matches()) {
                    continue;
                }
                String sourceUrl = URI.create(BASE_URL).resolve(href).toString();
                String title = anchor.ownText().trim();
                LocalDate publishedAt = parsePublishedAt(anchor.selectFirst(".cell_info span"));
                candidates.putIfAbsent(sourceUrl, new CrawlCandidate(sourceUrl, title, publishedAt));
                if (candidates.size() >= limit) {
                    break;
                }
            }
        }
        return new ArrayList<>(candidates.values());
    }

    RawBenefitDocument crawlDetail(Long crawlRunId, Long crawlSourceId, CrawlCandidate candidate) throws IOException {
        Document document = connect(candidate.sourceUrl());
        String title = textOrDefault(document.selectFirst(".bbsTitleArea .subject"), candidate.title());
        Element content = selectContent(document);
        String rawHtml = content.html();
        String rawText = normalizeText(content.text());
        String imageUrlsJson = imageUrlsJson(content);
        boolean imageOcrRequired = rawText.length() < 200 && !content.select("img[src]").isEmpty();
        String contentHash = sha256(candidate.sourceUrl() + "\n" + title + "\n" + rawText + "\n" + rawHtml + "\n" + imageUrlsJson);

        return new RawBenefitDocument(
                crawlRunId,
                crawlSourceId,
                candidate.sourceUrl(),
                title,
                rawText,
                rawHtml,
                imageUrlsJson,
                imageOcrRequired,
                candidate.publishedAt(),
                contentHash
        );
    }

    private Document connect(String url) throws IOException {
        return Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .timeout(10_000)
                .get();
    }

    private Element selectContent(Document document) {
        Element content = document.selectFirst(".bbsContentArea .ck-content");
        if (content != null) {
            return content;
        }
        content = document.selectFirst(".bbsContentArea");
        if (content != null) {
            return content;
        }
        return document.body();
    }

    private LocalDate parsePublishedAt(Element element) {
        if (element == null) {
            return null;
        }
        String text = element.text().trim();
        if (text.length() < 8) {
            return null;
        }
        try {
            return LocalDate.parse(text.substring(0, 8), LIST_DATE_FORMAT);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private String imageUrlsJson(Element content) {
        Elements images = content.select("img[src]");
        List<Map<String, String>> imageUrls = new ArrayList<>();
        for (Element image : images) {
            String src = image.absUrl("src");
            if (src == null || src.isBlank()) {
                src = URI.create(BASE_URL).resolve(image.attr("src")).toString();
            }
            imageUrls.add(Map.of(
                    "url", src,
                    "alt", image.attr("alt")
            ));
        }
        try {
            return objectMapper.writeValueAsString(imageUrls);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("이미지 URL JSON 직렬화에 실패했습니다.", e);
        }
    }

    private String textOrDefault(Element element, String defaultValue) {
        if (element == null || element.text().isBlank()) {
            return defaultValue;
        }
        return normalizeText(element.text());
    }

    private String normalizeText(String text) {
        return text.replace('\u00a0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 해시를 계산할 수 없습니다.", e);
        }
    }
}
