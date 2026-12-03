package com.example.demo.security;

/**
 * ============================================================================
 * 这个文件做什么
 * ============================================================================
 * 一个只读的小容器，装着"当前这次请求是谁发来的"：账号 ID、账号名、角色。
 *
 * 数据流向：
 *   JwtAuthInterceptor 从 token 解析出它
 *     → 挂到 request 上
 *       → Controller 用 @RequestAttribute 取出来
 *         → 传给 Service 当作"操作人"
 *
 * ============================================================================
 * 为什么它可信（这是整个设计的关键）
 * ============================================================================
 * 里面的内容来自**已经验过签名**的 token。
 *
 * 改造前的做法是前端把 accountId 放在 URL 里传给后端
 * （/api/owners/1/stall），后端只能被动接受 —— 把 1 改成 2
 * 就操作了别人的摊位，完全挡不住。
 *
 * 现在身份是服务端自己从签名 token 里解出来的，客户端改不了：
 * 改了 payload 签名就对不上，请求直接 401。
 *
 * 所以拿到 AccountPrincipal 之后，**不需要再怀疑"他是不是真的是这个人"**，
 * 只需要判断"这个人有没有权限做这件事"（那是 Service 层的业务规则）。
 *
 * ============================================================================
 * 它和 DTO 的区别（新手容易混淆）
 * ============================================================================
 *               用途                      流向            包位置
 *   Entity      对应数据库表的一行        Mapper ↔ Service   model/entity
 *   DTO         接口的入参/出参结构        Controller ↔ 前端  model/dto
 *   Principal   服务端内部的身份凭证      拦截器 → Controller security
 *
 * 它不是 DTO：**不会出现在任何接口的请求或响应里**，纯服务端内部流转。
 * 所以放在 security 包而不是 model/dto。
 *
 * （对比一下：SessionDTO 是登录接口返回给前端的，含 token 字段；
 *   AccountPrincipal 是服务端解析 token 后的产物，不含 token。
 *   两者字段相似但用途完全不同，不要互相替代。）
 *
 * ============================================================================
 * 语法解释（后端新手重点看这里）
 * ============================================================================
 *
 * ▸ public final class
 *   final 修饰类表示"不允许被继承"。
 *   身份凭证不应该有子类——如果能继承，子类可能覆盖 getRole() 返回假角色，
 *   那就绕过了权限判断。禁止继承是一道保险。
 *
 * ▸ 所有字段都是 private final，且只有 getter 没有 setter
 *   这叫**不可变对象**（immutable）。创建之后内容永远不会变。
 *
 *   为什么身份必须不可变：如果有 setRole()，代码里任何一处
 *   不小心调了 principal.setRole("OWNER")，消费者就变成老板了。
 *   不提供修改入口，这类 bug 根本写不出来。
 *
 *   这与 Entity / DTO 的风格不同 —— 那些需要 setter，
 *   因为 MyBatis 和 Jackson 要靠 setter 来填充字段。
 *
 * ▸ public static final String ATTR = "currentAccount"
 *   static  —— 属于类，不属于某个对象，用 AccountPrincipal.ATTR 直接访问
 *   final   —— 常量，不可修改
 *
 *   为什么要定义成常量而不是在各处直接写字符串 "currentAccount"：
 *   这个名字在两处被用到 ——
 *     拦截器：  request.setAttribute(AccountPrincipal.ATTR, principal)
 *     Controller：@RequestAttribute(AccountPrincipal.ATTR)
 *   如果两边各写一遍字符串字面量，打错一个字母，编译器不会报错，
 *   但运行时 Controller 取不到值，会得到一个难查的 400 错误。
 *   用常量则拼错时编译期就失败。
 *
 *   常量名全大写、下划线分隔，是 Java 的命名惯例。
 * ============================================================================
 */
public final class AccountPrincipal {

    /**
     * 存入 request attribute 时使用的键名。
     * 拦截器写入和 Controller 读取都必须引用这个常量，不要写字符串字面量。
     */
    public static final String ATTR = "currentAccount";

    /** 账号 ID，来自 token 的 sub 字段 */
    private final Long accountId;

    /** 账号名，如 boss1 */
    private final String account;

    /** 角色，OWNER 或 CUSTOMER */
    private final String role;

    /**
     * 唯一的构造入口。只应由 {@link JwtService#parseToken} 在验签成功后调用。
     *
     * @param accountId 账号 ID
     * @param account   账号名
     * @param role      角色
     */
    public AccountPrincipal(Long accountId, String account, String role) {
        this.accountId = accountId;
        this.account = account;
        this.role = role;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getAccount() {
        return account;
    }

    public String getRole() {
        return role;
    }
}
