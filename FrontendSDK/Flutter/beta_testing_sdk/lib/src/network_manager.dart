import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math';
import 'package:flutter/foundation.dart';
import 'config.dart';
import 'models/beta_response.dart';
import 'models/user_context.dart';

/// 网络错误类型
class BTNetworkError implements Exception {
  final String message;
  final int? statusCode;
  final dynamic cause;

  BTNetworkError(this.message, {this.statusCode, this.cause});

  @override
  String toString() => 'BTNetworkError: $message';
}

/// 网络请求管理器
class BTNetworkManager {
  static final BTNetworkManager _instance = BTNetworkManager._internal();
  factory BTNetworkManager() => _instance;
  BTNetworkManager._internal();

  final HttpClient _client = HttpClient();

  /// 检查Beta资格
  Future<BTBetaResponse> checkEligibility(BTUserContext context) async {
    return _performRequestWithRetry(context, 0);
  }

  Future<BTBetaResponse> _performRequestWithRetry(
    BTUserContext context,
    int retryCount,
  ) async {
    final config = BTConfig();
    final urlStr = config.apiUrl;

    if (urlStr.isEmpty) {
      throw BTNetworkError('Invalid API URL');
    }

    try {
      if (config.debugMode) {
        debugPrint('[BetaTestingSDK] Sending request to $urlStr');
      }

      final uri = Uri.parse(urlStr);
      final request = await _client.postUrl(uri);

      request.headers.set('Content-Type', 'application/json');

      final body = jsonEncode(context.toJson());
      request.write(body);

      final response = await request.close().timeout(config.requestTimeout);

      if (config.debugMode) {
        debugPrint('[BetaTestingSDK] Response status code: ${response.statusCode}');
      }

      if (response.statusCode != 200) {
        throw BTNetworkError(
          'Server error',
          statusCode: response.statusCode,
        );
      }

      final responseBody = await response.transform(utf8.decoder).join();
      final json = jsonDecode(responseBody) as Map<String, dynamic>;

      final result = BTBetaResponse.fromJson(json);

      if (config.debugMode) {
        debugPrint('[BetaTestingSDK] Response parsed: eligible=${result.eligible}');
      }

      return result;
    } catch (e) {
      if (config.debugMode) {
        debugPrint('[BetaTestingSDK] Network error: $e');
      }

      // 重试逻辑
      if (retryCount < config.maxRetryCount) {
        final delay = config.retryBaseInterval * pow(2, retryCount).toInt();

        if (config.debugMode) {
          debugPrint(
              '[BetaTestingSDK] Retrying in ${delay}ms (attempt ${retryCount + 1})');
        }

        await Future.delayed(Duration(milliseconds: delay));
        return _performRequestWithRetry(context, retryCount + 1);
      }

      throw BTNetworkError('Network error', cause: e);
    }
  }
}
