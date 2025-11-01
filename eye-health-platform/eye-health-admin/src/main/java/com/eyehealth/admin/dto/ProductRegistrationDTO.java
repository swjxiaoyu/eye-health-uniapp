package com.eyehealth.admin.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * 产品注册DTO
 * 用于产品注册到区块链
 */
@Data
public class ProductRegistrationDTO {
    
    /**
     * 产品ID（唯一标识）
     */
    @NotBlank(message = "产品ID不能为空")
    private String productId;
    
    /**
     * 产品名称
     */
    @NotBlank(message = "产品名称不能为空")
    private String productName;
    
    /**
     * 制造商
     */
    @NotBlank(message = "制造商不能为空")
    private String manufacturer;
    
    /**
     * 批次号
     */
    @NotBlank(message = "批次号不能为空")
    private String batchNumber;
    
    /**
     * 生产日期
     */
    @NotNull(message = "生产日期不能为空")
    private LocalDate productionDate;
    
    /**
     * 过期日期
     */
    @NotNull(message = "过期日期不能为空")
    private LocalDate expiryDate;
    
    /**
     * 钱包地址（用于注册产品）
     */
    @NotBlank(message = "钱包地址不能为空")
    private String walletAddress;
}

