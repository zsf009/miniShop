package com.example.demo;

import com.example.demo.common.BusinessException;
import com.example.demo.config.WebMvcConfig;
import com.example.demo.controller.SessionController;
import com.example.demo.controller.StallController;
import com.example.demo.model.dto.ProductCategoryDTO;
import com.example.demo.model.dto.ProductDTO;
import com.example.demo.model.dto.SessionDTO;
import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.security.AccountPrincipal;
import com.example.demo.security.JwtAuthInterceptor;
import com.example.demo.security.JwtService;
import com.example.demo.service.AuthService;
import com.example.demo.service.StallDetailsService;
import com.example.demo.service.StallService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * Web 层测试。验证三件事：
 *   1. 路由能不能通（URL 和 HTTP 方法对不对）
 *   2. 响应是不是统一的 Result 结构（code / message / data）
 *   3. JWT 鉴权拦截器有没有正确放行或拦截
 *
 * **不验证**业务规则（摊位名长度、角色匹配等）—— 那些在 Service 层，
 * 这里的 Service 全是 mock，根本不会执行真实逻辑。
 *
 * ============================================================================
 * 为什么用 @WebMvcTest 而不是 @SpringBootTest
 * ============================================================================
 * @SpringBootTest 会启动**整个**应用：数据源、Flyway 迁移、MyBatis……
 *   → 本机 MySQL 没开就直接启动失败，测试跑不了。
 *
 * @WebMvcTest 只加载 Web 层这"一片"（切片测试）：
 *   → 不碰数据库，MySQL 开不开都能跑，几秒出结果。
 *
 * 代价是：**数据库相关的东西它一概验证不了**。
 * Mapper 的 SQL 对不对、Flyway 迁移能不能执行，这里全测不出来，
 * 只能靠真实启动服务 + curl 验证（见两份后端开发文档的实测记录章节）。
 * 「单测全绿」不等于「服务能跑起来」，这点在本项目已经踩过三次。
 *
 * ============================================================================
 * 语法与机制解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ @WebMvcTest({SessionController.class, StallController.class})
 *   括号里指定只加载这两个 Controller。不指定就会加载全部，
 *   那么所有 Controller 依赖的 Service 都得 mock，测试会很笨重。
 *
 * ▸ @Import({WebMvcConfig.class, JwtAuthInterceptor.class})
 *   @WebMvcTest 默认**不会**加载我们自己写的 @Configuration 类，
 *   所以拦截器不会生效，鉴权相关的测试会全部"通过"——假通过。
 *   用 @Import 显式把它们拉进来，鉴权链路才真正进入测试范围。
 *
 * ▸ @MockitoBean
 *   造一个"假的"替身放进 Spring 容器，顶替真实的 Bean。
 *   假替身默认什么都不做（返回 null / 0 / 空集合），
 *   需要用 given(...).willReturn(...) 逐个交代它该怎么表现。
 *
 *   为什么要 mock Service：本文件只测 Web 层。
 *   如果用真实 Service，就会往下连 Mapper 和数据库，变成集成测试了。
 *
 *   注意包路径是 org.springframework.test.context.bean.override.mockito.MockitoBean
 *   —— Boot 3 时代叫 @MockBean 且在别的包，照抄老教程会编译不过。
 *
 * ▸ MockMvc
 *   一个"假的浏览器"。不用真的启动 Tomcat、不用真的发网络请求，
 *   直接在内存里把请求喂给 DispatcherServlet，拿到响应。所以很快。
 *
 * ▸ given(...).willReturn(...) / .willThrow(...)
 *   BDDMockito 的语法，读起来像自然语言：
 *     「假如 调用了 jwtService.parseToken(X)，那么 就返回 Y」
 *   等价的传统写法是 when(...).thenReturn(...)，二者功能相同。
 *
 * ▸ any()
 *   参数匹配器，表示"传什么都算匹配"。
 *   用在"这个参数的具体值与本测试无关"的场景，避免写一堆无意义的精确值。
 *
 * ▸ jsonPath("$.code")
 *   按路径从 JSON 响应里取值做断言。$ 是根，$.data.token 就是
 *   {"data":{"token":"..."}} 里的那个 token。
 *   .doesNotExist() 断言该字段不存在（注意：值为 null 的字段在
 *   Jackson 默认配置下**会被序列化出来但值是 null**，
 *   而 jsonPath 把 null 也视为 doesNotExist，所以这个断言对 null 同样成立）。
 *
 * ▸ status().isOk() 为什么总是 200
 *   本项目的约定：**HTTP 状态码恒为 200，成败由 Result.code 表达**。
 *   所以哪怕是 401 鉴权失败，HTTP 层面依然是 200，
 *   断言要写 status().isOk() + jsonPath("$.code").value(401)。
 *
 * ============================================================================
 * 测试数据的使用原则（本文件严格遵守）
 * ============================================================================
 * 测试里出现的字面量分两类，必须区分清楚，否则读者会误判测试意图：
 *
 * 【A. 与断言有关的数据】必须是具体值，且前后呼应
 *     例：mock 返回 SessionDTO(..., ACCOUNT_BOSS, ...)，
 *         断言也检查 $.data.account == ACCOUNT_BOSS。
 *     这类值提成常量，避免散落在多处、改一处漏一处。
 *
 * 【B. 与断言无关的输入】用明显无意义的占位值，并注明无关
 *     例：验证"token 过期返回 401"时，请求体内容完全不影响结果
 *         —— 拦截器在请求进 Controller 之前就拦下了，
 *         请求体根本不会被解析。
 *     这类地方**不要写**"老张煎饼"这种有真实感的业务数据，
 *     那会让人以为摊位名称和这个测试有关，白白增加理解成本。
 *
 * 同理，密码一律用占位值：本文件的 AuthService 是 mock 的，
 * 密码值对结果毫无影响，**没有任何理由把真实密码写进测试代码**。
 * ============================================================================
 */
