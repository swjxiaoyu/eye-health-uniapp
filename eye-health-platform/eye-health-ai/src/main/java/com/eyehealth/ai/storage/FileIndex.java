package com.eyehealth.ai.storage;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FileIndex {
	private final Map<String, String> idToUrl = new ConcurrentHashMap<>();

	public void put(String fileId, String url) {
		if (fileId == null || url == null) return;
		idToUrl.put(fileId, url);
	}

	public String resolve(String fileId) {
		if (fileId == null) return null;
		return idToUrl.get(fileId);
	}

	public List<String> resolveAll(List<String> fileIds) {
		if (fileIds == null || fileIds.isEmpty()) return Collections.emptyList();
		List<String> urls = new ArrayList<>();
		for (String id : fileIds) {
			String url = resolve(id);
			if (url != null) urls.add(url);
		}
		return urls;
	}
}



