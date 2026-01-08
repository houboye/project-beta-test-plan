import { BTBetaResponse, parseBetaResponse } from './models/BetaResponse';
import { BTUserContext } from './models/UserContext';
import { config } from './config';

/**
 * 网络错误
 */
export class BTNetworkError extends Error {
  statusCode?: number;
  cause?: Error;

  constructor(message: string, options?: { statusCode?: number; cause?: Error }) {
    super(message);
    this.name = 'BTNetworkError';
    this.statusCode = options?.statusCode;
    this.cause = options?.cause;
  }
}

/**
 * 网络请求管理器
 */
class BTNetworkManager {
  /**
   * 检查Beta资格
   */
  async checkEligibility(context: BTUserContext): Promise<BTBetaResponse> {
    return this.performRequestWithRetry(context, 0);
  }

  private async performRequestWithRetry(
    context: BTUserContext,
    retryCount: number
  ): Promise<BTBetaResponse> {
    const urlStr = config.apiUrl;

    if (!urlStr) {
      throw new BTNetworkError('Invalid API URL');
    }

    try {
      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Sending request to ${urlStr}`);
      }

      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), config.requestTimeout);

      const response = await fetch(urlStr, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(context),
        signal: controller.signal,
      });

      clearTimeout(timeoutId);

      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Response status code: ${response.status}`);
      }

      if (!response.ok) {
        throw new BTNetworkError('Server error', { statusCode: response.status });
      }

      const json = await response.json();
      const result = parseBetaResponse(json);

      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Response parsed: eligible=${result.eligible}`);
      }

      return result;
    } catch (e) {
      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Network error: ${e}`);
      }

      // 重试逻辑
      if (retryCount < config.maxRetryCount) {
        const delay = config.retryBaseInterval * Math.pow(2, retryCount);

        if (config.debugMode) {
          console.log(
            `[BetaTestingSDK] Retrying in ${delay}ms (attempt ${retryCount + 1})`
          );
        }

        await new Promise((resolve) => setTimeout(resolve, delay));
        return this.performRequestWithRetry(context, retryCount + 1);
      }

      throw new BTNetworkError('Network error', { cause: e as Error });
    }
  }
}

export const networkManager = new BTNetworkManager();
