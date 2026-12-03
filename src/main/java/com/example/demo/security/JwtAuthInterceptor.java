package com.example.demo.security;

import com.example.demo.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * 守门人。在请求到达 Controller **之前**：
 *   1. 从请求头 Authorization 里取出 token
 *   2. 交给 JwtService 验签
 *   3. 验过了 → 把解析出的身份挂到 request 上，放行
 *      没过   → 抛 401 异常，请求到不了 Controller
 *
 * 生效范围不在本文件里，而在 config/WebMvcConfig 中配置
 * （当前：拦 /api/**，排除 /api/sessions 和 /api/stalls）。
 *
 * ============================================================================
 * 它在请求链路中的位置
 * ============================================================================
 *
 *   浏览器 → Tomcat → DispatcherServlet
 *                          │
 *                          ├─ ★ 本拦截器 preHandle()
 *                          │     返回 true  → 继续
 *                          │     抛出异常   → 转交全局异常处理器，不进 Controller
 *                          ↓
 *                     Controller → Service → Mapper → MySQL
 *
 * ============================================================================
 * 语法与机制解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ implements HandlerInterceptor
 *   Spring MVC 的拦截器接口，有三个方法，全部是 default（可选实现）：
 *
 *     preHandle(req, resp, handler)   Controller 执行**前**调用
 *                                     返回 true 放行，false 中断
 *     postHandle(...)                 Controller 执行**后**、渲染视图前调用
 *     afterCompletion(...)            整个请求结束后调用（常用于清理资源）
 *
 *   本类只实现 preHandle，因为鉴权只需要在"进门时"检查一次。
 *   另外两个方法保持接口默认的空实现，不用写。
 *
 * ▸ 为什么本类"抛异常"而不是"返回 false"
 *   返回 false 只是中断请求，响应体是空的，前端拿到一个空响应，
 *   不知道发生了什么。
 *
 *   抛 BusinessException(401, "...") 则会被 GlobalExceptionHandler 接住，
 *   统一包装成 {"code":401,"message":"请先登录","data":null}
 *   —— 和所有业务错误**结构完全一致**。
 *
 *   这点对前端很关键：前端的请求层只认 Result 结构，
 *   收到结构不符的响应会报"响应结构不符合 Result"，真实原因就被掩盖了。
 *
 *   （已实测验证：拦截器里抛的异常确实能被 @RestControllerAdvice 捕获。
 *     原理是 DispatcherServlet 把 preHandle 的调用也放在了 try 块内，
 *     异常会走统一的异常解析链。）
 *
 * ▸ HttpServletRequest / HttpServletResponse
 *   来自 Servlet 规范（Java Web 的底层标准），代表"这一次 HTTP 请求/响应"。
 *   能从 request 里读请求头、参数、路径等一切原始信息。
 *
 *   注意 import 是 jakarta.servlet 而不是 javax.servlet
 *   —— Java EE 改名成 Jakarta EE 后包名变了，Spring Boot 3+ 用 jakarta。
 *   网上 Spring Boot 2 时代的老教程里是 javax，照抄会编译不过。
 *
 * ▸ request.setAttribute(名字, 值)
 *   往本次请求上"挂"一个临时数据，作用域仅限这一次请求，请求结束就没了。
 *
 *   这是拦截器把解析结果传给 Controller 的标准手段：
 *     拦截器：  request.setAttribute("currentAccount", principal)
 *     Controller：@RequestAttribute("currentAccount") AccountPrincipal me
 *
 *   为什么不用 static 变量或成员变量传：本类是**单例**（Spring 只创建一个实例），
 *   所有用户的请求共用这一个对象。如果把身份存成员变量，
 *   高并发下 A 用户的身份会被 B 用户覆盖，造成严重的越权串号 bug。
 *   挂在 request 上则天然按请求隔离。
 *
 *   （另一种常见做法是 ThreadLocal，但它必须记得在请求结束时手动清理，
 *     否则线程复用时会残留上一个请求的身份。request attribute 没这个风险，
 *     所以本项目选它。）
 *
 * ▸ Authorization 请求头的标准格式
 *     Authorization: Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiIxIn0.Qq8b4...
 *                    └──┬─┘ └────────────── token 本体 ──────────────┘
 *                   类型前缀（固定写法，注意 Bearer 后有一个空格）
 *
 *   "Bearer" 意为"持有者"，语义是"谁持有这个 token，就认为是谁"。
 *   这是 HTTP 的通用约定（RFC 6750），不是本项目自创，
 *   所以前端的请求库、Postman、curl 都按这个格式来。
 *
 *   header.substring(PREFIX.length()) 就是把 "Bearer " 这 7 个字符切掉，
 *   剩下的才是 token 本体。
 *
 * ============================================================================
 * 为什么三种失败都返回同一句"请先登录"
 * ============================================================================
 * 缺少请求头、格式不对、Bearer 后为空、签名无效、结构损坏
 * —— 全部返回 {"code":401,"message":"请先登录"}。
 *
 * 不细分的理由：
 *   1. 对用户没用。无论哪种原因，用户要做的都是"重新登录"；
 *   2. 过细的提示会给攻击者提供试探反馈，帮他判断哪一步出了问题。
 *
 * 只有"token 过期"单独给了一句「登录已过期，请重新登录」，
 * 因为那是正常使用中必然会遇到的情况（3 天后），
 * 告诉用户"是时间到了"而不是"你没登录"，体验差别很大。
 *
 * 具体技术原因（签名不符还是结构损坏）记在日志里，排查时看日志。
 * ============================================================================
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    /** 放 token 的请求头名称，HTTP 通用约定 */
    private static final String HEADER = "Authorization";

    /** token 类型前缀，注意末尾有一个空格 */
    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * 在 Controller 执行前校验 token。
     *
     * @param request  本次 HTTP 请求
     * @param response 本次 HTTP 响应（本方法不写响应体，失败一律抛异常交给全局处理器）
     * @param handler  即将执行的 Controller 方法对象，本方法不需要用它
     * @return 固定返回 true（放行）；校验失败的路径都是抛异常而非返回 false
     * @throws BusinessException code=401，token 缺失 / 格式错 / 无效 / 过期
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader(HEADER);

        // 没带头，或者不是 "Bearer " 开头
        if (header == null || !header.startsWith(PREFIX)) {
            throw new BusinessException(401, "请先登录");
        }

        // 切掉 "Bearer " 前缀，trim 掉可能的多余空格
        String token = header.substring(PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new BusinessException(401, "请先登录");
        }

        // 验签并解析。失败时 JwtService 内部抛 401，这里不用再判断
        AccountPrincipal principal = jwtService.parseToken(token);

        // 挂到本次请求上，供 Controller 用 @RequestAttribute 取用。
        // 必须挂在 request 而不是成员变量——本类是单例，多用户并发会互相覆盖
        request.setAttribute(AccountPrincipal.ATTR, principal);

        return true;
    }
}
