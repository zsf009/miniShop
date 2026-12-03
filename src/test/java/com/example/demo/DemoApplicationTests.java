package com.example.demo;

import com.example.demo.common.BusinessException;
import com.example.demo.controller.SessionController;
import com.example.demo.controller.StallController;
import com.example.demo.model.dto.SessionDTO;
import com.example.demo.service.AuthService;
import com.example.demo.service.StallService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web 层测试：验证 Controller 路由与 Result 包装。
 *
 * <p>用 @WebMvcTest 而非 @SpringBootTest，只加载 Web 层，不初始化 DataSource / Flyway / MyBatis，
 * 因此不依赖本机 MySQL 是否运行。Mapper 层与迁移脚本的验证靠真实启动联调
 * （见 MS-1-00 / MS-1-01 后端开发文档的实测记录章节）。
 *
 * <p>类名沿用脚手架的 DemoApplicationTests，实际内容是 Web 层切片测试，与启动类无关。
 */
@WebMvcTest({SessionController.class, StallController.class})
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private StallService stallService;

    /** 正常返回：HTTP 200 + code 200 + data 为对象，且不含密码字段 */
    @Test
    void login_returnsResultWrapperWithoutPassword() throws Exception {
        given(authService.login(any()))
                .willReturn(new SessionDTO(1L, "boss1", "OWNER"));

        mockMvc.perform(post("/api/sessions")
                        .contentType("application/json")
                        .content("{\"account\":\"boss1\",\"password\":\"123456\",\"role\":\"OWNER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accountId").value(1))
                .andExpect(jsonPath("$.data.account").value("boss1"))
                .andExpect(jsonPath("$.data.role").value("OWNER"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    /** 业务异常：HTTP 仍为 200，失败由 Result.code 表达 */
    @Test
    void login_businessExceptionMappedToResultCode() throws Exception {
        given(authService.login(any()))
                .willThrow(new BusinessException("账号或密码错误"));

        mockMvc.perform(post("/api/sessions")
                        .contentType("application/json")
                        .content("{\"account\":\"boss1\",\"password\":\"wrong\",\"role\":\"OWNER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("账号或密码错误"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /** 空列表返回 []，不是 null */
    @Test
    void listStalls_returnsEmptyArrayNotNull() throws Exception {
        given(stallService.listAll()).willReturn(List.of());

        mockMvc.perform(get("/api/stalls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    /** 摊位未填写时 data 为 null，仍是 code 200 而非 404 */
    @Test
    void getOwnerStall_nullDataIsNotAnError() throws Exception {
        given(stallService.getByOwnerId(1L)).willReturn(null);

        mockMvc.perform(get("/api/owners/1/stall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /** 路径参数类型不匹配：由全局处理器转为 code 400，而非兜底的 500 */
    @Test
    void getOwnerStall_typeMismatchMappedTo400() throws Exception {
        mockMvc.perform(get("/api/owners/abc/stall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    /** 请求方法不支持：转为 code 405 */
    @Test
    void getSessions_methodNotSupportedMappedTo405() throws Exception {
        mockMvc.perform(get("/api/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(405));
    }
}
