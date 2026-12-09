package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.model.dto.StallSaveRequest;
import com.example.demo.security.AccountPrincipal;
import com.example.demo.service.StallDetailsService;
import com.example.demo.service.StallService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * 摊位相关的三个 HTTP 接口：
 *
 *   GET  /api/stalls        摊位列表（消费者看，**无需登录**）
 *   GET  /api/stalls/mine   查自己的摊位（老板看，需登录）
 *   PUT  /api/stalls/mine   保存自己的摊位（老板改，需登录）
 *
 * ============================================================================
 * Controller 这一层的职责边界（项目硬性约定）
 * ============================================================================
 * 只做三件事：
 *   1. 接收参数
 *   2. 调用一个 Service 方法
 *   3. 用 Result 包装返回
 *
 * **不做**的事（看下面方法体，每个都只有一行就是这个原因）：
 *   ✗ 不写业务判断（"摊位名能不能为空"是业务规则，归 Service）
 *   ✗ 不写 try-catch（异常统一由 common/GlobalExceptionHandler 处理）
 *   ✗ 不直接注入 Mapper（必须经 Service，否则业务逻辑会散到 Controller）
 *   ✗ 不返回 Entity（只返回 DTO，避免数据库字段直接暴露给前端）
 *
 * 为什么卡这么死：Controller 一旦开始写业务逻辑，同一个规则就会在
 * 多个接口里各写一份，改的时候必漏一处。规则只在 Service 存一份才改得动。
 *
 * ============================================================================
 * 身份从哪来（本文件最关键的一点）
 * ============================================================================
 * /mine 两个接口的"我"是谁，**不是前端告诉我们的**。
 *
 * 流程：
 *   前端请求头带 Authorization: Bearer <token>
 *     → JwtAuthInterceptor 验签，解析出 AccountPrincipal，挂到 request 上
 *       → 本类用 @RequestAttribute 取出来
 *
 * 所以路径里没有 ownerId，接口是"我的摊位"语义。
 *
 * 【改造前的做法与它的问题】
 *   以前是 GET /api/owners/{ownerId}/stall，前端把登录时拿到的 accountId
 *   填进路径。后端完全信任这个数字 —— 把 1 改成 2 就读写了别人的摊位。
 *   PUT 更严重，是越权**写**。
 *
 *   现在身份来自服务端签名的 token，客户端改不动（改了签名对不上，直接 401）。
 *
 * ============================================================================
 * 注解语法解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ @RestController
 *   = @Controller + @ResponseBody
 *   作用：这个类的每个方法的返回值，都自动被 Jackson 转成 JSON 写进响应体。
 *   所以方法里 return 一个 Result 对象，前端收到的就是 JSON 字符串。
 *
 *   对比：如果只写 @Controller（不带 Rest），返回的 String 会被当成
 *   "视图名"去找 HTML 模板文件。本项目是纯接口服务，不渲染页面，所以用 Rest 版。
 *
 * ▸ @RequestMapping("/api/stalls")
 *   标在**类**上，给本类所有接口加统一的路径前缀。
 *   类上写了 /api/stalls，方法上再写 /mine，最终路径就是 /api/stalls/mine。
 *   方法上不写路径（如下面的 listStalls），路径就是类前缀本身 /api/stalls。
 *
 * ▸ @GetMapping / @PutMapping
 *   限定这个方法响应哪种 HTTP 方法。HTTP 方法的语义约定：
 *     GET     查询，不改数据，可以反复调
 *     POST    新建
 *     PUT     整体更新（本项目保存摊位用它：有则覆盖、无则创建）
 *     DELETE  删除
 *   方法用错了语义，前端和测试都会误判接口行为，所以不能随意选。
 *
 *   如果请求方法不匹配（如对 /api/stalls 发 POST），
 *   会被全局异常处理器转成 {"code":405,"message":"请求方法不支持"}。
 *
 * ▸ @RequestAttribute(AccountPrincipal.ATTR) AccountPrincipal me
 *   从 request 的"附加数据"里取值，注入成方法参数。
 *   这个值是拦截器放进去的（见 JwtAuthInterceptor）。
 *
 *   这是 Spring 内置注解 —— 所以本项目**不需要**自定义注解
 *   和 ArgumentResolver 来传身份，少两个文件、少两个概念。
 *
 *   注意：如果拦截器没放值（比如路径被误配进了白名单），
 *   这里取不到会直接报错。这是好事——配置错了立刻暴露，不会悄悄放过。
 *
 * ▸ @RequestBody StallSaveRequest request
 *   把请求体里的 JSON 自动转成 Java 对象（Jackson 完成）。
 *   前端发 {"stallName":"老张煎饼","mainBusiness":"煎饼果子"}，
 *   Spring 就 new 一个 StallSaveRequest 并按字段名填进去。
 *
 *   要求：JSON 的字段名必须和 Java 类的字段名一致，
 *   且该类必须有无参构造器和 setter（Jackson 靠它们填值）。
 *
 * ▸ Result<List<StallDTO>> 这种尖括号嵌套
 *   泛型。Result<T> 是统一响应外壳，T 是里面 data 的实际类型。
 *     Result<StallDTO>        →  {"code":200,"data":{...},"message":"success"}
 *     Result<List<StallDTO>>  →  {"code":200,"data":[{...},{...}],"message":"success"}
 *   写清泛型的好处是编译器能帮你检查类型，前端也能从签名看出 data 的结构。
 *
 * ============================================================================
 * 两个容易误解的返回约定
 * ============================================================================
 * ▸ GET /api/stalls/mine 在摊位未填写时返回 code=200 且 data=null
 *   "还没填摊位"是正常状态，不是错误，所以**不能用 404**。
 *   本项目的 404 只表示"账号不存在"。前端拿到 null 就显示引导填写的空表单。
 *
 * ▸ GET /api/stalls 没有数据时返回 [] 而不是 null
 *   前端会直接对返回值做 .map() 渲染列表，null 会让前端崩溃。
 *   空数组则天然渲染成空列表。
 *
 * ============================================================================
 * 为什么 /api/stalls 不需要登录
 * ============================================================================
 * 摊位信息对消费者公开。它在 config/WebMvcConfig 的鉴权白名单里。
 * 需求文档也明确写了后续「附近摊位发现」会改成免登录浏览，
 * 现在就不设门槛，免得届时再回来改鉴权配置。
 * ============================================================================
 */
