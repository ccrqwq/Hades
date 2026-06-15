package com.example.mapper;

import com.example.entity.WantProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WantProviderMapper {
    void insert(WantProvider provider);

    List<WantProvider> selectByWantId(@Param("wantId") Integer wantId);

    List<WantProvider> selectByProviderUserId(@Param("providerUserId") Integer providerUserId);

    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    void deleteById(@Param("id") Integer id);
}
