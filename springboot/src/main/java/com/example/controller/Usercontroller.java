package com.example.controller;
import com.example.entity.Employee;
import com.example.service.UserService;
import com.example.common.Result;
import com.example.entity.User;
import com.example.utils.TokenUtils;
import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.common.AuthAccess;
@RestController
public class Usercontroller {
    @Resource
    private UserService userService;
    @PostMapping("/login")
    public Result login(@RequestBody User use){
        try {
            User re = userService.login(use);
            return Result.success(re);
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }
    @GetMapping("/selectid/{id}")
    public Result selectid(@PathVariable Integer id){
        User user= userService.selectid(id);
        return Result.success(user);
    }
    @AuthAccess
    @PostMapping("/adduser")
    public Result register(@RequestBody User use){
        userService.register(use);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody User use){
        userService.update(use);
        return Result.success();
    }

    @PostMapping("/recharge")
    public Result recharge(@RequestParam String username, @RequestParam Integer amount) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            if (!"admin".equals(currentUser.getRole())) {
                return Result.error("500", "无权使用，仅管理员可操作");
            }
            User targetUser = userService.selectByUsername(username);
            if (targetUser == null) {
                return Result.error("500", "用户不存在");
            }
            userService.recharge(targetUser.getId(), amount);
            return Result.success("充值成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }

    @PostMapping("/add-admin")
    public Result addAdmin(@RequestParam String username) {
        try {
            User currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("500", "请先登录");
            }
            if (!"admin".equals(currentUser.getRole())) {
                return Result.error("500", "无权使用，仅管理员可操作");
            }
            User targetUser = userService.selectByUsername(username);
            if (targetUser == null) {
                return Result.error("500", "用户不存在");
            }
            if ("admin".equals(targetUser.getRole())) {
                return Result.error("500", "该用户已经是管理员");
            }
            userService.setAdmin(targetUser.getId());
            return Result.success("添加管理员成功");
        } catch (Exception e) {
            return Result.error("500", e.getMessage());
        }
    }
}
