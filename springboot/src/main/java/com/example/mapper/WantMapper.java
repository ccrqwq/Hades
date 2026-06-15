package com.example.mapper;

import com.example.entity.Want;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WantMapper {
    void insert(Want want);

    Want selectById(@Param("id") Integer id);

    List<Want> selectAll(@Param("status") Integer status);

    List<Want> selectByUserId(@Param("userId") Integer userId);

    void updateStatus(@Param("id") Integer id, @Param("status") Integer status, @Param("acceptedProviderId") Integer acceptedProviderId);

    void deleteById(@Param("id") Integer id);
}
