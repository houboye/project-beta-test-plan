import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'models/beta_response.dart';
import 'config.dart';

/// 缓存管理器
class BTCacheManager {
  static final BTCacheManager _instance = BTCacheManager._internal();
  factory BTCacheManager() => _instance;
  BTCacheManager._internal();

  // 使用内存缓存（Flutter中可以替换为shared_preferences）
  final Map<String, dynamic> _cache = {};

  static const String _keyLastCheckTime = 'last_check_time';
  static const String _keyLastResponse = 'last_response';
  static const String _keyLastPopupTime = 'last_popup_time';
  static const String _keyShownRuleIds = 'shown_rule_ids';

  /// 缓存检查结果
  void cacheResponse(BTBetaResponse response) {
    _cache[_keyLastCheckTime] = DateTime.now().millisecondsSinceEpoch;
    _cache[_keyLastResponse] = jsonEncode(response.toJson());

    if (BTConfig().debugMode) {
      debugPrint('[BetaTestingSDK] Response cached');
    }
  }

  /// 获取缓存的检查结果
  BTBetaResponse? getCachedResponse() {
    final lastCheckTime = _cache[_keyLastCheckTime] as int?;
    if (lastCheckTime == null) return null;

    // 检查缓存是否过期
    final elapsed = DateTime.now().millisecondsSinceEpoch - lastCheckTime;
    if (elapsed > BTConfig().cacheTTL.inMilliseconds) {
      if (BTConfig().debugMode) {
        debugPrint('[BetaTestingSDK] Cache expired');
      }
      clearResponseCache();
      return null;
    }

    final responseStr = _cache[_keyLastResponse] as String?;
    if (responseStr == null) return null;

    try {
      final json = jsonDecode(responseStr) as Map<String, dynamic>;
      if (BTConfig().debugMode) {
        debugPrint('[BetaTestingSDK] Using cached response');
      }
      return BTBetaResponse.fromJson(json);
    } catch (e) {
      debugPrint('[BetaTestingSDK] Failed to parse cached response: $e');
      return null;
    }
  }

  /// 清除响应缓存
  void clearResponseCache() {
    _cache.remove(_keyLastCheckTime);
    _cache.remove(_keyLastResponse);
  }

  /// 记录弹窗展示时间
  void recordPopupShown(String ruleId) {
    _cache[_keyLastPopupTime] = DateTime.now().millisecondsSinceEpoch;

    final shownIds = getShownRuleIds();
    shownIds.add(ruleId);
    _cache[_keyShownRuleIds] = shownIds.toList();
  }

  /// 检查是否可以展示弹窗
  bool canShowPopup() {
    final lastPopupTime = _cache[_keyLastPopupTime] as int?;
    if (lastPopupTime == null) return true;

    final elapsed = DateTime.now().millisecondsSinceEpoch - lastPopupTime;
    final intervalMillis = BTConfig().popupIntervalHours * 3600 * 1000;

    return elapsed >= intervalMillis;
  }

  /// 检查规则是否已展示过
  bool hasShownRule(String ruleId) {
    return getShownRuleIds().contains(ruleId);
  }

  Set<String> getShownRuleIds() {
    final ids = _cache[_keyShownRuleIds] as List<dynamic>?;
    if (ids == null) return {};
    return ids.map((e) => e.toString()).toSet();
  }

  /// 清除所有缓存
  void clearAll() {
    _cache.clear();
  }
}
