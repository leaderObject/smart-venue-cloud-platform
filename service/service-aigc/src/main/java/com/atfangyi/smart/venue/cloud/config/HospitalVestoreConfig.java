package com.atfangyi.smart.venue.cloud.config;

import com.atfangyi.smart.venue.cloud.load.HospitallDocumentLoader;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * @Author fang yi
 * @Description // TODO
 * @Date 2026/1/8 16:05
 * @Version 1.0
 */
@SuppressWarnings({"all"})
@SpringBootConfiguration
@Slf4j
public class HospitalVestoreConfig {

    @Resource
    private HospitallDocumentLoader hospitallDocumentLoader;


    @Bean
    @Primary
    public VectorStore hospitalVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        simpleVectorStore.add(hospitallDocumentLoader.getDocuments());
        return simpleVectorStore;

    }

}