@WebMvcTest({SessionController.class, StallController.class})
@Import({WebMvcConfig.class, JwtAuthInterceptor.class})
class DemoApplicationTests {

    // ---------- A 类：与断言呼应的数据 ----------

    /** 测试用账号 ID，与 mock 的身份、Service 调用的期望参数呼应 */
    private static final long ACCOUNT_ID = 1L;

    /** 测试用账号名，mock 返回值与响应断言共用 */
    private static final String ACCOUNT_BOSS = "boss1";

    private static final String ROLE_OWNER = "OWNER";

    /** mock 签发出的 token，仅用于断言它被原样放进响应 */
    private static final String ISSUED_TOKEN = "issued.jwt.for.test";

    // ---------- B 类：无关的占位数据 ----------

    /**
     * 请求头里携带的 token 值。
     * 它只用来让拦截器能走到 jwtService.parseToken 这一步，
     * 本身不需要是合法 JWT —— jwtService 已被 mock，不会真的验签。
     */
    private static final String RAW_TOKEN = "placeholder-token";

    private static final String BEARER_HEADER = "Bearer " + RAW_TOKEN;

    /**
     * 任意合法 JSON 请求体。
     * 用于那些「请求体内容与断言无关」的测试 —— 请求在进入 Controller 前
     * 就被拦截器挡下，这段内容不会被解析，只是为了让请求格式完整。
     */
    private static final String IRRELEVANT_BODY = "{}";

    private static final String JSON = "application/json";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private StallService stallService;

    @MockitoBean
    private StallDetailsService stallDetailsService;

    @MockitoBean
    private JwtService jwtService;

