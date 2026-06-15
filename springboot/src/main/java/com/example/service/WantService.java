package com.example.service;

import com.example.entity.User;
import com.example.entity.Want;
import com.example.entity.WantProvider;
import com.example.exception.CustomException;
import com.example.mapper.WantMapper;
import com.example.mapper.WantProviderMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WantService {
    @Resource
    private WantMapper wantMapper;

    @Resource
    private WantProviderMapper wantProviderMapper;

    @Resource
    private UserMapper userMapper;

    // 发布求购
    public void publish(Want want, Integer userId) {
        want.setUserId(userId);
        want.setStatus(0);
        wantMapper.insert(want);
    }

    // 求购广场（只显示发布中的）
    public List<Want> getSquare() {
        return wantMapper.selectAll(0);
    }

    // 我发布的求购
    public List<Want> getMyWant(Integer userId) {
        return wantMapper.selectByUserId(userId);
    }

    // 我发送的提供请求
    public List<WantProvider> getMyProvider(Integer userId) {
        return wantProviderMapper.selectByProviderUserId(userId);
    }

    // 发送提供请求
    public void sendProvider(WantProvider provider, Integer userId) {
        // 检查求购是否还存在
        Want want = wantMapper.selectById(provider.getWantId());
        if (want == null) {
            throw new CustomException("500", "求购信息不存在");
        }
        if (want.getStatus() != 0) {
            throw new CustomException("500", "该求购信息已完成或已取消");
        }
        // 不能给自己的求购发请求
        if (want.getUserId().equals(userId)) {
            throw new CustomException("500", "不能给自己的求购发送提供请求");
        }
        // 检查是否已经发送过
        List<WantProvider> existing = wantProviderMapper.selectByWantId(provider.getWantId());
        for (WantProvider p : existing) {
            if (p.getProviderUserId().equals(userId)) {
                throw new CustomException("500", "你已经发送过提供请求了");
            }
        }
        provider.setProviderUserId(userId);
        provider.setStatus(0);
        wantProviderMapper.insert(provider);
    }

    // 获取求购详情（包含所有提供请求）
    public Map<String, Object> getWantDetail(Integer wantId, Integer currentUserId) {
        Want want = wantMapper.selectById(wantId);
        if (want == null) {
            throw new CustomException("500", "求购信息不存在");
        }
        List<WantProvider> providers = wantProviderMapper.selectByWantId(wantId);
        Map<String, Object> result = new HashMap<>();
        result.put("want", want);
        result.put("providers", providers);
        return result;
    }

    // 取消求购
    public void cancelWant(Integer wantId, Integer userId) {
        Want want = wantMapper.selectById(wantId);
        if (want == null) {
            throw new CustomException("500", "求购信息不存在");
        }
        if (!want.getUserId().equals(userId)) {
            throw new CustomException("403", "只能取消自己的求购");
        }
        if (want.getStatus() != 0) {
            throw new CustomException("500", "该求购已完成，无法取消");
        }
        // 将所有相关的提供请求状态改为已拒绝
        List<WantProvider> providers = wantProviderMapper.selectByWantId(wantId);
        for (WantProvider p : providers) {
            if (p.getStatus() == 0) {
                wantProviderMapper.updateStatus(p.getId(), 2);
            }
        }
        wantMapper.updateStatus(wantId, 1, null);
    }

    // 接受提供请求
    public void acceptProvider(Integer wantId, Integer providerId, Integer userId) {
        Want want = wantMapper.selectById(wantId);
        if (want == null) {
            throw new CustomException("500", "求购信息不存在");
        }
        if (!want.getUserId().equals(userId)) {
            throw new CustomException("403", "只能接受自己求购的请求");
        }
        if (want.getStatus() != 0) {
            throw new CustomException("500", "该求购已完成，无法操作");
        }
        // 将选中的请求设为已接受
        wantProviderMapper.updateStatus(providerId, 1);
        // 将其余请求设为已拒绝
        List<WantProvider> providers = wantProviderMapper.selectByWantId(wantId);
        for (WantProvider p : providers) {
            if (!p.getId().equals(providerId) && p.getStatus() == 0) {
                wantProviderMapper.updateStatus(p.getId(), 2);
            }
        }
        // 更新求购状态为已完成
        wantMapper.updateStatus(wantId, 1, providerId);
    }

    // 管理员删除求购
    public void adminDelete(Integer wantId) {
        // 删除相关的提供请求
        List<WantProvider> providers = wantProviderMapper.selectByWantId(wantId);
        for (WantProvider p : providers) {
            wantProviderMapper.deleteById(p.getId());
        }
        // 删除求购
        wantMapper.deleteById(wantId);
    }
}
