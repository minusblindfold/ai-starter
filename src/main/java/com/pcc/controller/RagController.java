package com.pcc.controller;

import com.pcc.constants.NavigationConstants;
import com.pcc.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class RagController {

    private final VectorStoreService vectorStoreService;

    @GetMapping("/rag")
    public String ragPage() {
        return NavigationConstants.RAG_VIEW;
    }

    @PostMapping("/api/rag/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate file
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "File is empty");
                return ResponseEntity.badRequest().body(response);
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".txt")) {
                response.put("success", false);
                response.put("message", "Only .txt files are supported");
                return ResponseEntity.badRequest().body(response);
            }

            // Check file size (10MB limit)
            long maxSize = 10 * 1024 * 1024; // 10MB in bytes
            if (file.getSize() > maxSize) {
                response.put("success", false);
                response.put("message", "File size exceeds 10MB limit");
                return ResponseEntity.badRequest().body(response);
            }

            log.info("Processing file upload: {}", originalFilename);

            // Process the file
            String content = new String(file.getBytes());
            int chunksProcessed = vectorStoreService.processAndStoreDocument(content, originalFilename);

            response.put("success", true);
            response.put("message", "File processed successfully");
            response.put("filename", originalFilename);
            response.put("chunksProcessed", chunksProcessed);
            response.put("fileSize", file.getSize());

            log.info("Successfully processed file: {} with {} chunks", originalFilename, chunksProcessed);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing file upload", e);
            response.put("success", false);
            response.put("message", "Failed to process file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @DeleteMapping("/api/rag/clear")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearKnowledgeBase() {
        vectorStoreService.clearKnowledgeBase();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Knowledge base cleared successfully");
        return ResponseEntity.ok(response);
    }
}