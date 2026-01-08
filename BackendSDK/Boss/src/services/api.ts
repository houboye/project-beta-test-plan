import { Rule, RuleFormData, Platform } from '../types';

const API_BASE = '/api/v1';

/**
 * API服务
 */
export const api = {
  /**
   * 获取所有规则
   */
  async getRules(): Promise<Rule[]> {
    const response = await fetch(`${API_BASE}/rules`);
    if (!response.ok) {
      throw new Error('Failed to fetch rules');
    }
    return response.json();
  },

  /**
   * 获取单个规则
   */
  async getRule(id: string): Promise<Rule> {
    const response = await fetch(`${API_BASE}/rules/${id}`);
    if (!response.ok) {
      throw new Error('Failed to fetch rule');
    }
    return response.json();
  },

  /**
   * 创建规则
   */
  async createRule(formData: RuleFormData): Promise<Rule> {
    const rule = formDataToRule(formData);
    const response = await fetch(`${API_BASE}/rules`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(rule),
    });
    if (!response.ok) {
      throw new Error('Failed to create rule');
    }
    return response.json();
  },

  /**
   * 更新规则
   */
  async updateRule(id: string, formData: RuleFormData): Promise<Rule> {
    const rule = formDataToRule(formData);
    const response = await fetch(`${API_BASE}/rules/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(rule),
    });
    if (!response.ok) {
      throw new Error('Failed to update rule');
    }
    return response.json();
  },

  /**
   * 删除规则
   */
  async deleteRule(id: string): Promise<void> {
    const response = await fetch(`${API_BASE}/rules/${id}`, {
      method: 'DELETE',
    });
    if (!response.ok) {
      throw new Error('Failed to delete rule');
    }
  },

  /**
   * 启用规则
   */
  async enableRule(id: string): Promise<void> {
    const response = await fetch(`${API_BASE}/rules/${id}/enable`, {
      method: 'POST',
    });
    if (!response.ok) {
      throw new Error('Failed to enable rule');
    }
  },

  /**
   * 禁用规则
   */
  async disableRule(id: string): Promise<void> {
    const response = await fetch(`${API_BASE}/rules/${id}/disable`, {
      method: 'POST',
    });
    if (!response.ok) {
      throw new Error('Failed to disable rule');
    }
  },

  /**
   * 健康检查
   */
  async healthCheck(): Promise<{ status: string }> {
    const response = await fetch('/health');
    if (!response.ok) {
      throw new Error('Health check failed');
    }
    return response.json();
  },
};

/**
 * 表单数据转换为规则对象
 */
function formDataToRule(formData: RuleFormData): Partial<Rule> {
  return {
    name: formData.name,
    whitelistEnabled: formData.whitelistEnabled,
    whitelist: formData.whitelist
      .split('\n')
      .map((s) => s.trim())
      .filter((s) => s),
    singlePlatform: formData.singlePlatform,
    targetPlatform: formData.targetPlatform as Platform,
    targetAppVersion: formData.targetAppVersion || undefined,
    targetOsVersion: formData.targetOsVersion || undefined,
    activeUserPercentageEnabled: formData.activeUserPercentageEnabled,
    activeUserPercentage: formData.activeUserPercentage,
    totalUserPercentageEnabled: formData.totalUserPercentageEnabled,
    totalUserPercentage: formData.totalUserPercentage,
    startTime: formData.startTime
      ? new Date(formData.startTime).getTime()
      : 0,
    endTime: formData.endTime ? new Date(formData.endTime).getTime() : 0,
    betaInfo: {
      title: formData.betaTitle,
      message: formData.betaMessage,
      actionUrl: formData.actionUrl,
      buttonText: formData.buttonText,
    },
  };
}

/**
 * 规则对象转换为表单数据
 */
export function ruleToFormData(rule: Rule): RuleFormData {
  return {
    name: rule.name,
    whitelistEnabled: rule.whitelistEnabled,
    whitelist: rule.whitelist.join('\n'),
    singlePlatform: rule.singlePlatform,
    targetPlatform: rule.targetPlatform,
    targetAppVersion: rule.targetAppVersion || '',
    targetOsVersion: rule.targetOsVersion || '',
    activeUserPercentageEnabled: rule.activeUserPercentageEnabled,
    activeUserPercentage: rule.activeUserPercentage,
    totalUserPercentageEnabled: rule.totalUserPercentageEnabled,
    totalUserPercentage: rule.totalUserPercentage,
    startTime: rule.startTime
      ? new Date(rule.startTime).toISOString().slice(0, 16)
      : '',
    endTime: rule.endTime
      ? new Date(rule.endTime).toISOString().slice(0, 16)
      : '',
    betaTitle: rule.betaInfo.title,
    betaMessage: rule.betaInfo.message,
    actionUrl: rule.betaInfo.actionUrl,
    buttonText: rule.betaInfo.buttonText,
  };
}

/**
 * 默认表单数据
 */
export function getDefaultFormData(): RuleFormData {
  return {
    name: '',
    whitelistEnabled: false,
    whitelist: '',
    singlePlatform: false,
    targetPlatform: 'all',
    targetAppVersion: '',
    targetOsVersion: '',
    activeUserPercentageEnabled: false,
    activeUserPercentage: 10,
    totalUserPercentageEnabled: false,
    totalUserPercentage: 10,
    startTime: '',
    endTime: '',
    betaTitle: 'Beta测试邀请',
    betaMessage: '您被邀请参加我们的Beta测试计划！',
    actionUrl: '',
    buttonText: '立即加入',
  };
}
