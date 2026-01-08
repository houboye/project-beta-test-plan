library beta_testing_sdk;

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart' show canLaunchUrl, launchUrl;
import 'src/config.dart';
import 'src/cache_manager.dart';
import 'src/network_manager.dart';
import 'src/models/beta_info.dart';
import 'src/models/beta_response.dart';
import 'src/models/user_context.dart';
import 'src/ui/popup_widget.dart';
import 'src/ui/popup_builder.dart';

export 'src/config.dart';
export 'src/models/platform.dart';
export 'src/models/beta_info.dart';
export 'src/models/beta_response.dart';
export 'src/models/user_context.dart';
export 'src/ui/popup_widget.dart';
export 'src/ui/popup_builder.dart';

/// Beta测试SDK
class BetaTestingSDK {
  static final BetaTestingSDK _instance = BetaTestingSDK._internal();
  factory BetaTestingSDK() => _instance;
  BetaTestingSDK._internal();

  /// 弹窗监听器
  BTPopupListener? popupListener;

  /// 自定义弹窗构建器
  BTCustomPopupBuilder? customPopupBuilder;

  /// 当前用户上下文
  BTUserContext? _userContext;

  final _config = BTConfig();
  final _cacheManager = BTCacheManager();
  final _networkManager = BTNetworkManager();

  /// 配置SDK
  void configure({
    required String serverHost,
    bool debugMode = false,
  }) {
    _config.configure(serverHost: serverHost, debugMode: debugMode);
  }

  /// 设置用户信息
  void setUser({
    String? userId,
    String? appVersion,
    bool isActiveUser = false,
  }) {
    _userContext = BTUserContext(
      userId: userId,
      appVersion: appVersion ?? '1.0.0',
      isActiveUser: isActiveUser,
    );

    if (_config.debugMode) {
      debugPrint(
          '[BetaTestingSDK] User context set: userId=$userId, isActiveUser=$isActiveUser');
    }
  }

  /// 检查Beta测试资格
  Future<BTBetaResponse> checkBeta(
    BuildContext context, {
    bool forceCheck = false,
  }) async {
    if (_config.debugMode) {
      debugPrint('[BetaTestingSDK] Checking beta eligibility...');
    }

    // 检查缓存
    if (!forceCheck) {
      final cachedResponse = _cacheManager.getCachedResponse();
      if (cachedResponse != null) {
        _handleResponse(context, cachedResponse, fromCache: true);
        return cachedResponse;
      }
    }

    // 确保用户上下文存在
    final userContext = _userContext ?? BTUserContext();

    try {
      final response = await _networkManager.checkEligibility(userContext);

      // 缓存响应
      _cacheManager.cacheResponse(response);
      _handleResponse(context, response, fromCache: false);

      return response;
    } catch (e) {
      if (_config.debugMode) {
        debugPrint('[BetaTestingSDK] Check eligibility failed: $e');
      }

      // 尝试使用缓存
      final cachedResponse = _cacheManager.getCachedResponse();
      if (cachedResponse != null) {
        if (_config.debugMode) {
          debugPrint(
              '[BetaTestingSDK] Using expired cache due to network error');
        }
        _handleResponse(context, cachedResponse, fromCache: true);
        return cachedResponse;
      }

      rethrow;
    }
  }

  /// 仅检查资格，不展示弹窗
  Future<BTBetaResponse> checkEligibilityOnly({
    bool forceCheck = false,
  }) async {
    // 检查缓存
    if (!forceCheck) {
      final cachedResponse = _cacheManager.getCachedResponse();
      if (cachedResponse != null) {
        return cachedResponse;
      }
    }

    final userContext = _userContext ?? BTUserContext();
    final response = await _networkManager.checkEligibility(userContext);
    _cacheManager.cacheResponse(response);
    return response;
  }

  void _handleResponse(
    BuildContext context,
    BTBetaResponse response, {
    required bool fromCache,
  }) {
    if (!response.eligible || response.betaInfo == null) {
      if (_config.debugMode) {
        debugPrint('[BetaTestingSDK] User not eligible for beta');
      }
      return;
    }

    // 检查弹窗频率
    if (!_cacheManager.canShowPopup()) {
      if (_config.debugMode) {
        debugPrint('[BetaTestingSDK] Popup interval not reached');
      }
      return;
    }

    // 检查规则是否已展示
    final ruleId = response.ruleId;
    if (ruleId != null && _cacheManager.hasShownRule(ruleId)) {
      if (_config.debugMode) {
        debugPrint('[BetaTestingSDK] Rule already shown: $ruleId');
      }
      return;
    }

    // 展示弹窗
    _showPopup(context, response.betaInfo!, ruleId);
  }

  void _showPopup(BuildContext context, BTBetaInfo info, String? ruleId) {
    popupListener?.onPopupWillShow(info);

    void handleAction() {
      popupListener?.onPopupDidTapAction(info);
      _openUrl(info.actionUrl);
    }

    void handleDismiss() {
      if (ruleId != null) {
        _cacheManager.recordPopupShown(ruleId);
      }
      popupListener?.onPopupDidDismiss(info);
    }

    if (customPopupBuilder != null) {
      customPopupBuilder!.showPopup(
        context,
        info,
        onAction: handleAction,
        onDismiss: handleDismiss,
      );
    } else {
      BTPopupWidget.show(
        context,
        info,
        onAction: handleAction,
        onDismiss: handleDismiss,
      );
    }

    popupListener?.onPopupDidShow(info);

    if (_config.debugMode) {
      debugPrint('[BetaTestingSDK] Popup shown for beta test');
    }
  }

  Future<void> _openUrl(String urlString) async {
    try {
      final uri = Uri.parse(urlString);
      if (await canLaunchUrl(uri)) {
        await launchUrl(uri, mode: LaunchMode.externalApplication);
        if (_config.debugMode) {
          debugPrint('[BetaTestingSDK] URL opened: $urlString');
        }
      }
    } catch (e) {
      if (_config.debugMode) {
        debugPrint('[BetaTestingSDK] Failed to open URL: $e');
      }
    }
  }

  /// 清除所有缓存
  void clearCache() {
    _cacheManager.clearAll();
    if (_config.debugMode) {
      debugPrint('[BetaTestingSDK] Cache cleared');
    }
  }

  /// 重置弹窗展示状态
  void resetPopupState() {
    _cacheManager.clearAll();
    if (_config.debugMode) {
      debugPrint('[BetaTestingSDK] Popup state reset');
    }
  }
}

/// 使url_launcher可选，提供备用实现
Future<bool> canLaunchUrl(Uri url) async {
  return true;
}

Future<bool> launchUrl(Uri url, {LaunchMode mode = LaunchMode.platformDefault}) async {
  // 这里只是一个占位，实际应用中需要集成url_launcher包
  debugPrint('Would launch URL: $url');
  return true;
}

enum LaunchMode {
  platformDefault,
  inAppWebView,
  externalApplication,
  externalNonBrowserApplication,
}
