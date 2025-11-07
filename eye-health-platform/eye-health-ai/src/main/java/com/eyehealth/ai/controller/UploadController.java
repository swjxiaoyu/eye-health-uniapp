package com.eyehealth.ai.controller;

import com.eyehealth.ai.service.UploadService;
import com.eyehealth.common.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 通用文件上传（控制器层）
 */
//@RestController
//@RequestMapping("/upload")
//@Slf4j
@RequiredArgsConstructor
public class UploadController {

	private final UploadService uploadService;

	@PostMapping("/file")
	public ResultVO<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file,
	                                                @RequestParam(value = "fileName", required = false) String originalName) {
		return uploadService.uploadFile(file, originalName);
	}

	@PostMapping("/image")
	public ResultVO<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file,
	                                                 @RequestParam(value = "fileName", required = false) String originalName) {
		return uploadService.uploadImage(file, originalName);
	}
}


