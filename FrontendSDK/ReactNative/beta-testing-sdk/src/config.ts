/**
 * SDK配置
 */
export interface BTConfigOptions {
  serverHost: string;
  debugMode?: boolean;
  apiPath?: string;
  requestTimeout?: number;
  popupIntervalHours?: number;
  cacheTTL?: number;
  maxRetryCount?: number;
  retryBaseInterval?: number;
}

class BTConfig {
  serverHost = '';
  apiPath = '/api/v1/beta/check';
  requestTimeout = 30000;
  debugMode = false;
  popupIntervalHours = 24;
  cacheTTL = 300000; // 5分钟
  maxRetryCount = 3;
  retryBaseInterval = 1000;

  configure(options: BTConfigOptions): void {
    this.serverHost = options.serverHost;
    this.debugMode = options.debugMode ?? false;
    
    if (options.apiPath) this.apiPath = options.apiPath;
    if (options.requestTimeout) this.requestTimeout = options.requestTimeout;
    if (options.popupIntervalHours) this.popupIntervalHours = options.popupIntervalHours;
    if (options.cacheTTL) this.cacheTTL = options.cacheTTL;
    if (options.maxRetryCount) this.maxRetryCount = options.maxRetryCount;
    if (options.retryBaseInterval) this.retryBaseInterval = options.retryBaseInterval;

    if (this.debugMode) {
      console.log(`[BetaTestingSDK] Configured with server: ${this.serverHost}`);
    }
  }

  get apiUrl(): string {
    return this.serverHost ? `${this.serverHost}${this.apiPath}` : '';
  }
}

export const config = new BTConfig();
