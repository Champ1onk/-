package com.iot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    SysUser login(String username, String password);
    void register(SysUser user);
    void updateUser(SysUser user);
}
