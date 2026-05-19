package com.iot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.BusinessException;
import com.iot.entity.DeviceBinding;
import com.iot.mapper.DeviceBindingMapper;
import com.iot.service.DeviceBindingService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DeviceBindingServiceImpl extends ServiceImpl<DeviceBindingMapper, DeviceBinding> implements DeviceBindingService {

    @Override
    public IPage<DeviceBinding> pageWithInfo(Page<DeviceBinding> page) {
        return baseMapper.selectPageWithInfo(page);
    }

    @Override
    public IPage<DeviceBinding> pageByUser(Page<DeviceBinding> page, Long userId) {
        return baseMapper.selectPageByUserId(page, userId);
    }

    @Override
    public DeviceBinding apply(DeviceBinding binding) {
        binding.setStatus("pending");
        binding.setApplyTime(LocalDateTime.now());
        save(binding);
        return binding;
    }

    @Override
    public void approve(Long id, Long approverId) {
        DeviceBinding binding = getById(id);
        if (binding == null) {
            throw new BusinessException("绑定记录不存在");
        }
        binding.setStatus("approved");
        binding.setApproverId(approverId);
        binding.setApproveTime(LocalDateTime.now());
        updateById(binding);
    }

    @Override
    public void reject(Long id, Long approverId) {
        DeviceBinding binding = getById(id);
        if (binding == null) {
            throw new BusinessException("绑定记录不存在");
        }
        binding.setStatus("rejected");
        binding.setApproverId(approverId);
        binding.setApproveTime(LocalDateTime.now());
        updateById(binding);
    }
}
