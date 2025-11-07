package com.eyehealth.ai.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 语音识别服务接口
 */
public interface VoiceRecognitionService {
    
    /**
     * 语音识别（通过音频文件）
     * @param audioFile 音频文件
     * @return 识别出的文字内容
     */
    String recognize(MultipartFile audioFile);
    
    /**
     * 语音识别（通过音频URL）
     * @param audioUrl 音频文件URL
     * @return 识别出的文字内容
     */
    String recognizeByUrl(String audioUrl);
}



