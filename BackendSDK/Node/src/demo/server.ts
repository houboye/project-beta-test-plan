import * as http from 'http';
import { BetaTestingService } from '../BetaTestingService';
import { setConfig } from '../config';
import { Platform } from '../models/Platform';
import { createUserContext } from '../models/UserContext';
import { ruleToJson } from '../models/Rule';

/**
 * Beta Testing SDK Demo Server
 * 使用Node.js内置http模块，无需第三方依赖
 */

const PORT = parseInt(process.argv[2] || '8080', 10);

// 初始化服务
const service = new BetaTestingService();

// 初始化示例数据
function initSampleData() {
  // iOS规则
  service.createRule({
    name: 'iOS Beta Test',
    enabled: true,
    singlePlatform: true,
    targetPlatform: 'iOS',
    targetAppVersion: '1.0.0',
    totalUserPercentageEnabled: true,
    totalUserPercentage: 50,
    betaInfo: {
      title: '加入Beta测试',
      message: '您被邀请参加我们的Beta测试计划，体验最新功能！',
      actionUrl: 'https://testflight.apple.com/join/xxxxx',
      buttonText: '立即加入'
    }
  });
  
  // Android规则
  service.createRule({
    name: 'Android Beta Test',
    enabled: false,
    singlePlatform: true,
    targetPlatform: 'Android',
    whitelistEnabled: true,
    whitelist: ['user_001', 'user_002'],
    betaInfo: {
      title: 'Android Beta 测试',
      message: '欢迎参加Android Beta测试！',
      actionUrl: 'https://play.google.com/apps/testing/xxx',
      buttonText: '加入测试'
    }
  });
  
  console.log('Sample data initialized.');
}

// 解析请求体
function parseBody(req: http.IncomingMessage): Promise<string> {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', chunk => { body += chunk; });
    req.on('end', () => resolve(body));
    req.on('error', reject);
  });
}

// 发送JSON响应
function sendJson(res: http.ServerResponse, statusCode: number, data: unknown) {
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization'
  });
  res.end(JSON.stringify(data));
}

// 路由处理
async function handleRequest(req: http.IncomingMessage, res: http.ServerResponse) {
  const url = req.url || '/';
  const method = req.method || 'GET';
  
  // CORS预检
  if (method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, Authorization'
    });
    res.end();
    return;
  }
  
  try {
    // 健康检查
    if (url === '/health') {
      sendJson(res, 200, { status: 'ok', service: 'beta-testing-sdk' });
      return;
    }
    
    // Beta检查
    if (url === '/api/v1/beta/check' && method === 'POST') {
      const body = await parseBody(req);
      const data = JSON.parse(body);
      const context = createUserContext(data);
      const response = service.checkEligibility(context);
      sendJson(res, 200, response);
      return;
    }
    
    // 规则列表
    if (url === '/api/v1/rules' && method === 'GET') {
      const rules = service.getAllRules().map(ruleToJson);
      sendJson(res, 200, rules);
      return;
    }
    
    // 创建规则
    if (url === '/api/v1/rules' && method === 'POST') {
      const body = await parseBody(req);
      const data = JSON.parse(body);
      const rule = service.createRule(data);
      sendJson(res, 201, ruleToJson(rule));
      return;
    }
    
    // 单个规则操作
    const ruleMatch = url.match(/^\/api\/v1\/rules\/([^/]+)(\/(.+))?$/);
    if (ruleMatch) {
      const ruleId = ruleMatch[1];
      const action = ruleMatch[3];
      
      // 启用规则
      if (action === 'enable' && method === 'POST') {
        service.enableRule(ruleId);
        sendJson(res, 200, { success: true });
        return;
      }
      
      // 禁用规则
      if (action === 'disable' && method === 'POST') {
        service.disableRule(ruleId);
        sendJson(res, 200, { success: true });
        return;
      }
      
      // 获取规则
      if (!action && method === 'GET') {
        const rule = service.getRule(ruleId);
        if (rule) {
          sendJson(res, 200, ruleToJson(rule));
        } else {
          sendJson(res, 404, { error: 'Rule not found' });
        }
        return;
      }
      
      // 更新规则
      if (!action && method === 'PUT') {
        const body = await parseBody(req);
        const data = JSON.parse(body);
        const rule = service.updateRule(ruleId, data);
        if (rule) {
          sendJson(res, 200, ruleToJson(rule));
        } else {
          sendJson(res, 404, { error: 'Rule not found' });
        }
        return;
      }
      
      // 删除规则
      if (!action && method === 'DELETE') {
        service.deleteRule(ruleId);
        sendJson(res, 200, { success: true });
        return;
      }
    }
    
    // 404
    sendJson(res, 404, { error: 'Not found' });
    
  } catch (error) {
    console.error('Error:', error);
    sendJson(res, 500, { error: 'Internal server error' });
  }
}

// 启动服务器
setConfig({ debugMode: true });
initSampleData();

const server = http.createServer(handleRequest);

server.listen(PORT, () => {
  console.log(`Beta Testing Demo Server started on port ${PORT}`);
  console.log('API Endpoints:');
  console.log('  POST /api/v1/beta/check - Check beta eligibility');
  console.log('  GET  /api/v1/rules - List all rules');
  console.log('  POST /api/v1/rules - Create a new rule');
  console.log('  GET  /api/v1/rules/{id} - Get rule by ID');
  console.log('  PUT  /api/v1/rules/{id} - Update rule');
  console.log('  DELETE /api/v1/rules/{id} - Delete rule');
  console.log('  POST /api/v1/rules/{id}/enable - Enable rule');
  console.log('  POST /api/v1/rules/{id}/disable - Disable rule');
  console.log('  GET  /health - Health check');
});
