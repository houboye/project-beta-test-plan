import 'package:flutter/material.dart';
import '../models/beta_info.dart';

/// 默认弹窗Widget
class BTPopupWidget extends StatelessWidget {
  final BTBetaInfo betaInfo;
  final VoidCallback onAction;
  final VoidCallback onDismiss;

  const BTPopupWidget({
    super.key,
    required this.betaInfo,
    required this.onAction,
    required this.onDismiss,
  });

  @override
  Widget build(BuildContext context) {
    return Dialog(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
      ),
      child: Container(
        padding: const EdgeInsets.all(24),
        constraints: const BoxConstraints(maxWidth: 320),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // 图标
            Container(
              width: 60,
              height: 60,
              decoration: BoxDecoration(
                color: Colors.blue.withOpacity(0.1),
                shape: BoxShape.circle,
              ),
              child: const Icon(
                Icons.star,
                size: 32,
                color: Colors.blue,
              ),
            ),
            const SizedBox(height: 16),

            // 标题
            Text(
              betaInfo.title,
              style: const TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
                color: Color(0xFF1A1A1A),
              ),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 12),

            // 消息
            Text(
              betaInfo.message,
              style: const TextStyle(
                fontSize: 15,
                color: Color(0xFF666666),
              ),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 24),

            // 操作按钮
            SizedBox(
              width: double.infinity,
              height: 50,
              child: ElevatedButton(
                onPressed: () {
                  Navigator.of(context).pop();
                  onAction();
                },
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.blue,
                  foregroundColor: Colors.white,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                child: Text(
                  betaInfo.buttonText,
                  style: const TextStyle(
                    fontSize: 17,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ),
            const SizedBox(height: 12),

            // 关闭按钮
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
                onDismiss();
              },
              child: const Text(
                '稍后再说',
                style: TextStyle(
                  fontSize: 15,
                  color: Color(0xFF808080),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// 显示弹窗
  static Future<void> show(
    BuildContext context,
    BTBetaInfo betaInfo, {
    required VoidCallback onAction,
    required VoidCallback onDismiss,
  }) {
    return showDialog(
      context: context,
      barrierDismissible: true,
      builder: (context) => BTPopupWidget(
        betaInfo: betaInfo,
        onAction: onAction,
        onDismiss: onDismiss,
      ),
    ).then((_) => onDismiss());
  }
}
