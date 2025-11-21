package com.eyehealth.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {
    private String image_id;
    private Map<String, List<List<Double>>> keypoints;
    private Map<String, String> masks;
    private Map<String, Double> metrics;
    private List<Recommendation> recommendations;
    private List<String> warnings;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendation {
        private String code;
        private Double score;
        private String text;
    }
}


