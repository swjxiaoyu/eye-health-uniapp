package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.health.entity.BlockchainHealthRecord;
import com.eyehealth.health.mapper.BlockchainHealthRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/health/archives")
public class AdminHealthRecordController {

    @Autowired
    private BlockchainHealthRecordMapper recordMapper;

    @GetMapping
	public ResultVO<Map<String, Object>> list(@RequestParam(required = false) String type,
												@RequestParam(required = false) String keyword,
												@RequestParam(defaultValue = "1") Integer page,
												@RequestParam(defaultValue = "10") Integer size) {
		if (page == null || page < 1) {
			page = 1;
		}
		if (size == null || size < 1) {
			size = 10;
		}
		int offset = (page - 1) * size;

		int total = recordMapper.count(type, keyword);
		List<BlockchainHealthRecord> records = recordMapper.selectList(type, keyword, offset, size);

		Map<String, Object> data = new HashMap<>();
		data.put("records", records);
		data.put("total", total);
		return ResultVO.success(data);
	}

	@GetMapping("/{id}")
	public ResultVO<BlockchainHealthRecord> detail(@PathVariable Long id) {
		return ResultVO.success(recordMapper.selectById(id));
	}

	@DeleteMapping("/{id}")
	public ResultVO<Void> delete(@PathVariable Long id) {
		recordMapper.deleteById(id);
		return ResultVO.success("删除成功");
	}
}


