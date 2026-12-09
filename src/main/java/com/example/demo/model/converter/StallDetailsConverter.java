package com.example.demo.model.converter;

import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.model.entity.StallDetails;

/**
 * Stall 实体与 DTO 之间的转换器。
 * 集中管理转换逻辑，避免在 Service/Controller 中散落转换代码。
 */
public class StallDetailsConverter {

    private StallDetailsConverter() {
        // 工具类，禁止实例化
    }

    /**
     * 实体转 DTO。
     * createdAt 不对外暴露，列表排序只依赖 updatedAt。
     *
     * @param StallDetailsDTO 摊位实体，为 null 时返回 null（表示老板尚未填写摊位信息）
     */
    public static StallDetailsDTO toDTO(StallDetails stallDetails) {
        if (stallDetails == null) {
            return null;
        }
        return new StallDetailsDTO(
                               stallDetails.getId(),
                stallDetails.getStallId(),
                stallDetails.getCategoryId(),
                stallDetails.getStallName(),
                stallDetails.getDescription(),
                stallDetails.getPrice(),
                stallDetails.getSortOrder(),
                stallDetails.getStatus(),
                stallDetails.getCreatedAt(),
                stallDetails.getUpdatedAt()
        );
    }

    /**
     * DTO 转实体。
     * 时间字段由数据库生成，不在此赋值。
     *
     * @param dto 摊位 DTO，为 null 时返回 null
     */
    public static StallDetails toEntity(StallDetailsDTO dto) {
        if (dto == null) {
            return null;
        }
        StallDetails stallDetails = new StallDetails();
        stallDetails.setId(dto.getId());
        stallDetails.setStallId(dto.getStallId());
        stallDetails.setCategoryId(dto.getCategoryId());
        stallDetails.setStallName(dto.getStallName());
        stallDetails.setDescription(dto.getDescription());
        stallDetails.setPrice(dto.getPrice());
        stallDetails.setSortOrder(dto.getSortOrder());
        stallDetails.setStatus(dto.getStatus());
        return stallDetails;
    }
}