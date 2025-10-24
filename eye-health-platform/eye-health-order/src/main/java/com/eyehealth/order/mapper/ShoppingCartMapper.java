package com.eyehealth.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.order.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface ShoppingCartMapper extends BaseMapper<ShoppingCart> {
    
}

