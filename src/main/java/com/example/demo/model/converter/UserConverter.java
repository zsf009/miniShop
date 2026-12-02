package com.example.demo.model.converter;

import com.example.demo.model.dto.UserDTO;
import com.example.demo.model.entity.User;

/**
 * User 实体与 DTO 之间的转换器。
 * 集中管理转换逻辑，避免在 Service/Controller 中散落转换代码。
 */
public class UserConverter {

    private UserConverter() {
        // 工具类，禁止实例化
    }

    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return new UserDTO(user.getId(), user.getName(), user.getEmail());
    }

    public static User toEntity(UserDTO dto) {
        if (dto == null) {
            return null;
        }
        return new User(dto.getId(), dto.getName(), dto.getEmail());
    }
}
