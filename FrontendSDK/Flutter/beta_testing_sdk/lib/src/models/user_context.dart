import 'dart:io';

/// 用户上下文信息
class BTUserContext {
  String? userId;
  final String platform;
  String appVersion;
  String osVersion;
  String deviceId;
  bool isActiveUser;

  BTUserContext({
    this.userId,
    String? platform,
    this.appVersion = '1.0.0',
    String? osVersion,
    String? deviceId,
    this.isActiveUser = false,
  })  : platform = platform ?? _getPlatform(),
        osVersion = osVersion ?? _getOsVersion(),
        deviceId = deviceId ?? _generateDeviceId();

  static String _getPlatform() {
    if (Platform.isIOS) return 'iOS';
    if (Platform.isAndroid) return 'Android';
    return 'unknown';
  }

  static String _getOsVersion() {
    return Platform.operatingSystemVersion;
  }

  static String _generateDeviceId() {
    // 生成一个简单的设备ID（实际应用中应使用更可靠的方法）
    return DateTime.now().millisecondsSinceEpoch.toString();
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{
      'platform': platform,
      'appVersion': appVersion,
      'osVersion': osVersion,
      'deviceId': deviceId,
      'isActiveUser': isActiveUser,
    };
    if (userId != null) {
      map['userId'] = userId;
    }
    return map;
  }
}
