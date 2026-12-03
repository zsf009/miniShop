package com.example.demo.model.converter;

import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.entity.Stall;

/**
 * Stall 实体与 DTO 之间的转换器。
 * 集中管理转换逻辑，避免在 Service/Controller 中散落转换代码。
 */
public class StallConverter {

    private StallConverter() {
        // 工具类，禁止实例化
    }

    /**
     * 实体转 DTO。
     * createdAt 不对外暴露，列表排序只依赖 updatedAt。
     *
     * @param stall 摊位实体，为 null 时返回 null（表示老板尚未填写摊位信息）
     */
    public static StallDTO toDTO(Stall stall) {
        if (stall == null) {
            return null;
        }
        return new StallDTO(
                stall.getId(),
                stall.getOwnerId(),
                stall.getStallName(),
                stall.getMainBusiness(),
                stall.getUpdatedAt()
        );
    }

    /**
     * DTO 转实体。
     * 时间字段由数据库生成，不在此赋值。
     *
     * @param dto 摊位 DTO，为 null 时返回 null
     */
    public static Stall toEntity(StallDTO dto) {
        if (dto == null) {
            return null;
        }
        Stall stall = new Stall();
        stall.setId(dto.getId());
        stall.setOwnerId(dto.getOwnerId());
        stall.setStallName(dto.getStallName());
        stall.setMainBusiness(dto.getMainBusiness());
        return stall;
    }
}
