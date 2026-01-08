import { BTBetaResponse, parseBetaResponse } from './models/BetaResponse';
import { config } from './config';

/**
 * 缓存管理器
 */
class BTCacheManager {
  private cache: Map<string, unknown> = new Map();

  private static KEY_LAST_CHECK_TIME = 'last_check_time';
  private static KEY_LAST_RESPONSE = 'last_response';
  private static KEY_LAST_POPUP_TIME = 'last_popup_time';
  private static KEY_SHOWN_RULE_IDS = 'shown_rule_ids';

  /**
   * 缓存检查结果
   */
  cacheResponse(response: BTBetaResponse): void {
    this.cache.set(BTCacheManager.KEY_LAST_CHECK_TIME, Date.now());
    this.cache.set(BTCacheManager.KEY_LAST_RESPONSE, JSON.stringify(response));

    if (config.debugMode) {
      console.log('[BetaTestingSDK] Response cached');
    }
  }

  /**
   * 获取缓存的检查结果
   */
  getCachedResponse(): BTBetaResponse | null {
    const lastCheckTime = this.cache.get(BTCacheManager.KEY_LAST_CHECK_TIME) as number | undefined;
    if (!lastCheckTime) return null;

    // 检查缓存是否过期
    const elapsed = Date.now() - lastCheckTime;
    if (elapsed > config.cacheTTL) {
      if (config.debugMode) {
        console.log('[BetaTestingSDK] Cache expired');
      }
      this.clearResponseCache();
      return null;
    }

    const responseStr = this.cache.get(BTCacheManager.KEY_LAST_RESPONSE) as string | undefined;
    if (!responseStr) return null;

    try {
      const json = JSON.parse(responseStr);
      if (config.debugMode) {
        console.log('[BetaTestingSDK] Using cached response');
      }
      return parseBetaResponse(json);
    } catch (e) {
      console.error('[BetaTestingSDK] Failed to parse cached response:', e);
      return null;
    }
  }

  /**
   * 清除响应缓存
   */
  clearResponseCache(): void {
    this.cache.delete(BTCacheManager.KEY_LAST_CHECK_TIME);
    this.cache.delete(BTCacheManager.KEY_LAST_RESPONSE);
  }

  /**
   * 记录弹窗展示时间
   */
  recordPopupShown(ruleId: string): void {
    this.cache.set(BTCacheManager.KEY_LAST_POPUP_TIME, Date.now());

    const shownIds = this.getShownRuleIds();
    shownIds.add(ruleId);
    this.cache.set(BTCacheManager.KEY_SHOWN_RULE_IDS, Array.from(shownIds));
  }

  /**
   * 检查是否可以展示弹窗
   */
  canShowPopup(): boolean {
    const lastPopupTime = this.cache.get(BTCacheManager.KEY_LAST_POPUP_TIME) as number | undefined;
    if (!lastPopupTime) return true;

    const elapsed = Date.now() - lastPopupTime;
    const intervalMillis = config.popupIntervalHours * 3600 * 1000;

    return elapsed >= intervalMillis;
  }

  /**
   * 检查规则是否已展示过
   */
  hasShownRule(ruleId: string): boolean {
    return this.getShownRuleIds().has(ruleId);
  }

  private getShownRuleIds(): Set<string> {
    const ids = this.cache.get(BTCacheManager.KEY_SHOWN_RULE_IDS) as string[] | undefined;
    return new Set(ids || []);
  }

  /**
   * 清除所有缓存
   */
  clearAll(): void {
    this.cache.clear();
  }
}

export const cacheManager = new BTCacheManager();