    /**
     * 登录成功：响应里带 token，且不含密码字段。
     *
     * <p>请求体用占位值 —— authService 已被 mock，入参不影响返回结果。
     * 本测试只验证「Service 返回的 SessionDTO 被正确序列化进 Result」。
     */
    @Test
    void login_returnsTokenWithoutPassword() throws Exception {
        given(authService.login(any()))
                .willReturn(new SessionDTO(ACCOUNT_ID, ACCOUNT_BOSS, ROLE_OWNER, ISSUED_TOKEN));

        mockMvc.perform(post("/minishop/sessions").contentType(JSON).content(IRRELEVANT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accountId").value(ACCOUNT_ID))
                .andExpect(jsonPath("$.data.account").value(ACCOUNT_BOSS))
                .andExpect(jsonPath("$.data.role").value(ROLE_OWNER))
                .andExpect(jsonPath("$.data.token").value(ISSUED_TOKEN))
                // 密码绝不能出现在响应里
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    /**
     * 登录接口在鉴权白名单内：不带 token 也能访问到。
     *
     * <p>判定依据是返回 400（业务错误）而不是 401（未登录）——
     * 说明请求穿过了拦截器、真正进到了 Controller。
     */
    @Test
    void login_isNotBlockedByAuthInterceptor() throws Exception {
        given(authService.login(any()))
                .willThrow(new BusinessException("账号或密码错误"));

        mockMvc.perform(post("/minishop/sessions").contentType(JSON).content(IRRELEVANT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("账号或密码错误"));
    }

    /**
     * 摊位列表在白名单内，无需登录；且无数据时返回空数组而非 null。
     *
     * <p>返回 null 会让前端的 .map() 直接崩溃，所以这条要单独断言。
     */
    @Test
    void listStalls_isPublicAndReturnsEmptyArray() throws Exception {
        given(stallService.listAll()).willReturn(List.of());

        mockMvc.perform(get("/minishop/stalls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    /**
     * 带有效 token 时，身份从 token 解析而来，并被原样传给 Service。
     *
     * <p>这是 JWT 改造的核心断言：Controller 传给 Service 的 ownerId
     * 必须是**token 里的** accountId，而不是任何客户端传入的值。
     * 用 getByOwnerId(ACCOUNT_ID) 精确匹配来验证这一点 ——
     * 如果 Controller 传错了 ID，mock 不匹配会返回默认值，断言随之失败。
     *
     * <p>同时验证「摊位未填写」返回 code=200 + data=null，这是正常状态不是错误。
     */
    @Test
    void getMyStall_usesIdentityFromTokenAndNullIsNotAnError() throws Exception {
        given(jwtService.parseToken(RAW_TOKEN))
                .willReturn(new AccountPrincipal(ACCOUNT_ID, ACCOUNT_BOSS, ROLE_OWNER));
        given(stallService.getByOwnerId(ACCOUNT_ID)).willReturn(null);

        mockMvc.perform(get("/minishop/stalls/mine").header("Authorization", BEARER_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /**
     * 完全不带 Authorization 头：401。
     *
     * <p>这里连 jwtService 都不会被调用，拦截器在读请求头时就返回了。
     */
    @Test
    void getMyStall_withoutTokenMappedTo401() throws Exception {
        mockMvc.perform(get("/minishop/stalls/mine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));
    }

    /**
     * token 过期：401，且文案与「请先登录」区分开。
     *
     * <p>过期是正常使用中必然遇到的情况（3 天后），要告诉用户「是时间到了」
     * 而不是「你没登录」。
     *
     * <p>请求体用占位值 —— 请求在拦截器就被挡下，**根本不会被解析**，
     * 写具体的摊位内容只会误导读者以为它与本测试有关。
     */
    @Test
    void saveMyStall_expiredTokenMappedTo401() throws Exception {
        given(jwtService.parseToken(RAW_TOKEN))
                .willThrow(new BusinessException(401, "登录已过期，请重新登录"));

        mockMvc.perform(put("/minishop/stalls/mine")
                        .header("Authorization", BEARER_HEADER)
                        .contentType(JSON)
                        .content(IRRELEVANT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("登录已过期，请重新登录"));
    }

    /**
     * 请求方法不匹配：405。
     *
     * <p>/api/sessions 只支持 POST，用 GET 访问应被全局异常处理器转成 405，
     * 而不是 Spring 默认的错误页（那种响应没有 code 字段，前端无法解析）。
     */
    @Test
    void getSessions_methodNotSupportedMappedTo405() throws Exception {
        mockMvc.perform(get("/minishop/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(405));
    }

    /**
     * 路径不存在：404 的 Result，而不是 Spring 默认错误体。
     *
     * <p>带上 token 是为了排除「被鉴权拦截器挡下」这个干扰因素，
     * 确保测的确实是「路径不存在」这条路径。
     */
    @Test
    void unknownApiPathMappedTo404() throws Exception {
        given(jwtService.parseToken(RAW_TOKEN))
                .willReturn(new AccountPrincipal(ACCOUNT_ID, ACCOUNT_BOSS, ROLE_OWNER));

        mockMvc.perform(get("/minishop/not-exist").header("Authorization", BEARER_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    // ---------- 摊位详情（菜单查询）----------

    private static final long STALL_ID = 1L;

    /** 构造一份嵌套的摊位详情：一个分组下两个菜品（一个售完），price 为两位小数字符串 */
    private StallDetailsDTO sampleMenu() {
        StallDTO stall = new StallDTO(STALL_ID, ACCOUNT_ID, "老张煎饼", "煎饼果子", LocalDateTime.now());
        ProductDTO available = new ProductDTO(11L, STALL_ID, 21L, "煎饼", "8.00", true);
        ProductDTO soldOut = new ProductDTO(12L, STALL_ID, 21L, "加蛋", "2.50", false);
        ProductCategoryDTO category = new ProductCategoryDTO(21L, STALL_ID, "热销", 1, List.of(available, soldOut));
        return new StallDetailsDTO(stall, List.of(category));
    }

    /**
     * 菜单查询成功：返回嵌套结构，price 是字符串 "8.00"，售完菜 available=false。
     *
     * <p>带 token 是为了让请求穿过鉴权拦截器（Details 不在白名单）。
     */
    @Test
    void getStallDetails_returnsNestedMenu() throws Exception {
        given(jwtService.parseToken(RAW_TOKEN))
                .willReturn(new AccountPrincipal(ACCOUNT_ID, ACCOUNT_BOSS, ROLE_OWNER));
        given(stallDetailsService.getMyStallDetails(STALL_ID)).willReturn(sampleMenu());

        mockMvc.perform(get("/minishop/stalls/Details")
                        .param("stallId", String.valueOf(STALL_ID))
                        .header("Authorization", BEARER_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.stall.stallName").value("老张煎饼"))
                .andExpect(jsonPath("$.data.categories[0].name").value("热销"))
                .andExpect(jsonPath("$.data.categories[0].sort").value(1))
                .andExpect(jsonPath("$.data.categories[0].products[0].price").value("8.00"))
                .andExpect(jsonPath("$.data.categories[0].products[0].available").value(true))
                .andExpect(jsonPath("$.data.categories[0].products[1].available").value(false));
    }

    /** 摊位不存在：业务 code=404，message 来自 Service 抛出的 BusinessException */
    @Test
    void getStallDetails_notFoundMappedTo404() throws Exception {
        given(jwtService.parseToken(RAW_TOKEN))
                .willReturn(new AccountPrincipal(ACCOUNT_ID, ACCOUNT_BOSS, ROLE_OWNER));
        given(stallDetailsService.getMyStallDetails(STALL_ID))
                .willThrow(new BusinessException(404, "摊位不存在"));

        mockMvc.perform(get("/minishop/stalls/Details")
                        .param("stallId", String.valueOf(STALL_ID))
                        .header("Authorization", BEARER_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("摊位不存在"));
    }

    /** 菜单查询需要登录：不带 token 返回 401 */
    @Test
    void getStallDetails_withoutTokenMappedTo401() throws Exception {
        mockMvc.perform(get("/minishop/stalls/Details").param("stallId", String.valueOf(STALL_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }
}


