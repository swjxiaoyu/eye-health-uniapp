package com.eyehealth.admin.controller;

import com.eyehealth.admin.dto.ProductRegistrationDTO;
import com.eyehealth.admin.dto.SupplyChainStepDTO;
import com.eyehealth.admin.entity.SupplyChainStep;
import com.eyehealth.admin.mapper.SupplyChainStepMapper;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/goods")
@Validated
public class AdminGoodsController {

    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private SupplyChainStepMapper supplyChainStepMapper;

    @GetMapping
    public ResultVO<Map<String,Object>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        GoodsQueryDTO q = new GoodsQueryDTO();
        q.setName(keyword);
        int current = Math.max(1, page);
        int pageSize = Math.max(1, size);
        int offset = (current - 1) * pageSize;
        List<Goods> records = goodsMapper.selectGoodsList(q, offset, pageSize);
        int total = goodsMapper.countGoods(q);
        Map<String,Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    @GetMapping("/{id}")
    public ResultVO<Goods> detail(@PathVariable Long id){
        return ResultVO.success(goodsMapper.selectById(id));
    }
    
    @PostMapping
    public ResultVO<Goods> create(@RequestBody Goods goods){
        int rows = goodsMapper.insert(goods);
        Goods saved = goods.getId() != null ? goodsMapper.selectById(goods.getId()) : null;
        return ResultVO.success("创建" + (rows > 0 ? "成功" : "失败"), saved != null ? saved : goods);
    }

    @PutMapping("/{id}")
    public ResultVO<Goods> update(@PathVariable Long id, @RequestBody Goods goods){
        goods.setId(id);
        int rows = goodsMapper.updateById(goods);
        Goods saved = goodsMapper.selectById(id);
        return ResultVO.success("更新" + (rows > 0 ? "成功" : "失败"), saved != null ? saved : goods);
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id){
        goodsMapper.deleteById(id);
        return ResultVO.success("删除成功");
    }
    
    /**
     * 注册产品到区块链
     * 注意：实际的产品注册到区块链需要前端调用，这里只提供接口和数据验证
     */
    @PostMapping("/blockchain/register")
    public ResultVO<Map<String, Object>> registerToBlockchain(@Valid @RequestBody ProductRegistrationDTO dto) {
        // 验证数据
        if (dto.getExpiryDate().isBefore(dto.getProductionDate())) {
            return ResultVO.error("过期日期必须晚于生产日期");
        }
        
        // 验证钱包地址格式
        if (!dto.getWalletAddress().matches("^0x[a-fA-F0-9]{40}$")) {
            return ResultVO.error("钱包地址格式不正确");
        }
        
        // 验证产品ID格式（建议格式：EYE-YYYY-XXX）
        if (!dto.getProductId().matches("^[A-Z0-9-]+$")) {
            return ResultVO.error("产品ID格式不正确，只能包含大写字母、数字和横线");
        }
        
        // 计算Unix时间戳
        long productionTimestamp = dto.getProductionDate().atStartOfDay()
            .atZone(java.time.ZoneId.systemDefault())
            .toEpochSecond();
        
        long expiryTimestamp = dto.getExpiryDate().atStartOfDay()
            .atZone(java.time.ZoneId.systemDefault())
            .toEpochSecond();
        
        // 返回合约调用所需的数据
        Map<String, Object> data = new HashMap<>();
        data.put("productId", dto.getProductId());
        data.put("productName", dto.getProductName());
        data.put("manufacturer", dto.getManufacturer());
        data.put("batchNumber", dto.getBatchNumber());
        data.put("productionDate", productionTimestamp);
        data.put("expiryDate", expiryTimestamp);
        data.put("contractAddress", "0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4");
        data.put("contractABI", "需要从artifacts中获取");
        data.put("functionName", "registerProduct");
        data.put("network", "Polygon Amoy Testnet");
        data.put("chainId", 80002);
        
        // 提示：前端需要调用合约方法完成实际注册
        return ResultVO.success("数据验证通过，请在前端调用智能合约完成注册", data);
    }
    
    /**
     * 添加供应链步骤
     * 保存到数据库，然后返回区块链调用所需数据
     */
    @PostMapping("/blockchain/supply-chain")
    public ResultVO<Map<String, Object>> addSupplyChainStep(@Valid @RequestBody SupplyChainStepDTO dto) {
        // 验证钱包地址格式
        if (!dto.getWalletAddress().matches("^0x[a-fA-F0-9]{40}$")) {
            return ResultVO.error("钱包地址格式不正确");
        }
        
        // 根据productId查找对应的商品ID
        Goods goods = goodsMapper.selectByProductId(dto.getProductId());
        Long goodsId = null;
        if (goods != null) {
            goodsId = goods.getId();
        }
        
        // 统计该产品的环节数量，用于设置排序
        int stepCount = supplyChainStepMapper.countByProductId(dto.getProductId());
        
        // 创建供应链环节实体
        SupplyChainStep step = new SupplyChainStep();
        step.setProductId(dto.getProductId());
        step.setGoodsId(goodsId);
        step.setStepName(dto.getStepName());
        step.setLocation(dto.getLocation());
        step.setOperator(dto.getOperator());
        step.setNotes(dto.getNotes());
        step.setBlockchainRegistered(0); // 初始状态为未注册
        step.setStepOrder(stepCount + 1); // 设置排序
        
        // 保存到数据库
        int rows = supplyChainStepMapper.insert(step);
        if (rows <= 0) {
            return ResultVO.error("保存供应链环节失败");
        }
        
        // 返回数据库保存的结果和区块链调用所需的数据
        Map<String, Object> data = new HashMap<>();
        data.put("stepId", step.getId());
        data.put("productId", dto.getProductId());
        data.put("stepName", dto.getStepName());
        data.put("location", dto.getLocation());
        data.put("operator", dto.getOperator());
        data.put("notes", dto.getNotes());
        data.put("contractAddress", "0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4");
        data.put("functionName", "addSupplyChainStep");
        data.put("network", "Polygon Amoy Testnet");
        data.put("chainId", 80002);
        
        // 注意：前端需要调用智能合约完成区块链注册，成功后更新blockchainTxHash和blockchainRegistered
        return ResultVO.success("供应链环节已保存到数据库，请在前端调用智能合约完成区块链注册", data);
    }
    
