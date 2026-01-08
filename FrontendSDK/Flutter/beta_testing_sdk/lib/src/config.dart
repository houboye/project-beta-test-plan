/// SDK配置类
class BTConfig {
  static final BTConfig _instance = BTConfig._internal();
  factory BTConfig() => _instance;
  BTConfig._internal();

  /// 服务端域名
  String serverHost = '';

  /// API路径
  String apiPath = '/api/v1/beta/check';

  /// 请求超时时间（秒）
  Duration requestTimeout = const Duration(seconds: 30);

  /// 是否启用调试模式
  bool debugMode = false;

  /// 弹窗展示频率控制（小时）
  int popupIntervalHours = 24;

  /// 缓存有效期（秒）
  Duration cacheTTL = const Duration(seconds: 300);

  /// 请求失败重试次数
  int maxRetryCount = 3;

  /// 重试间隔基数（毫秒）
  int retryBaseInterval = 1000;

  /// 配置SDK
  void configure({
    required String serverHost,
    bool debugMode = false,
  }) {
    this.serverHost = serverHost;
    this.debugMode = debugMode;

    if (debugMode) {
      print('[BetaTestingSDK] Configured with server: $serverHost');
    }
  }

  /// 完整的API URL
  String get apiUrl => serverHost.isNotEmpty ? '$serverHost$apiPath' : '';
}