@RestController
@RequestMapping("/minishop/stalls")
public class StallController {

    private final StallService stallService;
    private final StallDetailsService stallDetailsService;

    /** 构造器注入：Spring 自动把 StallService 的实例传进来 */
    public StallController(StallService stallService, StallDetailsService stallDetailsService) {
        this.stallService = stallService;
        this.stallDetailsService = stallDetailsService;
    }

    /**
     * 查询摊位列表，按更新时间倒序（最近改过的排最前）。
     *
     * <p>无需登录。无数据时 data 为空数组 {@code []}，不是 null。
     *
     * <p>GET /api/stalls
     */
    @GetMapping
    public Result<List<StallDTO>> listStalls() {
        return Result.success(stallService.listAll());
    }

    /**
     * 查询当前登录老板自己的摊位。
     *
     * <p>摊位尚未填写时返回 {@code code=200} + {@code data=null}
     * —— 这是正常状态而非错误，前端据此显示引导填写的空表单。
     *
     * <p>GET /api/stalls/mine
     *
     * @param me 当前登录身份，由 JwtAuthInterceptor 从 token 解析后放入 request
     */
    @GetMapping("/mine")
    public Result<StallDTO> getMyStall(@RequestAttribute(AccountPrincipal.ATTR) AccountPrincipal me) {
        return Result.success(stallService.getByOwnerId(me.getAccountId()));
    }

    /**
     * 保存当前登录老板自己的摊位信息，不存在则创建、已存在则覆盖。
     *
     * <p>返回从数据库重新读出的最新值（含真实的 updatedAt，前端列表排序依赖它）。
     *
     * <p>PUT /api/stalls/mine
     *
     * @param me      当前登录身份，来自 token，客户端无法伪造
     * @param request 摊位信息，两项都必填，校验在 Service 层
     */
    @PutMapping("/mine")
    public Result<StallDTO> saveMyStall(@RequestAttribute(AccountPrincipal.ATTR) AccountPrincipal me,
                                        @RequestBody StallSaveRequest request) {
        return Result.success(stallService.save(me.getAccountId(), request));
    }

    /**
     * 查询当前登录老板自己的摊位详情。
     *
     * <p>GET /api/stalls/Details?id=123
     *
     * @param me 当前登录身份，来自 JwtAuthInterceptor 从 token 解析后放入 request
     * @param stallId 摊位 ID，必填
     */
    @GetMapping("/Details")
    public Result<StallDetailsDTO> getMyStallDetails(@RequestAttribute(AccountPrincipal.ATTR) AccountPrincipal me, @RequestParam Long stallId) {
        System.out.println(stallId);
            return Result.success(stallDetailsService.getMyStallDetails(stallId));
    }
}
