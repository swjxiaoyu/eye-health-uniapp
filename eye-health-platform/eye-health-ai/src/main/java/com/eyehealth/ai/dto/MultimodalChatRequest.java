package com.eyehealth.ai.dto;

import lombok.Data;

import java.util.List;

@Data
public class MultimodalChatRequest {
    private Long userId;
    private String message;
    private String imageUrl; // optional single image
    private String audioBase64; // optional
    private List<FileItem> files; // optional uploaded files

    @Data
    public static class FileItem {
        private String url;
        private String name;
        private String type; // image/pdf/docx... optional hint
    }
}



