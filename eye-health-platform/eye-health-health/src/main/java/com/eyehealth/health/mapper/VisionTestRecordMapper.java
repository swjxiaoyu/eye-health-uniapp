package com.eyehealth.health.mapper;

import com.eyehealth.health.entity.VisionTestRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 视力检测记录Mapper接口
 */
@Mapper
public interface VisionTestRecordMapper {
    
    /**
     * 根据用户ID查询视力检测记录
     */
    List<VisionTestRecord> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据健康档案ID查询视力检测记录
     */
    List<VisionTestRecord> selectByProfileId(@Param("profileId") Long profileId);
    
    /**
     * 插入视力检测记录
     */
    int insert(VisionTestRecord record);
    
    /**
     * 根据ID更新视力检测记录
     */
    int updateById(VisionTestRecord record);
    
    /**
     * 根据ID删除视力检测记录
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID统计视力检测记录数量
     */
    int countByUserId(@Param("userId") Long userId);
}
