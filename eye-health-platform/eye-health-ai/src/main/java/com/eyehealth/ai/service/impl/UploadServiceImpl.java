package com.eyehealth.ai.service.impl;

import com.eyehealth.ai.service.UploadService;
import com.eyehealth.ai.storage.FileIndex;
import com.eyehealth.ai.storage.FileStorage;
import com.eyehealth.common.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {
	private final FileStorage fileStorage;
	private final FileIndex fileIndex;

	@Override
	public ResultVO<Map<String, Object>> uploadFile(MultipartFile file, String originalName) {
		try {
			String filename = StringUtils.hasText(originalName) ? originalName : file.getOriginalFilename();
			String url = fileStorage.saveAndGetUrl(file, filename);
			String fileId = extractStoredNameFromUrl(url);
			fileIndex.put(fileId, url);

			Map<String, Object> data = new HashMap<>();
			data.put("fileId", fileId);
			data.put("url", url);
			data.put("filename", filename);
			data.put("size", file.getSize());
			data.put("contentType", file.getContentType());
			return ResultVO.success(data);
		} catch (Exception e) {
			return ResultVO.error("上传失败: " + e.getMessage());
		}
	}

	@Override
	public ResultVO<Map<String, Object>> uploadImage(MultipartFile file, String originalName) {
		try {
			String contentType = file.getContentType();
			if (contentType == null || !contentType.startsWith("image/")) {
				return ResultVO.error("仅支持图片上传");
			}
			return uploadFile(file, originalName);
		} catch (Exception e) {
			return ResultVO.error("上传失败: " + e.getMessage());
		}
	}

	private String extractStoredNameFromUrl(String url) {
		try {
			URI u = URI.create(url);
			String path = u.getPath();
			int idx = path.lastIndexOf('/');
			return idx >= 0 ? path.substring(idx + 1) : path;
		} catch (Exception e) {
			// 回退：简单截取
			int idx = url.lastIndexOf('/');
			return idx >= 0 ? url.substring(idx + 1) : url;
		}
	}
}



