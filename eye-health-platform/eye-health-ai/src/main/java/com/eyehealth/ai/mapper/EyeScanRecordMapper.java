package com.eyehealth.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.ai.entity.EyeScanRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 眼睛扫描记录Mapper接口
 */
@Mapper
public interface EyeScanRecordMapper extends BaseMapper<EyeScanRecord> {
}

