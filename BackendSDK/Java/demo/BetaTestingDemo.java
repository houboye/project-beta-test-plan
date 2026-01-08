package demo;

import com.by.betatesting.BetaTestingService;
import com.by.betatesting.config.BetaConfig;
import com.by.betatesting.model.*;
import com.by.betatesting.util.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Beta Testing SDK Demo Server
 * 使用Java内置HttpServer，无需第三方依赖
 */
public class BetaTestingDemo {
    
    private final BetaTestingService service;
    private final int port;
    
    public BetaTestingDemo(int port) {
        this.port = port;
        this.service = new BetaTestingService();
        initSampleData();
    }
    
    /**
     * 初始化示例数据
     */
    private void initSampleData() {
        // 创建一个示例规则
        Rule rule = new Rule();
        rule.setName("iOS Beta Test");
        rule.setEnabled(true);
        rule.setSinglePlatform(true);
        rule.setTargetPlatform(Platform.IOS);
        rule.setTargetAppVersion("1.0.0");
        rule.setTotalUserPercentageEnabled(true);
        rule.setTotalUserPercentage(50);
        
        BetaInfo betaInfo = new BetaInfo();
        betaInfo.setTitle("加入Beta测试");
        betaInfo.setMessage("您被邀请参加我们的Beta测试计划，体验最新功能！");
        betaInfo.setActionUrl("https://testflight.apple.com/join/xxxxx");
        betaInfo.setButtonText("立即加入");
        rule.setBetaInfo(betaInfo);
        
        service.createRule(rule);
        
        // 创建Android规则
        Rule androidRule = new Rule();
        androidRule.setName("Android Beta Test");
        androidRule.setEnabled(false);
        androidRule.setSinglePlatform(true);
        androidRule.setTargetPlatform(Platform.ANDROID);
        androidRule.setWhitelistEnabled(true);
        androidRule.addToWhitelist("user_001");
        androidRule.addToWhitelist("user_002");
        
        BetaInfo androidBetaInfo = new BetaInfo();
        androidBetaInfo.setTitle("Android Beta 测试");
        androidBetaInfo.setMessage("欢迎参加Android Beta测试！");
        androidBetaInfo.setActionUrl("https://play.google.com/apps/testing/xxx");
        androidBetaInfo.setButtonText("加入测试");
        androidRule.setBetaInfo(androidBetaInfo);
        
        service.createRule(androidRule);
        
        System.out.println("Sample data initialized.");
    }
    
    /**
     * 启动HTTP服务器
     */
    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // API路由
        server.createContext("/api/v1/beta/check", new CheckHandler());
        server.createContext("/api/v1/rules", new RulesHandler());
        server.createContext("/api/v1/rules/", new RuleHandler());
        server.createContext("/health", new HealthHandler());
        
        // CORS支持
        server.setExecutor(null);
        server.start();
        
        System.out.println("Beta Testing Demo Server started on port " + port);
        System.out.println("API Endpoints:");
        System.out.println("  POST /api/v1/beta/check - Check beta eligibility");
        System.out.println("  GET  /api/v1/rules - List all rules");
        System.out.println("  POST /api/v1/rules - Create a new rule");
        System.out.println("  GET  /api/v1/rules/{id} - Get rule by ID");
        System.out.println("  PUT  /api/v1/rules/{id} - Update rule");
        System.out.println("  DELETE /api/v1/rules/{id} - Delete rule");
        System.out.println("  POST /api/v1/rules/{id}/enable - Enable rule");
        System.out.println("  POST /api/v1/rules/{id}/disable - Disable rule");
        System.out.println("  GET  /health - Health check");
    }
    
    /**
     * Beta检查处理器
     */
    class CheckHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                String body = readRequestBody(exchange);
                UserContext context = JsonParser.parseUserContext(body);
                BetaResponse response = service.checkEligibility(context);
                sendResponse(exchange, 200, response.toJson());
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * 规则列表处理器
     */
    class RulesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            
            String method = exchange.getRequestMethod();
            
            if ("GET".equals(method)) {
                List<Rule> rules = service.getAllRules();
                String json = "[" + rules.stream()
                        .map(Rule::toJson)
                        .collect(Collectors.joining(",")) + "]";
                sendResponse(exchange, 200, json);
            } else if ("POST".equals(method)) {
                try {
                    String body = readRequestBody(exchange);
                    Rule rule = JsonParser.parseRule(body);
                    Rule created = service.createRule(rule);
                    sendResponse(exchange, 201, created.toJson());
                } catch (Exception e) {
                    sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }
    
    /**
     * 单个规则处理器
     */
    class RuleHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            
            if (parts.length < 5) {
                sendResponse(exchange, 400, "{\"error\":\"Invalid path\"}");
                return;
            }
            
            String ruleId = parts[4];
            String method = exchange.getRequestMethod();
            
            // 处理enable/disable操作
            if (parts.length >= 6) {
                String action = parts[5];
                if ("POST".equals(method)) {
                    if ("enable".equals(action)) {
                        service.enableRule(ruleId);
                        sendResponse(exchange, 200, "{\"success\":true}");
                        return;
                    } else if ("disable".equals(action)) {
                        service.disableRule(ruleId);
                        sendResponse(exchange, 200, "{\"success\":true}");
                        return;
                    }
                }
            }
            
            switch (method) {
                case "GET":
                    Optional<Rule> rule = service.getRule(ruleId);
                    if (rule.isPresent()) {
                        sendResponse(exchange, 200, rule.get().toJson());
                    } else {
                        sendResponse(exchange, 404, "{\"error\":\"Rule not found\"}");
                    }
                    break;
                    
                case "PUT":
                    try {
                        String body = readRequestBody(exchange);
                        Rule updatedRule = JsonParser.parseRule(body);
                        Optional<Rule> updated = service.updateRule(ruleId, updatedRule);
                        if (updated.isPresent()) {
                            sendResponse(exchange, 200, updated.get().toJson());
                        } else {
                            sendResponse(exchange, 404, "{\"error\":\"Rule not found\"}");
                        }
                    } catch (Exception e) {
                        sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
                    }
                    break;
                    
                case "DELETE":
                    service.deleteRule(ruleId);
                    sendResponse(exchange, 200, "{\"success\":true}");
                    break;
                    
                default:
                    sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }
    
    /**
     * 健康检查处理器
     */
    class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            sendResponse(exchange, 200, "{\"status\":\"ok\",\"service\":\"beta-testing-sdk\"}");
        }
    }
    
    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
    
    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
    
    public static void main(String[] args) {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number, using default: 8080");
            }
        }
        
        BetaConfig.getInstance().setDebugMode(true);
        
        try {
            BetaTestingDemo demo = new BetaTestingDemo(port);
            demo.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
