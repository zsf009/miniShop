package com.example.demo.security;

import com.example.demo.common.BusinessException;
import com.example.demo.model.entity.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * 两个能力：
 *   1. issueToken(账号) → 生成一个 token 字符串（登录成功时调用）
 *   2. parseToken(token) → 验证真伪并取出里面的身份（每个请求进来时调用）
 *
 * 它是纯技术组件，不含业务规则（"谁能干什么"那种判断在 Service 层）。
 *
 * ============================================================================
 * 先理解：JWT 到底是什么
 * ============================================================================
 * JWT = JSON Web Token，是一个由圆点分成三段的长字符串：
 *
 *   eyJhbGciOiJIUzM4NCJ9 . eyJzdWIiOiIxIiwicm9sZSI6Ik9XTkVSIn0 . Qq8b4SosECER...
 *   └──── 第1段 ────┘   └────────── 第2段 ──────────┘   └── 第3段 ──┘
 *        header                   payload                 signature
 *         头部                     载荷                      签名
 *
 * ▸ 第1段 header：说明用了什么签名算法，如 {"alg":"HS384"}
 * ▸ 第2段 payload：真正的数据，如 {"sub":"1","account":"boss1","role":"OWNER","exp":...}
 * ▸ 第3段 signature：用服务端密钥对前两段算出来的"防伪码"
 *
 * 【关键认知 1：前两段不是加密，只是 Base64 编码】
 *   Base64 是一种编码，不是加密，任何人拿到 token 都能解开看内容。
 *   你可以把 token 粘到 https://jwt.io 上，payload 立刻明文显示。
 *   所以 payload 里**绝对不能放密码或任何敏感信息**。
 *
 * 【关键认知 2：防篡改靠的是签名，不是"看不懂"】
 *   既然谁都能解开，那改掉 role 从 CUSTOMER 变 OWNER 不就越权了？
 *   改不了。因为第3段签名是用**只有服务端知道的密钥**算出来的：
 *     签名 = HMAC(密钥, header + "." + payload)
 *   攻击者改了 payload，就必须重算签名，但他没有密钥，算不出来。
 *   服务端验签时自己重算一遍，对不上就拒绝。
 *   （本项目已实测：把 payload 里的 sub 从 1 改成 2，请求返回 401）
 *
 * 【关键认知 3：为什么服务端不用存任何东西】
 *   传统 Session 方案：服务端内存里存一份"会话表"，记录谁登录了。
 *   → 服务器一重启，内存清空，所有人都被强制登出。
 *
 *   JWT 方案：服务端只存一个密钥，不记录"谁登录了"。
 *   token 本身就带着身份信息和防伪签名，服务端收到后现场验证即可。
 *   → 服务器重启不影响任何人，因为本来就没存状态。
 *   这正是需求「后台服务重启不影响登录状态」要的效果。
 *
 * ============================================================================
 * 语法解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ @Component
 *   告诉 Spring："启动时请创建一个这个类的实例，放进容器管起来。"
 *   之后别的类只要在构造器里声明需要 JwtService，Spring 就会把它递过去。
 *
 *   @Component 是最基础的那个，另外几个都是它的"特化版"，各自带了额外行为：
 *     @Component   通用组件（本类属于这种：技术工具，不是业务）
 *     @Service     业务逻辑层。目前与 @Component 行为一致，纯语义标注
 *     @Repository  持久层。**额外带异常转换**：把各种数据库厂商的原始异常
 *                  统一转成 Spring 的 DataAccessException 体系
 *     @Controller  Web 层。**会被 Spring MVC 识别**并扫描其中的
 *                  @GetMapping 等注解来建立 URL 映射，换成 @Component 就不生效了
 *
 *   所以不能随便互换 —— 只有 @Service 和 @Component 目前可以互换，
 *   但仍应按语义选，让人一眼看出这个类属于哪一层。
 *
 * ▸ @Value("${minishop.jwt.secret}")
 *   从 application.properties 里读配置值，注入到构造器参数。
 *   ${...} 是占位符语法。配置文件里写的是：
 *     minishop.jwt.secret=${JWT_SECRET:默认值}
 *   这是嵌套占位符，含义是"优先读环境变量 JWT_SECRET，读不到就用默认值"。
 *
 *   为什么密钥不直接写在代码里：写在代码里就会被提交进 Git，
 *   任何能看到仓库的人都能伪造任意身份的 token。
 *
 * ▸ private static final Logger log = LoggerFactory.getLogger(本类.class)
 *   声明日志对象。拆解这行：
 *     static —— 属于类而非对象，全类共用一个，不会每次 new 都创建
 *     final  —— 只能赋值一次
 *     getLogger(JwtService.class) —— 传入当前类，日志里会显示类名便于定位
 *   日志分级：log.warn 可疑但可处理（如 token 过期），log.error 系统故障。
 *
 * ▸ SecretKey（来自 javax.crypto）
 *   密钥对象。注意这里**不是直接用字符串当密钥**，而是先转成规范的密钥对象：
 *     Keys.hmacShaKeyFor(字节数组)
 *   jjwt 要求这么做，因为它要检查密钥强度是否满足算法要求。
 *
 * ▸ Instant / Duration（Java 8 时间 API）
 *   Instant  —— 一个时间点（精确到纳秒的时间戳）
 *   Duration —— 一段时长，如 Duration.ofDays(3) 表示 3 天
 *   now.plus(ttl) —— 当前时间 + 3 天 = 过期时间
 *
 *   Date.from(instant) 是把新 API 转成老的 java.util.Date，
 *   因为 jjwt 的接口要求 Date 类型。新代码里不要主动用 Date。
 *
 * ▸ 链式调用 Jwts.builder().subject(..).claim(..).signWith(key).compact()
 *   构建者（Builder）模式：一步步往上搭，最后 compact() 收尾产出字符串。
 *   每个方法都返回 builder 自己，所以能一直点下去。
 *
 * ▸ try / catch 捕获多种异常
 *   catch (JwtException | IllegalArgumentException e)
 *   这个竖线语法表示"这两种异常都走同一段处理代码"，避免写两遍。
 *
 *   注意异常的捕获顺序：ExpiredJwtException 必须写在 JwtException 前面。
 *   因为 ExpiredJwtException 是 JwtException 的子类，
 *   如果父类写在前面，就会先被父类的 catch 接住，永远进不到子类分支。
 *
 * ============================================================================
 * 本项目的具体方案
 * ============================================================================
 * ▸ 签名算法：HMAC，**具体型号由密钥长度自动决定**
 *   jjwt 的 signWith(key) 会按密钥强度自动选最强的：
 *     密钥 >= 64 字节 → HS512
 *     密钥 >= 48 字节 → HS384
 *     密钥 >= 32 字节 → HS256
 *   当前默认密钥 56 字节，所以**实际签发的是 HS384**。
 *
 * ▸ 验签用 verifyWith(key) 而不是信任 header 里的 alg
 *   这点很重要。如果验签时读 token 自己 header 里写的算法，
 *   攻击者可以把 alg 改成 "none"（表示无签名）来绕过校验
 *   —— 这是 JWT 最著名的历史漏洞。verifyWith 强制用服务端密钥和
 *   对应算法族校验，不受 header 影响。
 *
 * ▸ 有效期 3 天（由用户指定）
 *   可用环境变量 JWT_TTL_DAYS 覆盖，联调时可以调成 0 来验证过期行为。
 *
 * ▸ 密钥长度在**启动期**校验，不足 32 字节直接启动失败
 *   为什么不等用到时再报错：配置错误要尽早、尽响地暴露。
 *   如果放到第一次登录时才抛异常，可能上线几小时后才被发现。
 *   这叫 fail-fast（快速失败）原则。
 *
 * ============================================================================
 * ⚠️ 三个固有限制（无状态方案的代价，不是 bug）
 * ============================================================================
 * 1. **token 无法主动吊销。**
 *    "退出登录"只是前端把 token 删掉，服务端那枚 token 在到期前依然有效
 *    —— 服务端没有任何记录，无从作废。如果 token 在退出前已被复制走，
 *    对方还能继续用，直到 3 天过期。
 *    要做到"退出即失效"需要维护一份黑名单（Redis 或数据库表），
 *    但那就重新引入了服务端状态，抵消了无状态的收益。本期不做。
 *
 * 2. **改密码 / 改角色不会使已签发的 token 失效。**
 *    token 里的 role 是签发那一刻的快照。本期账号固定不可改，暂不触发；
 *    将来支持改角色时必须一并处理（常见做法：加版本号 claim）。
 *
 * 3. **密钥泄露等于任何人都能伪造任意身份。**
 *    密钥是整套方案的唯一信任根。对外环境必须用 JWT_SECRET 覆盖默认值。
 * ============================================================================
 */
