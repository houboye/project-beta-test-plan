import 'package:flutter/material.dart';
import '../models/beta_info.dart';

/// 弹窗事件监听器
abstract class BTPopupListener {
  void onPopupWillShow(BTBetaInfo info) {}
  void onPopupDidShow(BTBetaInfo info) {}
  void onPopupDidTapAction(BTBetaInfo info) {}
  void onPopupDidDismiss(BTBetaInfo info) {}
}

/// 自定义弹窗构建器
abstract class BTCustomPopupBuilder {
  /// 构建自定义弹窗Widget
  Widget buildPopup(
    BuildContext context,
    BTBetaInfo info, {
    required VoidCallback onAction,
    required VoidCallback onDismiss,
  });

  /// 显示弹窗
  Future<void> showPopup(
    BuildContext context,
    BTBetaInfo info, {
    required VoidCallback onAction,
    required VoidCallback onDismiss,
  });
}
