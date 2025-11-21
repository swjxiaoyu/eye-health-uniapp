package com.eyehealth.goods.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户收藏实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_favorites")
public class UserFavorite extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Long goodsId;

    /**
     * 类型 1-商品 2-其他
     */
    private Integer type;
}







