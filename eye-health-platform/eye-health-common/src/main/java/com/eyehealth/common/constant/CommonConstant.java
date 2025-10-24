package com.eyehealth.common.constant;

/**
 * 公共常量
 */
public class CommonConstant {
    
    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;
    
    /**
     * 失败状态码
     */
    public static final Integer ERROR_CODE = 500;
    
    /**
     * 未授权状态码
     */
    public static final Integer UNAUTHORIZED_CODE = 401;
    
    /**
     * 禁止访问状态码
     */
    public static final Integer FORBIDDEN_CODE = 403;
    
    /**
     * 资源不存在状态码
     */
    public static final Integer NOT_FOUND_CODE = 404;
    
    /**
     * 默认分页大小
     */
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    
    /**
     * 最大分页大小
     */
    public static final Integer MAX_PAGE_SIZE = 100;
    
    /**
     * JWT Token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";
    
    /**
     * JWT Token Header名称
     */
    public static final String TOKEN_HEADER = "Authorization";
    
    /**
     * 用户状态 - 正常
     */
    public static final Integer USER_STATUS_NORMAL = 1;
    
    /**
     * 用户状态 - 禁用
     */
    public static final Integer USER_STATUS_DISABLED = 0;
    
    /**
     * 订单状态 - 待支付
     */
    public static final Integer ORDER_STATUS_PENDING = 1;
    
    /**
     * 订单状态 - 已支付
     */
    public static final Integer ORDER_STATUS_PAID = 2;
    
    /**
     * 订单状态 - 已发货
     */
    public static final Integer ORDER_STATUS_SHIPPED = 3;
    
    /**
     * 订单状态 - 已完成
     */
    public static final Integer ORDER_STATUS_COMPLETED = 4;
    
    /**
     * 订单状态 - 已取消
     */
    public static final Integer ORDER_STATUS_CANCELLED = 5;
    
    /**
     * 商品状态 - 上架
     */
    public static final Integer GOODS_STATUS_ON_SALE = 1;
    
    /**
     * 商品状态 - 下架
     */
    public static final Integer GOODS_STATUS_OFF_SALE = 0;
    
    /**
     * 分类状态 - 启用
     */
    public static final Integer CATEGORY_STATUS_ENABLED = 1;
    
    /**
     * 分类状态 - 禁用
     */
    public static final Integer CATEGORY_STATUS_DISABLED = 0;
}

