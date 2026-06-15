package com.example.controller;
import com.example.common.Result;
import com.example.entity.Itemchange;
import com.example.entity.User;
import com.example.service.ItemchangeService;
import com.example.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/itemchange")
public class ItemchangeController {
    @Resource
    private ItemchangeService ItemchangeService;
    
    @GetMapping("/selectall")
    public Result selectAll(Itemchange itemchange){
        List<Itemchange> list = ItemchangeService.selectAll(itemchange);
        return Result.success(list);
    }
    
    @PostMapping("/add")
    public Result add(@RequestBody Itemchange itemchange){
        ItemchangeService.add(itemchange);
        return Result.success();
    }
    
    @GetMapping("/selectpage")
    public Result selectlist(
            Itemchange itemchange,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "8") Integer pageSize,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice){
        System.out.println("接收到的分页参数: pageNum=" + pageNum + ", pageSize=" + pageSize 
                + ", minPrice=" + minPrice + ", maxPrice=" + maxPrice);
        Map<String, Object> pageInfo = ItemchangeService.selectPage(itemchange, pageNum, pageSize, minPrice, maxPrice);
        return Result.success(pageInfo);
    }
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        System.out.println("qwq");
        // 1. 图片保存位置：项目根目录下的 upload/images 文件夹（持久化存储）
        if (file.isEmpty()) {
            return Result.error("500","文件不能为空");
        }
        String basePath = "D:/itemchange/code/upload/images/";
        File folder = new File(basePath);
        // 文件夹不存在就自动创建
        if (!folder.exists()) {
            folder.mkdirs();
            System.out.println("文件夹创建成功：" + basePath);
        }

        // 2. 生成唯一文件名（防止图片重名覆盖）
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")); // .jpg .png
        String newFileName = UUID.randomUUID() + suffix;

        // 3. 保存图片到本地
        try {
            file.transferTo(new File(folder, newFileName));
        } catch (IOException e) {
            return Result.error();
        }

        // 4. 返回可存数据库的图片路径（前端直接用！）
        String imageUrl = "/images/" + newFileName;
        return Result.success(imageUrl);
    }

    // 查询我卖出的商品
    @GetMapping("/my-sell")
    public Result mySell(
            @RequestParam Integer sellerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "8") Integer pageSize) {
        Map<String, Object> pageInfo = ItemchangeService.selectMySellPage(sellerId, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    // 查询我购买的商品
    @GetMapping("/my-buy")
    public Result myBuy(
            @RequestParam Integer buyerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "8") Integer pageSize) {
        Map<String, Object> pageInfo = ItemchangeService.selectMyBuyPage(buyerId, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    // 购买商品
    @PostMapping("/buy")
    public Result buy(@RequestParam Integer itemId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            String pickupCode = ItemchangeService.buy(itemId, currentUser.getId());
            Map<String, Object> data = new HashMap<>();
            data.put("pickupCode", pickupCode);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 删除商品（仅管理员）
    @PostMapping("/delete")
    public Result delete(@RequestParam Integer itemId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            if (!"admin".equals(currentUser.getRole())) {
                return Result.error("403", "只有管理员才能删除商品");
            }
            ItemchangeService.delete(itemId, currentUser.getRole());
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 卖家下架自己的商品
    @PostMapping("/take-down")
    public Result takeDown(@RequestParam Integer itemId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            ItemchangeService.takeDown(itemId, currentUser.getId());
            return Result.success("下架成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 取消订单
    @PostMapping("/cancel-order")
    public Result cancelOrder(@RequestParam Integer itemId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            ItemchangeService.cancelOrder(itemId, currentUser.getId());
            return Result.success("取消成功，金额已退还");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 完成交易（卖家输入面取码）
    @PostMapping("/complete-transaction")
    public Result completeTransaction(@RequestParam Integer itemId, @RequestParam String pickupCode) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            ItemchangeService.completeTransaction(itemId, pickupCode, currentUser.getId());
            return Result.success("交易完成");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 查询交易中的商品（卖家视角）
    @GetMapping("/transaction")
    public Result transaction(
            @RequestParam Integer sellerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "8") Integer pageSize) {
        Map<String, Object> pageInfo = ItemchangeService.selectTransactionPage(sellerId, pageNum, pageSize);
        return Result.success(pageInfo);
    }
}
