import { BTBetaInfo } from '../models/BetaInfo';

/**
 * 弹窗事件监听器
 */
export interface BTPopupListener {
  onPopupWillShow?: (info: BTBetaInfo) => void;
  onPopupDidShow?: (info: BTBetaInfo) => void;
  onPopupDidTapAction?: (info: BTBetaInfo) => void;
  onPopupDidDismiss?: (info: BTBetaInfo) => void;
}

/**
 * 自定义弹窗构建器
 */
export interface BTCustomPopupBuilder {
  /**
   * 展示弹窗
   */
  showPopup: (
    info: BTBetaInfo,
    onAction: () => void,
    onDismiss: () => void
  ) => void;
}
