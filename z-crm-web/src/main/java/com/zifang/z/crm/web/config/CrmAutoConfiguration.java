package com.zifang.z.crm.web.config;

import org.springframework.context.annotation.Configuration;

/**
 * z-crm 模块自动配置入口。
 *
 * <p>刻意不加 {@code @ComponentScan}：宿主可能也扫到本包，双注册会让同类型 bean 出现两份。
 * 全部 controller / service impl 由
 * {@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}
 * 以 FQCN 显式注册；{@code @MapperScan} 在 {@link CrmModuleDataSource}。
 */
@Configuration
public class CrmAutoConfiguration {
}
