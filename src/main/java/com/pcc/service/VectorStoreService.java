package com.pcc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class VectorStoreService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public int processAndStoreDocument(String content, String filename) {
        try {
            log.info("Processing document: {}", filename);
            
            // Create chunks of 200 characters
            List<String> chunks = chunkText(content, 200);
            log.info("Created {} chunks from file: {}", chunks.size(), filename);
            
            // Convert chunks to Document objects
            List<Document> documents = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                String chunkContent = chunks.get(i);
                
                // Create metadata for each chunk
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("filename", filename);
                metadata.put("chunk_index", i);
                metadata.put("total_chunks", chunks.size());
                metadata.put("upload_time", LocalDateTime.now().toString());
                metadata.put("content_length", chunkContent.length());
                
                // Create document with unique UUID
                String documentId = UUID.randomUUID().toString();
                Document document = new Document(documentId, chunkContent, metadata);
                documents.add(document);
            }
            
            // Store documents in vector database
            vectorStore.add(documents);

            
            log.info("Successfully stored {} chunks for file: {}", chunks.size(), filename);
            return chunks.size();
            
        } catch (Exception e) {
            log.error("Error processing document: {}", filename, e);
            throw new RuntimeException("Failed to process document: " + e.getMessage(), e);
        }
    }

    public List<String> chunkText(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        
        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }
        
        String cleanText = text.trim();
        int textLength = cleanText.length();
        
        for (int i = 0; i < textLength; i += chunkSize) {
            int endIndex = Math.min(i + chunkSize, textLength);
            String chunk = cleanText.substring(i, endIndex);
            
            // Avoid breaking words if possible
            if (endIndex < textLength && !Character.isWhitespace(cleanText.charAt(endIndex))) {
                int lastSpace = chunk.lastIndexOf(' ');
                if (lastSpace > chunkSize * 0.8) { // Only if we don't lose too much content
                    chunk = chunk.substring(0, lastSpace);
                    i = i + lastSpace; // Adjust the next starting point
                }
            }
            
            chunks.add(chunk.trim());
        }
        
        return chunks;
    }


    public void clearKnowledgeBase() {
        try {
            // Truncate the vector_store table directly using SQL
            jdbcTemplate.execute("TRUNCATE TABLE vector_store");
            log.info("Vector store table truncated successfully");
        } catch (Exception e) {
            log.error("Error truncating vector store table", e);
            throw new RuntimeException("Failed to clear vector store: " + e.getMessage(), e);
        }
    }

    public QuestionAnswerAdvisor getVectorStore() {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .build();
    }

    // Use this if you want to search the vector store first to narrow results further
    public QuestionAnswerAdvisor getVectorStore(SearchRequest searchRequest) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build();
    }


}