package com.eyehealth.upload.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.upload.util.MinioUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/upload")
public class UploadController {
    
    @Autowired
    private MinioUtil minioUtil;
    
    /**
     * 上传图片
     */
    @PostMapping("/image")
    public ResultVO<String> uploadImage(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "folder", defaultValue = "images") String folder) {
        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                return ResultVO.error("文件不能为空");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (!isImage(contentType)) {
                return ResultVO.error("只能上传图片文件");
            }
            
            // 验证文件大小 (5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResultVO.error("文件大小不能超过5MB");
            }
            
            // 上传文件
            String url = minioUtil.uploadFile(file, folder);
            
            return ResultVO.success("上传成功", url);
            
        } catch (Exception e) {
            System.err.println("图片上传失败: " + e.getMessage());
            return ResultVO.error("图片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量上传图片
     */
    @PostMapping("/images")
    public ResultVO<java.util.List<String>> uploadImages(@RequestParam("files") MultipartFile[] files,
                                                         @RequestParam(value = "folder", defaultValue = "images") String folder) {
        try {
            java.util.List<String> urls = new java.util.ArrayList<>();
            
            for (MultipartFile file : files) {
                if (!file.isEmpty() && isImage(file.getContentType())) {
                    String url = minioUtil.uploadFile(file, folder);
                    urls.add(url);
                }
            }
            
            return ResultVO.success("上传成功", urls);
            
        } catch (Exception e) {
            System.err.println("批量上传图片失败: " + e.getMessage());
            return ResultVO.error("批量上传图片失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传文件（通用接口，支持图片和文档）
     */
    @PostMapping("/file")
    public ResultVO<String> uploadFile(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "folder", defaultValue = "files") String folder) {
        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                return ResultVO.error("文件不能为空");
            }
            
            // 验证文件大小 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResultVO.error("文件大小不能超过10MB");
            }
            
            // 上传文件
            String url = minioUtil.uploadFile(file, folder);
            
            return ResultVO.success("上传成功", url);
            
        } catch (Exception e) {
            System.err.println("文件上传失败: " + e.getMessage());
            return ResultVO.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除图片
     */
    @DeleteMapping("/image")
    public ResultVO<Void> deleteImage(@RequestParam("url") String url) {
        try {
            minioUtil.deleteFile(url);
            return ResultVO.success("删除成功");
        } catch (Exception e) {
            System.err.println("删除图片失败: " + e.getMessage());
            return ResultVO.error("删除图片失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/file")
    public ResultVO<Void> deleteFile(@RequestParam("url") String url) {
        try {
            minioUtil.deleteFile(url);
            return ResultVO.success("删除成功");
        } catch (Exception e) {
            System.err.println("删除文件失败: " + e.getMessage());
            return ResultVO.error("删除文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 判断是否为图片
     */
    private boolean isImage(String contentType) {
        return contentType != null && contentType.startsWith("image/");
    }
}

