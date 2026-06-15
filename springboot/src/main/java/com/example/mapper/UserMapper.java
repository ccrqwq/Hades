package com.example.mapper;
import com.example.entity.User;
public interface UserMapper {
    User selectuse(String username);

    void register(User use);

    void update(User use);
    User selectid(Integer id);

    void setAdmin(Integer id);
}
