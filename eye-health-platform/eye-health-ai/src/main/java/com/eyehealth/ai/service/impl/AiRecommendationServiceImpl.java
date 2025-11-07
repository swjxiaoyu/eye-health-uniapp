package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.AiRecommendation;
import com.eyehealth.ai.mapper.AiRecommendationMapper;
import com.eyehealth.ai.service.AiRecommendationService;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AI推荐服务实现类
 */
@Service
@Slf4j
public class AiRecommendationServiceImpl extends ServiceImpl<AiRecommendationMapper, AiRecommendation> implements AiRecommendationService {

    @Autowired
    private GoodsService goodsService;

    @Override
    public List<AiRecommendation> generateProductRecommendations(Long userId) {
        try {
            log.info("生成个性化产品推荐，用户ID: {}", userId);
            
            // ===== 读取优先策略：优先返回24小时内的推荐 =====
            List<AiRecommendation> recentRecommendations = baseMapper.selectRecentRecommendations(
                    userId, AiRecommendation.TYPE_PRODUCT, 24);
            
            if (recentRecommendations != null && !recentRecommendations.isEmpty() && recentRecommendations.size() >= 3) {
                log.info("返回最近的推荐记录，用户ID: {}, 数量: {}", userId, recentRecommendations.size());
                // 按推荐分数排序
                recentRecommendations.sort((a, b) -> b.getScore().compareTo(a.getScore()));
                return recentRecommendations;
            }
            
            // ===== 如果最近的推荐不足，生成新的推荐 =====
            log.info("最近的推荐不足，生成新的推荐，用户ID: {}", userId);
            List<AiRecommendation> recommendations = new ArrayList<>();
            
            // 获取推荐商品列表
            log.info("开始调用 goodsService.getRecommendGoods...");
            List<GoodsVO> recommendGoods = goodsService.getRecommendGoods(5);
            log.info("获取到推荐商品数量: {}", recommendGoods != null ? recommendGoods.size() : 0);

            if (recommendGoods != null && !recommendGoods.isEmpty()) {
                // 获取当天的开始和结束时间（用于去重）
                LocalDate today = LocalDate.now();
                LocalDateTime dateStart = today.atStartOfDay();
                LocalDateTime dateEnd = today.atTime(LocalTime.MAX);
                
                // 根据用户特征进行智能推荐
                for (GoodsVO goods : recommendGoods) {
                    if (goods == null || goods.getName() == null) {
                        continue; // 跳过空数据
                    }
                    
                    // ===== 去重检查：检查今天是否已推荐过该商品 =====
                    AiRecommendation existing = baseMapper.selectExistingRecommendation(
                            userId, goods.getId(), AiRecommendation.TYPE_PRODUCT, dateStart, dateEnd);
                    
                    if (existing != null) {
                        log.debug("今天已推荐过该商品，跳过。用户ID: {}, 商品ID: {}", userId, goods.getId());
                        // 如果已存在，更新推荐分数和理由（可能因为用户行为变化）
                        existing.setScore(generateSmartRecommendScore(goods, userId));
                        existing.setReason(generateSmartRecommendReason(goods, userId));
                        existing.setGoodsPrice(goods.getPrice()); // 更新价格
                        existing.setGoodsImage(goods.getImage()); // 更新图片
                        updateById(existing);
                        recommendations.add(existing);
                        continue;
                    }
                    
                    // ===== 创建新推荐 =====
                    AiRecommendation recommendation = new AiRecommendation();
                    recommendation.setUserId(userId);
                    recommendation.setRecommendationType(AiRecommendation.TYPE_PRODUCT);
                    recommendation.setContent("推荐使用" + goods.getName() + "，有效保护眼部健康");
                    recommendation.setGoodsId(goods.getId());
                    recommendation.setGoodsName(goods.getName());
                    recommendation.setGoodsPrice(goods.getPrice());
                    recommendation.setGoodsImage(goods.getImage());
                    recommendation.setReason(generateSmartRecommendReason(goods, userId));
                    recommendation.setScore(generateSmartRecommendScore(goods, userId));
                    recommendation.setIsViewed(false);
                    recommendation.setIsAdopted(false);
                    
                    recommendations.add(recommendation);
                }
                
                // 按推荐分数排序
                recommendations.sort((a, b) -> b.getScore().compareTo(a.getScore()));
                
                // ===== 去重保存：只保存新创建的推荐 =====
                List<AiRecommendation> newRecommendations = new ArrayList<>();
                for (AiRecommendation rec : recommendations) {
                    if (rec.getId() == null) {
                        // 只有新创建的记录才需要保存
                        newRecommendations.add(rec);
                    }
                }
                
                if (!newRecommendations.isEmpty()) {
                    saveBatch(newRecommendations);
                    log.info("保存了 {} 条新推荐记录", newRecommendations.size());
                }
            }
            
            log.info("产品推荐生成完成，用户ID: {}, 推荐数量: {}", userId, recommendations.size());
            return recommendations;
            
        } catch (Exception e) {
            log.error("生成产品推荐失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<AiRecommendation> generateEyeCareAdvice(Long userId) {
        try {
            log.info("生成护眼建议，用户ID: {}", userId);
            
            // TODO: 实现护眼建议生成
            List<AiRecommendation> recommendations = new ArrayList<>();
            
            AiRecommendation recommendation = new AiRecommendation();
            recommendation.setUserId(userId);
            recommendation.setRecommendationType(AiRecommendation.TYPE_ADVICE);
            recommendation.setContent("建议每30分钟休息5分钟，进行眼部放松");
            recommendation.setReason("基于您的用眼时长分析");
            recommendation.setScore(9);
            recommendation.setIsViewed(false);
            recommendation.setIsAdopted(false);
            
            recommendations.add(recommendation);
            saveBatch(recommendations);
            
            return recommendations;
            
        } catch (Exception e) {
            log.error("生成护眼建议失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<AiRecommendation> generateExerciseRecommendations(Long userId) {
        try {
            log.info("生成护眼操推荐，用户ID: {}", userId);
            
            // TODO: 实现护眼操推荐
            List<AiRecommendation> recommendations = new ArrayList<>();
            
            AiRecommendation recommendation = new AiRecommendation();
            recommendation.setUserId(userId);
            recommendation.setRecommendationType(AiRecommendation.TYPE_EXERCISE);
            recommendation.setContent("推荐进行眼球转动操，每天3次，每次5分钟");
            recommendation.setReason("有助于缓解眼疲劳，改善血液循环");
            recommendation.setScore(8);
            recommendation.setIsViewed(false);
            recommendation.setIsAdopted(false);
            
            recommendations.add(recommendation);
            saveBatch(recommendations);
            
            return recommendations;
            
        } catch (Exception e) {
            log.error("生成护眼操推荐失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<AiRecommendation> generateDietRecommendations(Long userId) {
        try {
            log.info("生成饮食建议，用户ID: {}", userId);
            
            // TODO: 实现饮食建议生成
            List<AiRecommendation> recommendations = new ArrayList<>();
            
            AiRecommendation recommendation = new AiRecommendation();
            recommendation.setUserId(userId);
            recommendation.setRecommendationType(AiRecommendation.TYPE_DIET);
            recommendation.setContent("建议多食用富含维生素A的食物，如胡萝卜、菠菜等");
            recommendation.setReason("维生素A对眼部健康有益");
            recommendation.setScore(7);
            recommendation.setIsViewed(false);
            recommendation.setIsAdopted(false);
            
            recommendations.add(recommendation);
            saveBatch(recommendations);
            
            return recommendations;
            
        } catch (Exception e) {
            log.error("生成饮食建议失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<AiRecommendation> getUserRecommendations(Long userId, String recommendationType) {
        try {
            log.info("获取用户推荐历史，用户ID: {}, 推荐类型: {}", userId, recommendationType);
            
            // 调用Mapper查询用户推荐历史
            return baseMapper.selectUserRecommendations(userId, recommendationType);
            
        } catch (Exception e) {
            log.error("获取用户推荐失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public void markAsViewed(Long recommendationId) {
        try {
            log.info("标记推荐为已查看，推荐ID: {}", recommendationId);
            
            AiRecommendation recommendation = getById(recommendationId);
            if (recommendation != null) {
                recommendation.setIsViewed(true);
                updateById(recommendation);
            }
            
        } catch (Exception e) {
            log.error("标记推荐为已查看失败，推荐ID: {}", recommendationId, e);
        }
    }

    @Override
    public void markAsAdopted(Long recommendationId) {
        try {
            log.info("标记推荐为已采纳，推荐ID: {}", recommendationId);
            
            AiRecommendation recommendation = getById(recommendationId);
            if (recommendation != null) {
                recommendation.setIsAdopted(true);
                updateById(recommendation);
            }
            
        } catch (Exception e) {
            log.error("标记推荐为已采纳失败，推荐ID: {}", recommendationId, e);
        }
    }

    @Override
    public List<AiRecommendation> smartRecommendations(Long userId, String symptoms, Integer fatigueLevel) {
        try {
            log.info("智能推荐，用户ID: {}, 症状: {}, 疲劳等级: {}", userId, symptoms, fatigueLevel);
            
            List<AiRecommendation> recommendations = new ArrayList<>();
            
            // 根据症状和疲劳等级生成智能推荐
            if (fatigueLevel != null && fatigueLevel >= 6) {
                // 高疲劳等级，优先推荐护眼产品
                recommendations.addAll(generateSymptomBasedRecommendations(userId, symptoms, fatigueLevel));
            } else if (fatigueLevel != null && fatigueLevel >= 4) {
                // 中等疲劳等级，推荐护眼操和产品
                recommendations.addAll(generateExerciseRecommendations(userId));
                recommendations.addAll(generateProductRecommendations(userId));
            } else {
                // 低疲劳等级，主要推荐护眼操和饮食建议
                recommendations.addAll(generateExerciseRecommendations(userId));
                recommendations.addAll(generateDietRecommendations(userId));
            }
            
            // 根据症状关键词调整推荐
            if (symptoms != null && !symptoms.trim().isEmpty()) {
                recommendations = adjustRecommendationsBySymptoms(recommendations, symptoms);
            }
            
            return recommendations;
            
        } catch (Exception e) {
            log.error("智能推荐失败，用户ID: {}", userId, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 生成智能推荐理由
     */
    private String generateSmartRecommendReason(GoodsVO goods, Long userId) {
        // 基于商品特征和用户画像生成推荐理由
        String[] baseReasons = {
            "基于您的眼部健康状况，推荐使用此产品",
            "此产品在同类商品中销量领先，用户评价良好",
            "适合您的用眼习惯和需求",
            "性价比高，值得推荐",
            "专业护眼产品，安全有效"
        };
        
        // 根据商品名称生成特定理由
        String goodsName = goods.getName().toLowerCase();
        if (goodsName.contains("叶黄素")) {
            return "叶黄素是视网膜的重要营养素，能有效保护视力";
        } else if (goodsName.contains("护目镜") || goodsName.contains("蓝光")) {
            return "蓝光护目镜能有效过滤有害蓝光，保护眼睛";
        } else if (goodsName.contains("按摩") || goodsName.contains("按摩仪")) {
            return "眼部按摩能促进血液循环，缓解眼疲劳";
        } else if (goodsName.contains("眼贴")) {
            return "眼贴能快速缓解眼部疲劳和干涩";
        }
        
        Random random = new Random();
        return baseReasons[random.nextInt(baseReasons.length)];
    }
    
    /**
     * 生成智能推荐分数
     */
    private Integer generateSmartRecommendScore(GoodsVO goods, Long userId) {
        int baseScore = 6;
        
        // 根据销量调整分数
        if (goods.getSales() != null && goods.getSales() > 50) {
            baseScore += 2;
        } else if (goods.getSales() != null && goods.getSales() > 20) {
            baseScore += 1;
        }
        
        // 根据价格调整分数（价格适中的商品分数更高）
        if (goods.getPrice() != null) {
            if (goods.getPrice().compareTo(new BigDecimal("100")) <= 0) {
                baseScore += 1; // 价格较低
            } else if (goods.getPrice().compareTo(new BigDecimal("500")) > 0) {
                baseScore -= 1; // 价格较高
            }
        }
        
        // 根据商品类型调整分数
        String goodsName = goods.getName().toLowerCase();
        if (goodsName.contains("叶黄素") || goodsName.contains("维生素")) {
            baseScore += 1; // 保健品加分
        } else if (goodsName.contains("按摩") || goodsName.contains("按摩仪")) {
            baseScore += 2; // 按摩设备加分
        }
        
        // 确保分数在1-10范围内
        return Math.max(1, Math.min(10, baseScore));
    }
    
    /**
     * 基于症状生成推荐
     */
    private List<AiRecommendation> generateSymptomBasedRecommendations(Long userId, String symptoms, Integer fatigueLevel) {
        List<AiRecommendation> recommendations = new ArrayList<>();
        
        // 获取所有商品
        List<GoodsVO> allGoods = goodsService.getRecommendGoods(10);
        
        // 获取当天的开始和结束时间（用于去重）
        LocalDate today = LocalDate.now();
        LocalDateTime dateStart = today.atStartOfDay();
        LocalDateTime dateEnd = today.atTime(LocalTime.MAX);
        
        for (GoodsVO goods : allGoods) {
            if (goods == null || goods.getName() == null) {
                continue; // 跳过空数据
            }
            
            String goodsName = goods.getName().toLowerCase();
            boolean shouldRecommend = false;
            String reason = "";
            
            // 根据症状匹配商品
            if (symptoms != null && symptoms.contains("干涩") && (goodsName.contains("眼药水") || goodsName.contains("眼贴"))) {
                shouldRecommend = true;
                reason = "针对眼部干涩症状，推荐使用此产品";
            } else if (symptoms != null && symptoms.contains("疲劳") && (goodsName.contains("按摩") || goodsName.contains("叶黄素"))) {
                shouldRecommend = true;
                reason = "针对眼部疲劳症状，推荐使用此产品";
            } else if (symptoms != null && symptoms.contains("模糊") && goodsName.contains("叶黄素")) {
                shouldRecommend = true;
                reason = "针对视力模糊症状，推荐补充叶黄素";
            } else if (fatigueLevel != null && fatigueLevel >= 7 && goodsName.contains("护目镜")) {
                shouldRecommend = true;
                reason = "高疲劳等级，建议使用护目镜保护眼睛";
            }
            
            if (shouldRecommend) {
                // ===== 去重检查：检查今天是否已推荐过该商品 =====
                AiRecommendation existing = baseMapper.selectExistingRecommendation(
                        userId, goods.getId(), AiRecommendation.TYPE_PRODUCT, dateStart, dateEnd);
                
                if (existing != null) {
                    log.debug("今天已推荐过该商品，更新推荐信息。用户ID: {}, 商品ID: {}", userId, goods.getId());
                    // 如果已存在，更新推荐信息
                    existing.setReason(reason);
                    existing.setScore(generateSmartRecommendScore(goods, userId) + 1); // 症状匹配加分
                    existing.setGoodsPrice(goods.getPrice());
                    existing.setGoodsImage(goods.getImage());
                    updateById(existing);
                    recommendations.add(existing);
                    continue;
                }
                
                // ===== 创建新推荐 =====
                AiRecommendation recommendation = new AiRecommendation();
                recommendation.setUserId(userId);
                recommendation.setRecommendationType(AiRecommendation.TYPE_PRODUCT);
                recommendation.setContent("推荐使用" + goods.getName() + "，有效缓解症状");
                recommendation.setGoodsId(goods.getId());
                recommendation.setGoodsName(goods.getName());
                recommendation.setGoodsPrice(goods.getPrice());
                recommendation.setGoodsImage(goods.getImage());
                recommendation.setReason(reason);
                recommendation.setScore(generateSmartRecommendScore(goods, userId) + 1); // 症状匹配加分
                recommendation.setIsViewed(false);
                recommendation.setIsAdopted(false);
                
                recommendations.add(recommendation);
            }
        }
        
        // ===== 去重保存：只保存新创建的推荐 =====
        List<AiRecommendation> newRecommendations = new ArrayList<>();
        for (AiRecommendation rec : recommendations) {
            if (rec.getId() == null) {
                newRecommendations.add(rec);
            }
        }
        
        if (!newRecommendations.isEmpty()) {
            saveBatch(newRecommendations);
            log.info("保存了 {} 条基于症状的新推荐记录", newRecommendations.size());
        }
        
        return recommendations;
    }
    
    /**
     * 根据症状调整推荐
     */
    private List<AiRecommendation> adjustRecommendationsBySymptoms(List<AiRecommendation> recommendations, String symptoms) {
        // 根据症状关键词调整推荐分数
        for (AiRecommendation rec : recommendations) {
            if (rec.getGoodsName() != null) {
                String goodsName = rec.getGoodsName().toLowerCase();
                String symptomsLower = symptoms.toLowerCase();
                
                // 症状匹配加分
                if (symptomsLower.contains("干涩") && goodsName.contains("眼药水")) {
                    rec.setScore(rec.getScore() + 1);
                } else if (symptomsLower.contains("疲劳") && goodsName.contains("按摩")) {
                    rec.setScore(rec.getScore() + 1);
                } else if (symptomsLower.contains("模糊") && goodsName.contains("叶黄素")) {
                    rec.setScore(rec.getScore() + 1);
                }
                
                // 确保分数不超过10
                rec.setScore(Math.min(10, rec.getScore()));
            }
        }
        
        // 重新排序
        recommendations.sort((a, b) -> b.getScore().compareTo(a.getScore()));
        
        return recommendations;
    }
    
    @Override
    public int cleanExpiredRecommendations(Integer days) {
        try {
            if (days == null || days <= 0) {
                days = 30; // 默认保留30天
            }
            
            log.info("开始清理过期的推荐记录，保留天数: {}", days);
            int deletedCount = baseMapper.deleteExpiredRecommendations(days);
            log.info("清理完成，删除了 {} 条过期推荐记录", deletedCount);
            
            return deletedCount;
        } catch (Exception e) {
            log.error("清理过期推荐记录失败", e);
            return 0;
        }
    }
}
