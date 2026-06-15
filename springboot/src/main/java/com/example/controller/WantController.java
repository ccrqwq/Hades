package com.example.controller;

import com.example.common.Result;
import com.example.entity.User;
import com.example.entity.Want;
import com.example.entity.WantProvider;
import com.example.service.WantService;
import com.example.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class WantController {
    @Resource
    private WantService wantService;

    // 发布求购
    @PostMapping("/want/publish")
    public Result publish(@RequestBody Want want) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            wantService.publish(want, currentUser.getId());
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 求购广场
    @GetMapping("/want/square")
    public Result square() {
        try {
            List<Want> list = wantService.getSquare();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 我发布的求购
    @GetMapping("/want/my-want")
    public Result myWant() {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            List<Want> list = wantService.getMyWant(currentUser.getId());
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 我发送的提供请求
    @GetMapping("/want/my-provider")
    public Result myProvider() {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            List<WantProvider> list = wantService.getMyProvider(currentUser.getId());
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 发送提供请求
    @PostMapping("/want/send-provider")
    public Result sendProvider(@RequestBody WantProvider provider) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            wantService.sendProvider(provider, currentUser.getId());
            return Result.success("发送成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 求购详情
    @GetMapping("/want/detail")
    public Result detail(@RequestParam Integer wantId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            Integer currentUserId = currentUser != null ? currentUser.getId() : null;
            Map<String, Object> data = wantService.getWantDetail(wantId, currentUserId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 取消求购
    @PostMapping("/want/cancel")
    public Result cancel(@RequestParam Integer wantId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            wantService.cancelWant(wantId, currentUser.getId());
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 接受提供请求
    @PostMapping("/want/accept")
    public Result accept(@RequestParam Integer wantId, @RequestParam Integer providerId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            wantService.acceptProvider(wantId, providerId, currentUser.getId());
            return Result.success("交易确认成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    // 管理员删除求购
    @PostMapping("/want/admin-delete")
    public Result adminDelete(@RequestParam Integer wantId) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            if (!"admin".equals(currentUser.getRole())) {
                return Result.error("403", "无权限操作");
            }
            wantService.adminDelete(wantId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }
}
