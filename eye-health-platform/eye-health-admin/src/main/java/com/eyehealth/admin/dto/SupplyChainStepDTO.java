package com.eyehealth.admin.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 供应链步骤DTO
 */
@Data
public class SupplyChainStepDTO {
    
    /**
     * 产品ID
     */
    @NotBlank(message = "产品ID不能为空")
    private String productId;
    
    /**
     * 步骤名称（如：原料采购、生产制造、质量检测、包装入库、发货配送）
     */
    @NotBlank(message = "步骤名称不能为空")
    private String stepName;
    
    /**
     * 位置
     */
    @NotBlank(message = "位置不能为空")
    private String location;
    
    /**
     * 操作员
     */
    @NotBlank(message = "操作员不能为空")
    private String operator;
    
    /**
     * 备注信息
     */
    private String notes;
    
    /**
     * 钱包地址（用于发送交易）
     */
    @NotBlank(message = "钱包地址不能为空")
    private String walletAddress;
}

