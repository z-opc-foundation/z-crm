package com.zifang.z.crm.web.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.zifang.z.boot.datasource.starter.ModuleDataSourceTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

/**
 * z-crm 独立数据源 + SqlSessionFactory（走 z.base.db.crm.*，缺省回落 z.base.db.default.*）。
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
        return buildSqlSessionFactory(dataSourceCrm);
    }
}
