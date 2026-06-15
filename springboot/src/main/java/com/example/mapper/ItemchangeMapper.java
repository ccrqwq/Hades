package com.example.mapper;

import com.example.entity.Employee;
import com.example.entity.Itemchange;

import java.util.List;
import java.util.Map;

public interface ItemchangeMapper {
    List<Itemchange> selectAll(Itemchange itemchange);

    void add(Itemchange itemchange);
    
    // 分页查询
    List<Itemchange> selectPage(Map<String, Object> params);
    
    // 统计总数（支持多条件筛选）
    int selectCount(Map<String, Object> params);

    // 查询我卖出的商品（分页）
    List<Itemchange> selectMySellPage(Map<String, Object> params);

    // 查询我卖出的商品总数
    int selectMySellCount(Map<String, Object> params);

    // 查询我购买的商品（分页）
    List<Itemchange> selectMyBuyPage(Map<String, Object> params);

    // 查询我购买的商品总数
    int selectMyBuyCount(Map<String, Object> params);

    // 根据ID查询商品
    Itemchange selectById(Integer id);

    // 更新商品的买家ID
    void updateBuyer(Map<String, Object> params);

    // 取消订单
    void cancelOrder(Integer itemId);

    // 完成交易
    void completeTransaction(Integer itemId);

    // 查询交易中的商品（已售出但未完成）
    List<Itemchange> selectTransactionPage(Map<String, Object> params);

    // 查询交易中的商品总数
    int selectTransactionCount(Map<String, Object> params);

    // 根据ID删除商品
    void deleteById(Integer id);
}
