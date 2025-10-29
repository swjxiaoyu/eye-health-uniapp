package com.eyehealth.order.service;

public interface OrderDelayCancelService {

    public void init();

    public void addOrderToCancelQueue(Long orderId, int delayMinutes);

    /**
     * 移除订单的取消任务（在支付成功后调用）
     * @param orderId 订单ID
     */
    public void removeOrderFromCancelQueue(Long orderId);

}
