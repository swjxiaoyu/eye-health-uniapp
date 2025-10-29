package com.eyehealth.order.service.impl;

import com.eyehealth.order.entity.Order;
import com.eyehealth.order.mapper.OrderMapper;
import com.eyehealth.order.service.OrderDelayCancelService;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class OrderDelayCancelServiceImpl implements OrderDelayCancelService {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private OrderMapper orderMapper;

    // Redis延时队列队列
    private RDelayedQueue<String> delayedQueue;

    // Redis阻塞队列队列
    private RBlockingQueue<String> blockingQueue;

    /**
     * 初始化延时队列
     */
    @PostConstruct
    @Override
    public void init() {
        //创建阻塞队列
        blockingQueue = redissonClient.getBlockingDeque("order:cancel:queue");
        //创建延时队列
        delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
        //启动延时队列
        startConsumer();

    }

    private void startConsumer() {
        new Thread(() -> {

            while (true) {

                try {
                    // 阻塞队列阻塞获取数据
                    String orderIdStr = blockingQueue.take();
                    if (orderIdStr != null) {
                        Long orderId = Long.parseLong(orderIdStr);
                        cancelOrder(orderId);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }


        }, "order-delay-cancel-consumer").start();

        System.out.println("订单延时取消消费者已启动");
    }

    private void cancelOrder(Long orderId) {
        try {
            //1.查询订单
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                System.out.println("订单不存在");
                return;
            }
            //2.判断订单状态
            if (order.getStatus() != 1) {
                System.out.println("订单状态不允许取消 - 订单ID: " + orderId +
                        ", 当前状态: " + order.getStatus());
                return;
            }
            //3.取消订单
            order.setStatus(5);
            order.setCancelTime(LocalDateTime.now());
            order.setCancelReason("系统自动取消：30分钟内未完成支付！");
            orderMapper.updateById(order);
            System.out.println("订单取消成功 - 订单ID: " + orderId);
        } catch (Exception e) {
            System.out.println("订单取消失败 - 订单ID: " + orderId);
            return;
        }
    }

    /**
     * 添加订单到延时取消队列
     *
     * @param orderId      订单ID
     * @param delayMinutes 延时取消时间（分钟）
     */
    @Override
    public void addOrderToCancelQueue(Long orderId, int delayMinutes) {
        try {
            //1.添加订单到延时队列
            // delayMinutes分钟后，订单ID会被推送到blockingQueue中
            delayedQueue.offer(String.valueOf(orderId), delayMinutes, TimeUnit.MINUTES);
            System.out.println("订单添加到延时取消队列成功 - 订单ID: " + orderId);
        } catch (Exception e) {
            System.out.println("订单添加到延时取消队列失败 - 订单ID: " + orderId);
            e.printStackTrace();
        }
    }

    @Override
    public void removeOrderFromCancelQueue(Long orderId) {
        try {
            //1.从延时队列中移除订单
            delayedQueue.remove(String.valueOf(orderId));
            System.out.println("订单从延时取消队列中移除成功 - 订单ID: " + orderId);
        } catch (Exception e) {
            System.out.println("订单从延时取消队列中移除失败 - 订单ID: " + orderId);
            e.printStackTrace();
        }
    }
}

