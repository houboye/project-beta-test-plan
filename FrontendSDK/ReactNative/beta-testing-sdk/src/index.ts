import { Linking } from 'react-native';
import { config, BTConfigOptions } from './config';
import { cacheManager } from './cacheManager';
import { networkManager, BTNetworkError } from './networkManager';
import { BTBetaInfo } from './models/BetaInfo';
import { BTBetaResponse } from './models/BetaResponse';
import { BTUserContext, createUserContext } from './models/UserContext';
import { BTPopupListener, BTCustomPopupBuilder } from './ui/PopupBuilder';

export { BTBetaInfo } from './models/BetaInfo';
export { BTBetaResponse } from './models/BetaResponse';
export { BTUserContext, createUserContext } from './models/UserContext';
export { PopupModal } from './ui/PopupModal';
export { BTPopupListener, BTCustomPopupBuilder } from './ui/PopupBuilder';
export { BTNetworkError } from './networkManager';
export { config, BTConfigOptions } from './config';

/**
 * 弹窗状态
 */
export interface PopupState {
  visible: boolean;
  betaInfo: BTBetaInfo | null;
  onAction: () => void;
  onDismiss: () => void;
}

/**
 * Beta测试SDK
 */
class BetaTestingSDK {
  private userContext: BTUserContext | null = null;
  private _popupListener: BTPopupListener | null = null;
  private _customPopupBuilder: BTCustomPopupBuilder | null = null;
  private _popupStateCallback: ((state: PopupState) => void) | null = null;

  /**
   * 配置SDK
   */
  configure(options: BTConfigOptions): void {
    config.configure(options);
  }

  /**
   * 设置用户信息
   */
  setUser(options: {
    userId?: string;
    appVersion?: string;
    isActiveUser?: boolean;
  }): void {
    this.userContext = createUserContext(options);

    if (config.debugMode) {
      console.log(
        `[BetaTestingSDK] User context set: userId=${options.userId}, isActiveUser=${options.isActiveUser}`
      );
    }
  }

  /**
   * 设置弹窗监听器
   */
  set popupListener(listener: BTPopupListener | null) {
    this._popupListener = listener;
  }

  /**
   * 设置自定义弹窗构建器
   */
  set customPopupBuilder(builder: BTCustomPopupBuilder | null) {
    this._customPopupBuilder = builder;
  }

  /**
   * 设置弹窗状态回调（用于在React组件中控制弹窗）
   */
  setPopupStateCallback(callback: (state: PopupState) => void): void {
    this._popupStateCallback = callback;
  }

  /**
   * 检查Beta测试资格
   */
  async checkBeta(options?: { forceCheck?: boolean }): Promise<BTBetaResponse> {
    const forceCheck = options?.forceCheck ?? false;

    if (config.debugMode) {
      console.log('[BetaTestingSDK] Checking beta eligibility...');
    }

    // 检查缓存
    if (!forceCheck) {
      const cachedResponse = cacheManager.getCachedResponse();
      if (cachedResponse) {
        this.handleResponse(cachedResponse, true);
        return cachedResponse;
      }
    }

    // 确保用户上下文存在
    const context = this.userContext ?? createUserContext({});

    try {
      const response = await networkManager.checkEligibility(context);

      // 缓存响应
      cacheManager.cacheResponse(response);
      this.handleResponse(response, false);

      return response;
    } catch (e) {
      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Check eligibility failed: ${e}`);
      }

      // 尝试使用缓存
      const cachedResponse = cacheManager.getCachedResponse();
      if (cachedResponse) {
        if (config.debugMode) {
          console.log('[BetaTestingSDK] Using expired cache due to network error');
        }
        this.handleResponse(cachedResponse, true);
        return cachedResponse;
      }

      throw e;
    }
  }

  /**
   * 仅检查资格，不展示弹窗
   */
  async checkEligibilityOnly(options?: {
    forceCheck?: boolean;
  }): Promise<BTBetaResponse> {
    const forceCheck = options?.forceCheck ?? false;

    // 检查缓存
    if (!forceCheck) {
      const cachedResponse = cacheManager.getCachedResponse();
      if (cachedResponse) {
        return cachedResponse;
      }
    }

    const context = this.userContext ?? createUserContext({});
    const response = await networkManager.checkEligibility(context);
    cacheManager.cacheResponse(response);
    return response;
  }

  private handleResponse(response: BTBetaResponse, fromCache: boolean): void {
    if (!response.eligible || !response.betaInfo) {
      if (config.debugMode) {
        console.log('[BetaTestingSDK] User not eligible for beta');
      }
      return;
    }

    // 检查弹窗频率
    if (!cacheManager.canShowPopup()) {
      if (config.debugMode) {
        console.log('[BetaTestingSDK] Popup interval not reached');
      }
      return;
    }

    // 检查规则是否已展示
    const ruleId = response.ruleId;
    if (ruleId && cacheManager.hasShownRule(ruleId)) {
      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Rule already shown: ${ruleId}`);
      }
      return;
    }

    // 展示弹窗
    this.showPopup(response.betaInfo, ruleId);
  }

  private showPopup(info: BTBetaInfo, ruleId: string | undefined): void {
    this._popupListener?.onPopupWillShow?.(info);

    const handleAction = () => {
      this._popupListener?.onPopupDidTapAction?.(info);
      this.openUrl(info.actionUrl);
    };

    const handleDismiss = () => {
      if (ruleId) {
        cacheManager.recordPopupShown(ruleId);
      }
      this._popupListener?.onPopupDidDismiss?.(info);
    };

    if (this._customPopupBuilder) {
      this._customPopupBuilder.showPopup(info, handleAction, handleDismiss);
    } else if (this._popupStateCallback) {
      this._popupStateCallback({
        visible: true,
        betaInfo: info,
        onAction: handleAction,
        onDismiss: handleDismiss,
      });
    }

    this._popupListener?.onPopupDidShow?.(info);

    if (config.debugMode) {
      console.log('[BetaTestingSDK] Popup shown for beta test');
    }
  }

  private openUrl(urlString: string): void {
    Linking.openURL(urlString).catch((e) => {
      if (config.debugMode) {
        console.log(`[BetaTestingSDK] Failed to open URL: ${e}`);
      }
    });
  }

  /**
   * 清除所有缓存
   */
  clearCache(): void {
    cacheManager.clearAll();
    if (config.debugMode) {
      console.log('[BetaTestingSDK] Cache cleared');
    }
  }

  /**
   * 重置弹窗展示状态
   */
  resetPopupState(): void {
    cacheManager.clearAll();
    if (config.debugMode) {
      console.log('[BetaTestingSDK] Popup state reset');
    }
  }
}

export const betaTestingSDK = new BetaTestingSDK();
export default betaTestingSDK;
