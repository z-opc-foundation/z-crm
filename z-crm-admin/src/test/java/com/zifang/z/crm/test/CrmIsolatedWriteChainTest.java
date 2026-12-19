package com.zifang.z.crm.test;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zifang.z.crm.admin.ZCrmAdminApplication;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 隔离 H2 库上的 z-crm 真实写入链路验收：HTTP 控制器 -> service -> mapper -> H2。
 */
class CrmIsolatedWriteChainTest {

    private static final String H2_URL =
            "jdbc:h2:mem:zcrm_isolated;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static ConfigurableApplicationContext context;
    private static int port;
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Configuration
    @MapperScan(basePackages = "com.zifang.z.crm.core.domain.mapper", sqlSessionFactoryRef = "sqlSessionFactoryCrm")
    static class H2CrmDataSourceConfig {
        @Bean(name = "dataSourceCrm")
        public DataSource dataSourceCrm() {
            JdbcDataSource ds = new JdbcDataSource();
            ds.setURL(H2_URL);
            ds.setUser("sa");
            return ds;
        }

        @Bean(name = "sqlSessionFactoryCrm")
        public MybatisSqlSessionFactoryBean sqlSessionFactoryCrm(DataSource dataSourceCrm) throws Exception {
            MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
            factory.setDataSource(dataSourceCrm);
            return factory;
        }
    }

    @BeforeAll
    static void start() throws Exception {
        String ddl = Files.readString(Path.of("src/test/resources/h2-schema.sql"), StandardCharsets.UTF_8);
        try (Connection c = DriverManager.getConnection(H2_URL, "sa", "");
             Statement st = c.createStatement()) {
            for (String stmt : ddl.split(";")) {
                if (!stmt.trim().isEmpty()) {
                    st.execute(stmt);
                }
            }
        }
        SpringApplication app = new SpringApplication(ZCrmAdminApplication.class, H2CrmDataSourceConfig.class);
        context = app.run(
                "--server.port=0",
                "--spring.main.banner-mode=off",
                "--z.ext.console.enabled=false",
                "--spring.autoconfigure.exclude=com.zifang.z.crm.web.config.CrmModuleDataSource");
        port = ((WebServerApplicationContext) context).getWebServer().getPort();
    }

    @AfterAll
    static void stop() {
        if (context != null) context.close();
    }

    private String base() {
        return "http://127.0.0.1:" + port;
    }

    private HttpResponse<String> request(String method, String path, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base() + path))
                .timeout(Duration.ofSeconds(15));
        if (json == null) {
            b.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            b.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        }
        return HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> json(HttpResponse<String> resp) throws Exception {
        assertEquals(200, resp.statusCode(), resp.body());
        return MAPPER.readValue(resp.body(), Map.class);
    }

    @SuppressWarnings("unchecked")
    private static <T> T data(Map<String, Object> env) {
        assertEquals(Boolean.TRUE, env.get("success"), String.valueOf(env));
        return (T) env.get("data");
    }

    private static long asLong(Object v) {
        return ((Number) v).longValue();
    }

    @Test
    void customer_contact_opportunity_follow_and_dashboard_write_through_http_to_isolated_h2() throws Exception {
        // 1) 新建客户
        String customerBody = "{\"name\":\"隔离测试客户\",\"industry\":\"软件\",\"level\":\"A\","
                + "\"status\":\"ACTIVE\",\"owner\":\"alice\",\"phone\":\"13800000000\"}";
        Map<String, Object> customer = data(json(request("POST", "/api/crm/customer/add", customerBody)));
        long customerId = asLong(customer.get("id"));
        assertTrue(customerId > 0);
        assertEquals("隔离测试客户", customer.get("name"));

        // 2) 列表与筛选
        List<Map<String, Object>> customers = data(json(request("GET",
                "/api/crm/customer/list?keyword=隔离&status=ACTIVE", null)));
        assertEquals(1, customers.size());

        // 3) 更新客户
        Map<String, Object> updated = data(json(request("POST",
                "/api/crm/customer/update?id=" + customerId, "{\"remark\":\"已更新\"}")));
        assertEquals("已更新", updated.get("remark"));

        // 4) 新建联系人
        String contactBody = "{\"customerId\":" + customerId
                + ",\"name\":\"张三\",\"title\":\"CTO\",\"isPrimary\":1}";
        Map<String, Object> contact = data(json(request("POST", "/api/crm/contact/add", contactBody)));
        long contactId = asLong(contact.get("id"));
        assertTrue(contactId > 0);
        List<?> contacts = data(json(request("GET", "/api/crm/contact/list?customerId=" + customerId, null)));
        assertEquals(1, contacts.size());

        // 5) 新建商机（默认阶段 LEAD）
        String oppBody = "{\"name\":\"年度框架\",\"customerId\":" + customerId
                + ",\"amount\":120000.50,\"owner\":\"alice\"}";
        Map<String, Object> opp = data(json(request("POST", "/api/crm/opportunity/add", oppBody)));
        long oppId = asLong(opp.get("id"));
        assertTrue(oppId > 0);
        assertEquals("LEAD", opp.get("stage"));

        // 6) 更新商机阶段 -> WON
        Map<String, Object> oppWon = data(json(request("POST",
                "/api/crm/opportunity/update?id=" + oppId, "{\"stage\":\"WON\",\"probability\":100}")));
        assertEquals("WON", oppWon.get("stage"));

        // 7) 新建跟进记录
        String followBody = "{\"targetType\":\"CUSTOMER\",\"targetId\":" + customerId
                + ",\"channel\":\"CALL\",\"content\":\"电话沟通需求\",\"owner\":\"alice\"}";
        Map<String, Object> follow = data(json(request("POST", "/api/crm/follow/add", followBody)));
        long followId = asLong(follow.get("id"));
        assertTrue(followId > 0);
        assertNotNull(follow.get("followTime"));

        // 8) 总览统计
        Map<String, Object> stats = data(json(request("GET", "/api/crm/dashboard/stats", null)));
        assertEquals(1L, asLong(stats.get("totalCustomers")));
        assertEquals(1L, asLong(stats.get("totalContacts")));
        assertEquals(1L, asLong(stats.get("totalOpportunities")));
        assertEquals(1L, asLong(stats.get("totalFollowRecords")));
        assertEquals(0, new java.math.BigDecimal("120000.50")
                .compareTo(new java.math.BigDecimal(String.valueOf(stats.get("wonAmount")))));

        // 9) 有联系人/商机时删除客户应被业务异常拒绝
        Map<String, Object> deleteRejected = json(request("POST",
                "/api/crm/customer/delete?id=" + customerId, null));
        assertEquals(Boolean.FALSE, deleteRejected.get("success"));
        assertEquals(400, asLong(deleteRejected.get("code")));

        // 10) 删除跟进、商机、联系人、客户后，库内应清空
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/follow/delete?id=" + followId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/opportunity/delete?id=" + oppId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/contact/delete?id=" + contactId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/customer/delete?id=" + customerId, null)).get("success"));

        try (Connection c = DriverManager.getConnection(H2_URL, "sa", "");
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM z_crm_customer")) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }
}
