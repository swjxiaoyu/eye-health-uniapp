package com.eyehealth.ai.service;

import com.eyehealth.common.vo.ResultVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 上传服务（业务层）
 */
public interface UploadService {

    /**
     * 通用文件上传（支持常见文档、图片、音视频类型）
     */
    ResultVO<Map<String, Object>> uploadFile(MultipartFile file, String originalName);

    /**
     * 图片上传（仅图片白名单）
     */
    ResultVO<Map<String, Object>> uploadImage(MultipartFile file, String originalName);
}



