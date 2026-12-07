package com.nhyz.xsg.service.business;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** 统一敏感内容扫描服务。 扫描结果仅用于风险标记和人工复核，不负责审核或发布决策。 */
@Service
public class SensitiveContentService {

    /** 内置敏感词列表，按列表顺序返回命中词且每个词只返回一次。 */
    private static final List<String> SENSITIVE_WORDS =
            List.of("赌博", "彩票", "代购", "博彩", "刷单", "贷款", "传销", "色情", "暴力", "办证");

    /** 扫描一个或多个文本片段，空片段会被忽略。 */
    public ScanResult scan(String... texts) {
        String content =
                texts == null
                        ? ""
                        : Arrays.stream(texts)
                                .filter(Objects::nonNull)
                                .collect(Collectors.joining("\n"));
        List<String> hitWords = SENSITIVE_WORDS.stream().filter(content::contains).toList();
        return new ScanResult(!hitWords.isEmpty(), hitWords);
    }

    /**
     * @param hit 是否命中敏感词
     * @param hitWords 命中词列表，未命中时为空列表
     */
    public record ScanResult(boolean hit, List<String> hitWords) {
        public ScanResult {
            hitWords = List.copyOf(hitWords);
        }
    }
}
