package com.example.service;

import com.example.entity.Employee;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.example.utils.TokenUtils;
@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    public User login(User use) {
        String username = use.getUsername();
        User dbuse = userMapper.selectuse(username);
        if(dbuse==null){
            throw new CustomException("500","此账号不存在");
        }
        String password = use.getPassword();
        if(!password.equals(dbuse.getPassword())){
            throw new CustomException("500","密码错误");
        }
        String token = TokenUtils.createToken(dbuse.getId().toString(), dbuse.getPassword());
        dbuse.setToken(token);
        return dbuse;
    }

    public void register(User use) {
        String username = use.getUsername();
        User dbuse =  userMapper.selectuse(username);
        if(dbuse!=null){
            throw new CustomException("500","账号已存在，请更换别的账号");
        }
        userMapper.register(use);
    }
    public User selectid(Integer id) {
        User list=userMapper.selectid(id);
        return list;
    }
    public void update(User use) {
        userMapper.update(use);
    }

    public void recharge(Integer userId, Integer amount) {
        User user = userMapper.selectid(userId);
        if (user == null) {
            throw new CustomException("500", "用户不存在");
        }
        int currentMoney = user.getMoney() != null ? user.getMoney() : 0;
        user.setMoney(currentMoney + amount);
        userMapper.update(user);
    }

    public User selectByUsername(String username) {
        return userMapper.selectuse(username);
    }

    public void setAdmin(Integer userId) {
        User user = userMapper.selectid(userId);
        if (user == null) {
            throw new CustomException("500", "用户不存在");
        }
        userMapper.setAdmin(userId);
    }
}
