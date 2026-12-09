package com.example.demo.config;

import com.example.demo.security.JwtAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * 告诉 Spring：「每个进来的 HTTP 请求，在交给 Controller 之前，先过一遍
 * JWT 鉴权拦截器；但这几个路径除外。」
 *
 * 它是本项目唯一的配置类，自己不含任何业务逻辑，只做"接线"。
 *
 * ============================================================================
 * 一个请求的完整旅程（理解本文件的前提）
 * ============================================================================
 *
 *   浏览器
 *     │  GET /api/minishop/stalls/mine   +  请求头 Authorization: Bearer eyJhbGci...
 *     ↓
 *   Tomcat（内嵌的 Web 服务器，Spring Boot 自带）
 *     ↓
 *   DispatcherServlet（Spring MVC 的总调度器，所有请求的唯一入口）
 *     ↓
 *   ★ 拦截器 JwtAuthInterceptor.preHandle()   ←── 本文件注册的就是这一环
 *     │   验签失败就抛异常，请求到不了 Controller
 *     ↓   验签成功则放行，并把解析出的身份挂在 request 上
 *   StallController.getMyStall()
 *     ↓
 *   StallService → StallMapper → MySQL
 *     ↓
 *   Result 对象 →（Jackson 自动转成 JSON）→ 浏览器
 *
 * 拦截器的价值：鉴权这件事"每个接口都要做"，写在拦截器里一次搞定。
 * 否则每个 Controller 方法开头都得写一遍解析 token 的代码，还容易漏写
 * —— 漏写的后果是那个接口没有任何保护。
 *
 * ============================================================================
 * 语法解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ @Configuration
 *   标记"这是一个配置类"。Spring 启动时会扫描到它，执行里面的方法来完成各种设置。
 *   可以理解为：普通类是"干活的"，配置类是"安排谁来干活、按什么规矩干"的。
 *
 * ▸ implements WebMvcConfigurer
 *   WebMvcConfigurer 是 Spring MVC 提供的一个接口，里面定义了十几个方法，
 *   分别对应 Web 层的各种可定制点（拦截器、跨域、静态资源、参数解析器……）。
 *
 *   关键点：它的所有方法都是 **default 方法**（Java 8 起接口可以有默认实现）。
 *   所以实现这个接口时，不需要把十几个方法全写一遍，
 *   **只覆盖你关心的那一个就行**，其余保持框架默认行为。
 *   这里只覆盖 addInterceptors，因为只想配拦截器。
 *
 * ▸ @Override
 *   表示"这个方法是覆盖父类/接口里的同名方法"。写上它的好处是：
 *   如果方法名或参数拼错了，编译器会立刻报错，而不是默默地变成一个
 *   "新方法"然后永远不被调用。
 *
 * ▸ 构造器注入（private final + 构造器）
 *   JwtAuthInterceptor 上标了 @Component，所以 Spring 启动时已经创建好了它的实例。
 *   本类的构造器声明需要一个 JwtAuthInterceptor 参数，Spring 就会在创建本类时
 *   自动把那个实例传进来。这叫"依赖注入"。
 *
 *   为什么用构造器注入而不是 @Autowired 字段注入：
 *     1. 字段能声明成 final，创建后不可能被改掉；
 *     2. 依赖关系写在构造器签名里，一眼能看出这个类需要什么；
 *     3. 写单元测试时可以直接 new 出来并传入假对象，不需要启动整个 Spring。
 *   全项目统一用构造器注入，详见 core 后端架构文档第五章。
 *
 * ▸ addInterceptors(InterceptorRegistry registry)
 *   Spring 启动时会调用这个方法一次，并传进来一个"登记册"对象（registry）。
 *   往登记册上登记拦截器，Spring 就知道要在处理请求时调用它。
 *   这是典型的"回调"模式：不是你去调框架，是框架在合适的时机来调你。
 *
 * ▸ 链式调用（.addInterceptor(...).addPathPatterns(...).excludePathPatterns(...)）
 *   每个方法都返回对象自己，所以可以一直点下去，读起来像一句话：
 *   "登记这个拦截器，作用于这些路径，排除那些路径"。
 *
 * ▸ 路径通配符
 *   /api/*    只匹配一层，如 /api/stalls，匹配不到 /api/stalls/mine
 *   /api/**   匹配任意多层，/api/stalls 和 /api/stalls/mine 都匹配
 *   这里必须用 ** —— /api/stalls/mine 有两层。
 *
 * ============================================================================
 * 方案决策：为什么是"白名单之外全拦"
 * ============================================================================
 * 有两种写法可选：
 *
 *   A. 全拦 + 排除少数公开路径   ← 本项目采用
 *      addPathPatterns("/api/**").excludePathPatterns("/api/sessions", "/api/stalls")
 *
 *   B. 只拦明确需要登录的路径
 *      addPathPatterns("/api/stalls/mine", "/api/orders/**", ...)
 *
 * 选 A 的理由是**两种写法配漏了的后果不对等**：
 *   B 漏配 → 那个接口完全没有鉴权保护，谁都能访问，而且很难发现（功能正常）；
 *   A 漏配 → 本该公开的接口要求了 token，前端立刻报 401，马上会被发现。
 *
 * 新增接口是常态，漏配是迟早会发生的。所以要让"漏配"倒向安全的那一侧。
 * 这个取舍思路可以推广到绝大多数权限设计：默认拒绝，显式放行。
 *
 * ============================================================================
 * 两个白名单路径为什么必须放行
 * ============================================================================
 * ▸ /api/sessions（登录接口）
 *   登录是"用账号密码换 token"的过程，此时用户手里还没有 token。
 *   如果拦它，就变成"要先有 token 才能拿 token"，死锁，谁也登不上。
 *
 * ▸ /api/stalls（摊位列表）
 *   摊位信息对消费者公开。而且需求文档明确写了：后续「附近摊位发现」需求
 *   会改成免登录浏览。现在就不设门槛，免得届时又要回来改这里。
 *
 * 注意 /hello 不在 /api 前缀下，本来就不在拦截范围内，不需要排除。
 *
 * ============================================================================
 * 维护提示
 * ============================================================================
 * 以后新增接口时：
 *   · 需要登录的 → 什么都不用改，放在 /api/** 下自动就被保护了
 *   · 不需要登录的 → 必须到这里加一行排除，否则前端会收到 401
 * ============================================================================
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 由 Spring 在创建本类时注入，实例在 JwtAuthInterceptor 上的 @Component 处产生 */
    private final JwtAuthInterceptor jwtAuthInterceptor;

    public WebMvcConfig(JwtAuthInterceptor jwtAuthInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
    }

    /**
     * Spring 启动时回调一次，用于登记拦截器及其生效范围。
     *
     * @param registry 拦截器登记册，由 Spring 传入
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                // 所有 /api 开头的请求都要过鉴权（** 表示匹配任意层级）
                .addPathPatterns("/**")
                .excludePathPatterns(
//                        "/test/**",
                        // 登录接口：此时用户还没有 token，拦了就永远登不上
                        "/minishop/sessions",
                        // 摊位列表：对消费者公开，且后续需求会改成免登录浏览
                        "/minishop/stalls"
                );
    }
}
