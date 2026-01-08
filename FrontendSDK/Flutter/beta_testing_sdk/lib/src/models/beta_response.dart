import 'beta_info.dart';

/// Beta检查响应
class BTBetaResponse {
  final bool eligible;
  final BTBetaInfo? betaInfo;
  final String? ruleId;
  final String? message;

  BTBetaResponse({
    required this.eligible,
    this.betaInfo,
    this.ruleId,
    this.message,
  });

  factory BTBetaResponse.fromJson(Map<String, dynamic> json) {
    return BTBetaResponse(
      eligible: json['eligible'] as bool? ?? false,
      betaInfo: json['betaInfo'] != null
          ? BTBetaInfo.fromJson(json['betaInfo'] as Map<String, dynamic>)
          : null,
      ruleId: json['ruleId'] as String?,
      message: json['message'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{
      'eligible': eligible,
    };
    if (betaInfo != null) {
      map['betaInfo'] = betaInfo!.toJson();
    }
    if (ruleId != null) {
      map['ruleId'] = ruleId;
    }
    if (message != null) {
      map['message'] = message;
    }
    return map;
  }
}
