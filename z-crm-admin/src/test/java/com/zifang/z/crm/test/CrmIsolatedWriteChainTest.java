package com.zifang.z.crm.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zifang.z.crm.admin.ZCrmAdminApplication;
import com.zifang.z.crm.core.domain.entity.CrmContactDO;
import com.zifang.z.crm.core.service.CrmLeadService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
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
        // 走 z-boot-datasource-starter 的 jdbc-url 直配分支（H2 不再需要手写 DataSource / 排除 CrmModuleDataSource）
        SpringApplication app = new SpringApplication(ZCrmAdminApplication.class);
        context = app.run(
                "--server.port=0",
                "--spring.main.banner-mode=off",
                "--z.ext.console.enabled=false",
                "--z.base.db.crm.jdbc-url=" + H2_URL,
                "--z.base.db.crm.driver-class-name=org.h2.Driver",
                "--z.base.db.crm.username=sa",
                "--z.base.db.crm.password=",
                "--z.base.db.crm.initial-size=1",
                "--z.base.db.crm.min-idle=1",
                "--z.base.db.crm.max-active=5");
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
    void lead_convert_contract_payment_task_ticket_chain_through_http() throws Exception {
        // 1) 新建线索 -> 转客户 + 联系人
        Map<String, Object> lead = data(json(request("POST", "/api/crm/lead/add",
                "{\"name\":\"王先生\",\"company\":\"线索公司A\",\"phone\":\"13700000001\","
                        + "\"email\":\"w@example.com\",\"source\":\"WEBSITE\",\"owner\":\"alice\"}")));
        long leadId = asLong(lead.get("id"));
        assertEquals("NEW", lead.get("status"));
        Map<String, Object> converted = data(json(request("POST", "/api/crm/lead/convert?id=" + leadId,
                "{\"name\":\"王先生\",\"title\":\"采购经理\"}")));
        Map<String, Object> convertedLead = (Map<String, Object>) converted.get("lead");
        Map<String, Object> convertedCustomer = (Map<String, Object>) converted.get("customer");
        Map<String, Object> convertedContact = (Map<String, Object>) converted.get("contact");
        assertEquals("CONVERTED", convertedLead.get("status"));
        long customerId = asLong(convertedCustomer.get("id"));
        long contactId = asLong(convertedContact.get("id"));
        assertEquals(1, asLong(convertedContact.get("isPrimary")));
        // 重复转化应被拒；已转化线索不可删除
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/lead/convert?id=" + leadId, null)).get("success"));
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/lead/delete?id=" + leadId, null)).get("success"));
        // 可另建一条线索直接删除
        Map<String, Object> lead2 = data(json(request("POST", "/api/crm/lead/add", "{\"name\":\"无效线索\"}")));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/lead/delete?id=" + asLong(lead2.get("id")), null)).get("success"));

        // 2) 合同：新建（DRAFT + 自动编号）-> 修改 -> 状态流转 DRAFT -> ACTIVE
        Map<String, Object> contract = data(json(request("POST", "/api/crm/contract/add",
                "{\"title\":\"年度服务合同\",\"customerId\":" + customerId + ",\"amount\":10000.00,"
                        + "\"owner\":\"alice\"}")));
        long contractId = asLong(contract.get("id"));
        assertEquals("DRAFT", contract.get("status"));
        assertNotNull(contract.get("contractNo"));
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/contract/change-status?id=" + contractId + "&status=COMPLETED", null)).get("success"));
        Map<String, Object> active = data(json(request("POST", "/api/crm/contract/change-status?id=" + contractId + "&status=ACTIVE", null)));
        assertEquals("ACTIVE", active.get("status"));

        // 3) 回款：新增 4000 PENDING -> 确认收款 RECEIVED（合同 ACTIVE）
        Map<String, Object> payment = data(json(request("POST", "/api/crm/payment/add",
                "{\"contractId\":" + contractId + ",\"amount\":4000.00,\"method\":\"BANK\"}")));
        long paymentId = asLong(payment.get("id"));
        assertEquals("PENDING", payment.get("status"));
        assertNotNull(payment.get("paymentNo"));
        Map<String, Object> confirmed = data(json(request("POST", "/api/crm/payment/confirm?id=" + paymentId, null)));
        assertEquals("RECEIVED", confirmed.get("status"));
        assertNotNull(confirmed.get("paymentDate"));
        // 重复确认应被拒
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/payment/confirm?id=" + paymentId, null)).get("success"));
        Map<String, Object> summary = data(json(request("GET", "/api/crm/payment/contract-summary?contractId=" + contractId, null)));
        assertEquals(0, new java.math.BigDecimal("4000.00").compareTo(new java.math.BigDecimal(String.valueOf(summary.get("receivedAmount")))));
        assertEquals(0, new java.math.BigDecimal("6000.00").compareTo(new java.math.BigDecimal(String.valueOf(summary.get("unpaidAmount")))));
        // 有回款的合同不可删除；回款明细可查
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/contract/delete?id=" + contractId, null)).get("success"));
        List<?> paymentRows = data(json(request("GET", "/api/crm/contract/payment-summary?contractId=" + contractId, null)));
        assertEquals(1, paymentRows.size());
        List<?> receivedPayments = data(json(request("GET", "/api/crm/payment/list?contractId=" + contractId + "&status=RECEIVED", null)));
        assertEquals(1, receivedPayments.size());

        // 4) 任务：新建 PENDING -> 完成 DONE + completedTime
        Map<String, Object> task = data(json(request("POST", "/api/crm/task/add",
                "{\"title\":\"回访客户\",\"taskType\":\"CALL\",\"relatedType\":\"CONTRACT\","
                        + "\"relatedId\":" + contractId + ",\"owner\":\"alice\"}")));
        long taskId = asLong(task.get("id"));
        assertEquals("PENDING", task.get("status"));
        Map<String, Object> doneTask = data(json(request("POST", "/api/crm/task/complete?id=" + taskId, null)));
        assertEquals("DONE", doneTask.get("status"));
        assertNotNull(doneTask.get("completedTime"));
        List<?> doneTasks = data(json(request("GET", "/api/crm/task/list?status=DONE&owner=alice", null)));
        assertEquals(1, doneTasks.size());

        // 5) 工单：新建 OPEN -> 解决 RESOLVED（必须填处理结果）-> 关闭 CLOSED
        Map<String, Object> ticket = data(json(request("POST", "/api/crm/ticket/add",
                "{\"customerId\":" + customerId + ",\"title\":\"登录异常\",\"content\":\"无法登录\","
                        + "\"priority\":\"HIGH\",\"assignee\":\"bob\"}")));
        long ticketId = asLong(ticket.get("id"));
        assertEquals("OPEN", ticket.get("status"));
        assertEquals("HIGH", ticket.get("priority"));
        assertNotNull(ticket.get("ticketNo"));
        // 未解决不能直接关闭
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/ticket/close?id=" + ticketId, null)).get("success"));
        Map<String, Object> resolved = data(json(request("POST",
                "/api/crm/ticket/resolve?id=" + ticketId + "&resolution=" + java.net.URLEncoder.encode("重置密码后恢复", "UTF-8"), null)));
        assertEquals("RESOLVED", resolved.get("status"));
        Map<String, Object> closed = data(json(request("POST", "/api/crm/ticket/close?id=" + ticketId, null)));
        assertEquals("CLOSED", closed.get("status"));
        assertNotNull(closed.get("closedTime"));

        // 6) 总览统计包含新板块字段
        Map<String, Object> stats = data(json(request("GET", "/api/crm/dashboard/stats", null)));
        assertEquals(1L, asLong(stats.get("totalLeads")));
        assertEquals(1L, asLong(stats.get("convertedLeads")));
        assertEquals(1L, asLong(stats.get("totalContracts")));
        assertEquals(1L, asLong(stats.get("totalTasks")));
        assertEquals(1L, asLong(stats.get("doneTasks")));
        assertEquals(1L, asLong(stats.get("totalTickets")));
        assertEquals(0L, asLong(stats.get("openTickets")));
        assertEquals(0, new java.math.BigDecimal("4000.00").compareTo(new java.math.BigDecimal(String.valueOf(stats.get("receivedPaymentAmount")))));

        // 7) 客户下有合同/工单时删除被拒；清理后可删（保持库清空以便其它用例断言）
        assertEquals(Boolean.FALSE, json(request("POST", "/api/crm/customer/delete?id=" + customerId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/task/delete?id=" + taskId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/ticket/delete?id=" + ticketId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/payment/delete?id=" + paymentId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/contract/delete?id=" + contractId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/contact/delete?id=" + contactId, null)).get("success"));
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/customer/delete?id=" + customerId, null)).get("success"));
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

    @Test
    void lead_convert_rolls_back_when_contact_insert_fails() throws Exception {
        Map<String, Object> lead = data(json(request("POST", "/api/crm/lead/add",
                "{\"name\":\"回滚线索\",\"company\":\"回滚公司\"}")));
        long leadId = asLong(lead.get("id"));
        try (Connection c = DriverManager.getConnection(H2_URL, "sa", "");
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM z_crm_customer")) {
            rs.next();
            long customersBefore = rs.getLong(1);
            CrmLeadService leadService = context.getBean(CrmLeadService.class);
            CrmContactDO badContact = new CrmContactDO();
            badContact.setName("超长联系人姓名".repeat(20)); // > VARCHAR(64) 触发联系人写库失败
            boolean threw = false;
            try {
                leadService.convert(leadId, badContact);
            } catch (Exception expected) {
                threw = true;
            }
            assertTrue(threw, "联系人超长应抛出数据库异常");
            try (Statement st2 = c.createStatement();
                 ResultSet rs2 = st2.executeQuery("SELECT COUNT(*) FROM z_crm_customer")) {
                rs2.next();
                assertEquals(customersBefore, rs2.getLong(1), "客户写入必须随事务回滚");
            }
            try (Statement st3 = c.createStatement();
                 ResultSet rs3 = st3.executeQuery("SELECT status FROM z_crm_lead WHERE id=" + leadId)) {
                assertTrue(rs3.next());
                assertEquals("NEW", rs3.getString(1), "线索状态不得被改成 CONVERTED");
            }
        }
        assertEquals(Boolean.TRUE, json(request("POST", "/api/crm/lead/delete?id=" + leadId, null)).get("success"));
    }
}