    /**
     * 更新供应链环节的区块链信息（注册成功后调用）
     */
    @PutMapping("/blockchain/supply-chain/{stepId}")
    public ResultVO<SupplyChainStep> updateSupplyChainStepBlockchain(
            @PathVariable Long stepId,
            @RequestBody Map<String, Object> blockchainData) {
        
        SupplyChainStep step = supplyChainStepMapper.selectById(stepId);
        if (step == null) {
            return ResultVO.error("供应链环节不存在");
        }
        
        // 更新区块链信息
        if (blockchainData.containsKey("blockchainTxHash")) {
            step.setBlockchainTxHash((String) blockchainData.get("blockchainTxHash"));
        }
        if (blockchainData.containsKey("blockchainRegistered")) {
            step.setBlockchainRegistered((Integer) blockchainData.get("blockchainRegistered"));
        }
        
        int rows = supplyChainStepMapper.updateById(step);
        if (rows <= 0) {
            return ResultVO.error("更新失败");
        }
        
        return ResultVO.success("更新成功", step);
    }
    
    /**
     * 根据产品ID查询所有供应链环节
     */
    @GetMapping("/blockchain/supply-chain/{productId}")
    public ResultVO<List<SupplyChainStep>> getSupplyChainSteps(@PathVariable String productId) {
        List<SupplyChainStep> steps = supplyChainStepMapper.selectByProductId(productId);
        return ResultVO.success(steps);
    }
    
    /**
     * 根据商品ID查询所有供应链环节
     */
    @GetMapping("/blockchain/supply-chain/goods/{goodsId}")
    public ResultVO<List<SupplyChainStep>> getSupplyChainStepsByGoodsId(@PathVariable Long goodsId) {
        List<SupplyChainStep> steps = supplyChainStepMapper.selectByGoodsId(goodsId);
        return ResultVO.success(steps);
    }
    
    /**
     * 获取所有已注册到区块链的商品列表（用于下拉选择）
     */
    @GetMapping("/blockchain/list")
    public ResultVO<List<Map<String, Object>>> getBlockchainGoodsList() {
        List<Goods> allGoods = goodsMapper.selectGoodsList(new GoodsQueryDTO(), 0, 1000);
        
        // 筛选出已注册到区块链的商品
        List<Map<String, Object>> blockchainGoods = allGoods.stream()
            .filter(goods -> goods.getProductId() != null && !goods.getProductId().isEmpty())
            .map(goods -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", goods.getId());
                item.put("name", goods.getName());
                item.put("productId", goods.getProductId());
                item.put("blockchainRegistered", goods.getBlockchainRegistered());
                item.put("manufacturer", goods.getManufacturer());
                item.put("batchNumber", goods.getBatchNumber());
                return item;
            })
            .collect(Collectors.toList());
        
        return ResultVO.success(blockchainGoods);
    }
    
    /**
     * 查询产品溯源信息
     */
    @GetMapping("/blockchain/trace/{productId}")
    public ResultVO<Map<String, Object>> getProductTraceInfo(@PathVariable String productId) {
        // 返回查询所需的信息
        Map<String, Object> data = new HashMap<>();
        data.put("productId", productId);
        data.put("contractAddress", "0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4");
        data.put("functions", Map.of(
            "getProductInfo", "获取产品完整信息和供应链步骤",
            "verifyProduct", "验证产品真伪",
            "getSupplyChainStepCount", "获取供应链步骤数量"
        ));
        data.put("network", "Polygon Amoy Testnet");
        data.put("explorerUrl", "https://amoy.polygonscan.com/address/0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4");
        
        return ResultVO.success("请在前端调用智能合约查询产品信息", data);
    }
    
    /**
     * 创建商品并注册到区块链
     * 完整的流程：先创建商品到数据库，然后注册到区块链
     */
    @PostMapping("/create-with-blockchain")
    public ResultVO<Map<String, Object>> createGoodsWithBlockchain(
            @RequestBody Goods goods,
            @RequestParam(required = false) String walletAddress) {
        
        // 1. 先创建商品到数据库
        int rows = goodsMapper.insert(goods);
        if (rows <= 0) {
            return ResultVO.error("创建商品失败");
        }
        
        Goods saved = goodsMapper.selectById(goods.getId());
        
        // 2. 如果提供了钱包地址，返回区块链注册所需的信息
        Map<String, Object> result = new HashMap<>();
        result.put("goods", saved);
        
        if (walletAddress != null && !walletAddress.isEmpty()) {
            // 生成产品ID（使用商品ID和traceCode组合）
            String productId = "EYE-" + saved.getId() + 
                (saved.getTraceCode() != null ? "-" + saved.getTraceCode() : "");
            
            Map<String, Object> blockchainInfo = new HashMap<>();
            blockchainInfo.put("productId", productId);
            blockchainInfo.put("productName", saved.getName());
            blockchainInfo.put("contractAddress", "0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4");
            blockchainInfo.put("network", "Polygon Amoy Testnet");
            blockchainInfo.put("message", "商品已创建，请在前端完成区块链注册");
            
            result.put("blockchain", blockchainInfo);
        }
        
        return ResultVO.success("商品创建成功", result);
    }
}


