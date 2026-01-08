/// Beta测试信息
class BTBetaInfo {
  final String title;
  final String message;
  final String actionUrl;
  final String buttonText;

  BTBetaInfo({
    required this.title,
    required this.message,
    required this.actionUrl,
    required this.buttonText,
  });

  factory BTBetaInfo.fromJson(Map<String, dynamic> json) {
    return BTBetaInfo(
      title: json['title'] as String? ?? '',
      message: json['message'] as String? ?? '',
      actionUrl: json['actionUrl'] as String? ?? '',
      buttonText: json['buttonText'] as String? ?? '',
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'title': title,
      'message': message,
      'actionUrl': actionUrl,
      'buttonText': buttonText,
    };
  }
}
