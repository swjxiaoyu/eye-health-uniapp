package com.eyehealth.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.ai.entity.EyeHealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 眼健康记录Mapper接口
 */
@Mapper
public interface EyeHealthRecordMapper extends BaseMapper<EyeHealthRecord> {
    
    /**
     * 查询用户最近的眼健康记录
     */
    List<EyeHealthRecord> selectRecentRecords(@Param("userId") Long userId, 
                                             @Param("startTime") LocalDateTime startTime);
    
    /**
     * 查询用户指定类型的记录
     */
    List<EyeHealthRecord> selectRecordsByType(@Param("userId") Long userId, 
                                             @Param("recordType") String recordType,
                                             @Param("startTime") LocalDateTime startTime);
}
