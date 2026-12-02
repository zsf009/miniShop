package com.example.demo.service;

import com.example.demo.model.dto.UserDTO;

import java.util.List;

/**
 * 用户 Service 接口。
 * 定义业务方法签名，具体实现在 impl 包中。
 * 面向接口编程，方便后续切换实现或 mock 测试。
 */
public interface UserService {

    /**
     * 查询所有用户
     */
    List<UserDTO> getAllUsers();

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户信息，不存在时抛出 BusinessException
     */
    UserDTO getUserById(Long id);
}
