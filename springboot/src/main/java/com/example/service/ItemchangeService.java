package com.example.service;
import com.example.entity.Itemchange;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.ItemchangeMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemchangeService {
    @Resource
    private ItemchangeMapper ItemchangeMapper;

    @Resource
    private UserMapper userMapper;
    
    public List<Itemchange> selectAll(Itemchange itemchange) {
        List<Itemchange> list=ItemchangeMapper.selectAll(itemchange);
        return list;
    }
    
    public void add(Itemchange itemchange) {
        ItemchangeMapper.add(itemchange);
    }

    public Map<String, Object> selectPage(Itemchange itemchange, Integer pageNum, Integer pageSize, 
                                          Integer minPrice, Integer maxPrice) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        
        // 构建查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("title2", itemchange.getTitle2());
        params.put("class2", itemchange.getClass2());
        params.put("newold", itemchange.getNewold());
        params.put("location", itemchange.getLocation());
        params.put("minPrice", minPrice);
        params.put("maxPrice", maxPrice);
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        
        // 查询当前页数据
        List<Itemchange> list = ItemchangeMapper.selectPage(params);
        
        // 查询总数
        int total = ItemchangeMapper.selectCount(params);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return result;
    }

    // 查询我卖出的商品
    public Map<String, Object> selectMySellPage(Integer sellerId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("sellerId", sellerId);
        params.put("offset", offset);
        params.put("pageSize", pageSize);

        List<Itemchange> list = ItemchangeMapper.selectMySellPage(params);
        int total = ItemchangeMapper.selectMySellCount(params);

        // 为每个商品附加买家信息
        for (Itemchange item : list) {
            if (item.getBuyerId() != null) {
                User buyer = userMapper.selectid(item.getBuyerId());
                if (buyer != null) {
                    Map<String, Object> buyerInfo = new HashMap<>();
                    buyerInfo.put("username", buyer.getUsername());
                    buyerInfo.put("name", buyer.getName());
                    buyerInfo.put("avatar", buyer.getAvatar());
                    buyerInfo.put("phone", buyer.getPhone());
                    buyerInfo.put("school", buyer.getSchool());
                    item.setBuyerInfo(buyerInfo);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    // 查询我购买的商品
    public Map<String, Object> selectMyBuyPage(Integer buyerId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("buyerId", buyerId);
        params.put("offset", offset);
        params.put("pageSize", pageSize);

        List<Itemchange> list = ItemchangeMapper.selectMyBuyPage(params);
        int total = ItemchangeMapper.selectMyBuyCount(params);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    // 购买商品
    @Transactional
    public String buy(Integer itemId, Integer buyerId) {
        // 查询商品信息
        Itemchange item = ItemchangeMapper.selectById(itemId);
        if (item == null) {
            throw new CustomException("500", "商品不存在");
        }

        // 检查是否已购买
        if (item.getBuyerId() != null) {
            throw new CustomException("500", "该商品已被购买");
        }

        // 检查是否是自己的商品
        if (item.getSellerId() != null && item.getSellerId().equals(buyerId)) {
            throw new CustomException("500", "不能购买自己的商品");
        }

        // 查询买家信息
        User buyer = userMapper.selectid(buyerId);
        if (buyer == null) {
            throw new CustomException("500", "用户不存在");
        }

        // 检查余额
        int balance = buyer.getMoney() != null ? buyer.getMoney() : 0;
        if (balance < item.getPrice()) {
            throw new CustomException("500", "余额不足，当前余额：" + balance + "元，商品价格：" + item.getPrice() + "元");
        }

        // 扣除余额
        buyer.setMoney(balance - item.getPrice());
        userMapper.update(buyer);

        // 生成面取码（6位随机数字）
        String pickupCode = String.format("%06d", (int)(Math.random() * 1000000));

        // 更新商品买家ID和面取码
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("itemId", itemId);
        updateParams.put("buyerId", buyerId);
        updateParams.put("pickupCode", pickupCode);
        ItemchangeMapper.updateBuyer(updateParams);

        return pickupCode;
    }

    // 取消订单
    @Transactional
    public void cancelOrder(Integer itemId, Integer buyerId) {
        // 查询商品信息
        Itemchange item = ItemchangeMapper.selectById(itemId);
        if (item == null) {
            throw new CustomException("500", "商品不存在");
        }

        // 检查是否是购买者
        if (item.getBuyerId() == null || !item.getBuyerId().equals(buyerId)) {
            throw new CustomException("500", "您不是该商品的购买者");
        }

        // 检查是否已完成交易
        if (item.getTransactionStatus() != null && item.getTransactionStatus() == 1) {
            throw new CustomException("500", "该订单已完成交易，无法取消");
        }

        // 查询买家信息
        User buyer = userMapper.selectid(buyerId);
        if (buyer == null) {
            throw new CustomException("500", "用户不存在");
        }

        // 退还余额
        int balance = buyer.getMoney() != null ? buyer.getMoney() : 0;
        buyer.setMoney(balance + item.getPrice());
        userMapper.update(buyer);

        // 取消订单
        ItemchangeMapper.cancelOrder(itemId);
    }

    // 完成交易
    @Transactional
    public void completeTransaction(Integer itemId, String pickupCode, Integer sellerId) {
        // 查询商品信息
        Itemchange item = ItemchangeMapper.selectById(itemId);
        if (item == null) {
            throw new CustomException("500", "商品不存在");
        }

        // 检查是否是卖家
        if (item.getSellerId() == null || !item.getSellerId().equals(sellerId)) {
            throw new CustomException("500", "您不是该商品的卖家");
        }

        // 检查是否已完成交易
        if (item.getTransactionStatus() != null && item.getTransactionStatus() == 1) {
            throw new CustomException("500", "该订单已完成交易");
        }

        // 验证面取码
        if (item.getPickupCode() == null || !item.getPickupCode().equals(pickupCode)) {
            throw new CustomException("500", "面取码错误");
        }

        // 将金额增加到卖家账户
        User seller = userMapper.selectid(sellerId);
        if (seller == null) {
            throw new CustomException("500", "卖家不存在");
        }
        int sellerBalance = seller.getMoney() != null ? seller.getMoney() : 0;
        seller.setMoney(sellerBalance + item.getPrice());
        userMapper.update(seller);

        // 完成交易
        ItemchangeMapper.completeTransaction(itemId);
    }

    // 查询交易中的商品
    public Map<String, Object> selectTransactionPage(Integer sellerId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("sellerId", sellerId);
        params.put("offset", offset);
        params.put("pageSize", pageSize);

        List<Itemchange> list = ItemchangeMapper.selectTransactionPage(params);
        int total = ItemchangeMapper.selectTransactionCount(params);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    // 删除商品
    public void delete(Integer itemId, String userRole) {
        // 检查是否是管理员
        if (!"admin".equals(userRole)) {
            throw new CustomException("403", "只有管理员才能删除商品");
        }

        // 查询商品信息
        Itemchange item = ItemchangeMapper.selectById(itemId);
        if (item == null) {
            throw new CustomException("500", "商品不存在");
        }

        // 删除商品
        ItemchangeMapper.deleteById(itemId);
    }

    // 卖家下架自己的商品（仅在售中的商品可以下架）
    public void takeDown(Integer itemId, Integer sellerId) {
        // 查询商品信息
        Itemchange item = ItemchangeMapper.selectById(itemId);
        if (item == null) {
            throw new CustomException("500", "商品不存在");
        }

        // 检查是否是卖家
        if (item.getSellerId() == null || !item.getSellerId().equals(sellerId)) {
            throw new CustomException("403", "您不是该商品的卖家");
        }

        // 检查是否已售出
        if (item.getBuyerId() != null) {
            throw new CustomException("500", "该商品已售出，无法下架");
        }

        // 删除商品
        ItemchangeMapper.deleteById(itemId);
    }
}
