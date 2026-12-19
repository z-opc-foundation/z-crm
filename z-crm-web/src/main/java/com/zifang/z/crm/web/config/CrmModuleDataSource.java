package com.zifang.z.crm.web.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.zifang.z.boot.datasource.starter.ModuleDataSourceTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * z-crm 独立数据源 + SqlSessionFactory + 事务管理器（走 z.base.db.crm.*，缺省回落 z.base.db.default.*）。
 */
@Configuration
@MapperScan(basePackages = "com.zifang.z.crm.core.domain.mapper", sqlSessionFactoryRef = "sqlSessionFactoryCrm")
public class CrmModuleDataSource extends ModuleDataSourceTemplate {

    @Bean("dataSourceCrm")
    public DataSource dataSource(Environment env) {
        return buildDataSource(env, "crm");
    }

    @Bean("sqlSessionFactoryCrm")
    public MybatisSqlSessionFactoryBean sqlSessionFactory(DataSource dataSourceCrm) throws Exception {
        return buildSqlSessionFactory(dataSourceCrm, "com.zifang.z.crm.core.domain.entity");
    }

    /**
     * 多写方法（线索转化 / 回款确认 / 客户与商机级联清理）依赖的事务管理器；
     * admin 排除了 DataSourceTransactionManagerAutoConfiguration，必须显式绑定到 dataSourceCrm。
     */
    @Bean("transactionManagerCrm")
    public PlatformTransactionManager transactionManagerCrm(@Qualifier("dataSourceCrm") DataSource dataSourceCrm) {
        return buildTransactionManager(dataSourceCrm);
    }
}
