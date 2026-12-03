package com.example.demo;

import com.example.demo.common.BusinessException;
import com.example.demo.controller.UserController;
import com.example.demo.model.dto.UserDTO;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web 层测试：验证 Controller 路由与 Result 包装。
 *
 * 用 @WebMvcTest 而非 @SpringBootTest，只加载 Web 层，不初始化 DataSource / Flyway / MyBatis，
 * 因此不依赖本机 MySQL 是否运行。Mapper 层与迁移脚本的验证靠真实启动联调（见后端开发文档第六章）。
 */
@WebMvcTest(UserController.class)
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    /** 正常查询：HTTP 200 + code 200 + data 为数组 */
    @Test
    void getAllUsers_returnsResultWrapper() throws Exception {
        given(userService.getAllUsers())
                .willReturn(List.of(new UserDTO(1L, "张三", "zhangsan@example.com")));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("张三"));
    }

    /** 业务异常：HTTP 仍为 200，失败由 Result.code 表达 */
    @Test
    void getUserById_businessExceptionMappedToResultCode() throws Exception {
        given(userService.getUserById(99L))
                .willThrow(new BusinessException(404, "用户不存在"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("用户不存在"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /** 路径参数类型不匹配：由全局处理器转为 code 400，而非兜底的 500 */
    @Test
    void getUserById_typeMismatchMappedTo400() throws Exception {
        mockMvc.perform(get("/api/users/abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    /** 请求方法不支持：转为 code 405 */
    @Test
    void postUsers_methodNotSupportedMappedTo405() throws Exception {
        mockMvc.perform(post("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(405));
    }
}
