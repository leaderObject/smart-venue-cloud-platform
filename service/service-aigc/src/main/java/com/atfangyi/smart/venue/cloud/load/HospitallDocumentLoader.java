package com.atfangyi.smart.venue.cloud.load;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * @Author fang yi
 * @Description // TODO
 * @Date 2026/1/8 16:05
 * @Version 1.0
 */
@SuppressWarnings({"all"})
@Component
@Slf4j
@AllArgsConstructor
public class HospitallDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    /**
     * 目前放到本地上
     *
     * @return
     */
    @SneakyThrows
    public ArrayList<Document> getDocuments() {
        ArrayList<Document> documents = new ArrayList<>();
        Resource[] resources = resourcePatternResolver.getResources("classpath:documents/*.md");
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            MarkdownDocumentReaderConfig markdownDocumentReaderConfig = MarkdownDocumentReaderConfig.builder().withHorizontalRuleCreateDocument(true).withIncludeCodeBlock(false).withIncludeBlockquote(false).withAdditionalMetadata("filename", filename).build();
            documents.addAll(new MarkdownDocumentReader(resource, markdownDocumentReaderConfig).get());
        }
        return documents;
    }

}
