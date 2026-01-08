/**
 * Beta测试SDK配置类
 */
export interface BetaConfig {
  serverPort: number;
  debugMode: boolean;
  maxRulesPerPlatform: number;
  defaultCacheTtl: number;
}

const defaultConfig: BetaConfig = {
  serverPort: 8080,
  debugMode: false,
  maxRulesPerPlatform: 100,
  defaultCacheTtl: 300000 // 5分钟
};

let config: BetaConfig = { ...defaultConfig };

export function getConfig(): BetaConfig {
  return config;
}

export function setConfig(newConfig: Partial<BetaConfig>): void {
  config = { ...config, ...newConfig };
}

export function resetConfig(): void {
  config = { ...defaultConfig };
}