@Component
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    /** payload 里存账号名的字段名 */
    private static final String CLAIM_ACCOUNT = "account";

    /** payload 里存角色的字段名 */
    private static final String CLAIM_ROLE = "role";

    /** HS256 算法要求密钥至少 256 bit = 32 字节 */
    private static final int MIN_SECRET_BYTES = 32;

    /** 签名密钥，由配置文件的 minishop.jwt.secret 转换而来 */
    private final SecretKey key;

    /** token 有效期，由配置文件的 minishop.jwt.ttl-days 转换而来 */
    private final Duration ttl;

    /**
     * 构造器。两个参数都由 Spring 从配置文件读出后注入。
     *
     * @param secret  签名密钥原文，必须 >= 32 字节
     * @param ttlDays token 有效天数
     * @throws IllegalStateException 密钥长度不足时**启动即失败**，不进入运行状态
     */
    public JwtService(@Value("${minishop.jwt.secret}") String secret,
                      @Value("${minishop.jwt.ttl-days}") long ttlDays) {
        // 字符串转字节数组。指定 UTF-8 而不用平台默认编码，
        // 否则同一份配置在不同操作系统上可能算出不同的密钥
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length < MIN_SECRET_BYTES) {
            // fail-fast：配置错误在启动期就暴露，不要等到第一次登录
            throw new IllegalStateException(
                    "minishop.jwt.secret 至少需要 " + MIN_SECRET_BYTES
                            + " 字节（HMAC-SHA256 要求 256 bit），当前 " + keyBytes.length);
        }

        // 转成 jjwt 要求的密钥对象，它内部会按长度决定可用的算法强度
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.ttl = Duration.ofDays(ttlDays);
    }

    /**
     * 为已通过密码校验的账号签发 token。
     *
     * <p>payload 只放身份识别必需的三项（账号 ID、账号名、角色）。
     * <b>不放密码，不放任何敏感信息</b> —— payload 是 Base64 编码而非加密，
     * 任何拿到 token 的人都能解开读取。
     *
     * @param account 账号实体（调用方必须已经校验过密码）
     * @return 形如 xxx.yyy.zzz 的 token 字符串
     */
    public String issueToken(Account account) {
        Instant now = Instant.now();
        return Jwts.builder()
                // sub（subject）是 JWT 标准字段，惯例用来放"这个 token 代表谁"
                .subject(String.valueOf(account.getId()))
                // claim 是自定义字段，标准字段不够用时自己加
                .claim(CLAIM_ACCOUNT, account.getAccountName())
                .claim(CLAIM_ROLE, account.getRole())
                // iat（issued at）签发时间，exp（expiration）过期时间，都是标准字段
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                // 用密钥签名，算法由密钥长度自动选定
                .signWith(key)
                // 收尾，产出最终字符串
                .compact();
    }

    /**
     * 验证 token 并解析出身份。
     *
     * <p>验签失败、格式不对、已过期都抛 {@link BusinessException}(401)，
     * 由 GlobalExceptionHandler 统一转成 {@code Result} 返回前端。
     *
     * <p>message 只区分「已过期」和「无效」两种，<b>不暴露具体技术原因</b>
     * （签名不符 / 结构损坏 / subject 非数字等）。原因一是这些细节对用户没用，
     * 二是过细的错误提示会给攻击者提供试探反馈。细节只进日志。
     *
     * @param token 不含 "Bearer " 前缀的 token 字符串
     * @return 可信的身份信息（已验签，客户端无法伪造）
     * @throws BusinessException code=401
     */
    public AccountPrincipal parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    // 关键：用服务端密钥强制验签，不读 token header 里自称的算法
                    .verifyWith(key)
                    .build()
                    // parseSignedClaims 会一并校验签名和 exp 过期时间
                    .parseSignedClaims(token)
                    .getPayload();

            return new AccountPrincipal(
                    Long.valueOf(claims.getSubject()),
                    claims.get(CLAIM_ACCOUNT, String.class),
                    claims.get(CLAIM_ROLE, String.class)
            );
        } catch (ExpiredJwtException e) {
            // 必须写在 JwtException 之前：它是 JwtException 的子类，
            // 顺序颠倒会被父类的 catch 先接住，永远进不到这个分支
            log.warn("token 已过期: exp={}", e.getClaims().getExpiration());
            throw new BusinessException(401, "登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            // JwtException：签名不符、结构损坏等
            // IllegalArgumentException：token 为空，或 subject 不是数字导致 Long.valueOf 失败
            log.warn("token 无效: {}", e.getMessage());
            throw new BusinessException(401, "请先登录");
        }
    }
}
