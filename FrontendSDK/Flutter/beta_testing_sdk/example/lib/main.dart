import 'package:flutter/material.dart';
import 'package:beta_testing_sdk/beta_testing_sdk.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Beta Testing SDK Demo',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.blue),
        useMaterial3: true,
      ),
      home: const DemoPage(),
    );
  }
}

class DemoPage extends StatefulWidget {
  const DemoPage({super.key});

  @override
  State<DemoPage> createState() => _DemoPageState();
}

class _DemoPageState extends State<DemoPage> implements BTPopupListener {
  final _serverHostController = TextEditingController(text: 'http://localhost:8080');
  final _userIdController = TextEditingController(text: 'user_123');
  bool _isActiveUser = false;
  bool _debugMode = true;
  String _statusMessage = '等待检查...';
  bool? _isEligible;

  @override
  void initState() {
    super.initState();
    _setupSDK();
  }

  void _setupSDK() {
    BetaTestingSDK().configure(
      serverHost: _serverHostController.text,
      debugMode: _debugMode,
    );
    BetaTestingSDK().setUser(
      userId: _userIdController.text,
      isActiveUser: _isActiveUser,
    );
    BetaTestingSDK().popupListener = this;
  }

  Future<void> _checkBeta({bool forceCheck = false}) async {
    _setupSDK();
    setState(() {
      _statusMessage = forceCheck ? '强制检查中...' : '检查中...';
      _isEligible = null;
    });

    try {
      final response = await BetaTestingSDK().checkBeta(
        context,
        forceCheck: forceCheck,
      );

      setState(() {
        _isEligible = response.eligible;
        _statusMessage = response.eligible ? '检查完成 - 符合条件' : '检查完成 - 不符合条件';
        if (response.message != null) {
          _statusMessage += ' (${response.message})';
        }
      });
    } catch (e) {
      setState(() {
        _statusMessage = '检查失败: $e';
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('检查失败: $e')),
        );
      }
    }
  }

  void _clearCache() {
    BetaTestingSDK().clearCache();
    setState(() {
      _statusMessage = '缓存已清除';
      _isEligible = null;
    });
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('缓存已清除')),
    );
  }

  @override
  void onPopupWillShow(BTBetaInfo info) {
    debugPrint('弹窗将要展示: ${info.title}');
  }

  @override
  void onPopupDidShow(BTBetaInfo info) {
    debugPrint('弹窗已展示: ${info.title}');
  }

  @override
  void onPopupDidTapAction(BTBetaInfo info) {
    debugPrint('用户点击了操作按钮: ${info.actionUrl}');
  }

  @override
  void onPopupDidDismiss(BTBetaInfo info) {
    debugPrint('弹窗已关闭');
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('SDK Demo'),
        centerTitle: true,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            const SizedBox(height: 20),
            
            // Logo
            const Icon(
              Icons.star,
              size: 80,
              color: Colors.blue,
            ),
            const SizedBox(height: 8),
            const Text(
              'Beta Testing SDK',
              style: TextStyle(
                fontSize: 24,
                fontWeight: FontWeight.bold,
              ),
            ),
            const Text(
              '演示应用',
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey,
              ),
            ),
            const SizedBox(height: 24),

            // 配置区域
            Card(
              color: Colors.grey[100],
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      'SDK配置',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 16,
                      ),
                    ),
                    const SizedBox(height: 16),
                    const Text('服务器地址', style: TextStyle(fontSize: 12, color: Colors.grey)),
                    TextField(
                      controller: _serverHostController,
                      decoration: const InputDecoration(
                        border: OutlineInputBorder(),
                        isDense: true,
                      ),
                    ),
                    const SizedBox(height: 12),
                    const Text('用户ID', style: TextStyle(fontSize: 12, color: Colors.grey)),
                    TextField(
                      controller: _userIdController,
                      decoration: const InputDecoration(
                        border: OutlineInputBorder(),
                        isDense: true,
                      ),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text('活跃用户'),
                        Switch(
                          value: _isActiveUser,
                          onChanged: (value) => setState(() => _isActiveUser = value),
                        ),
                      ],
                    ),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text('调试模式'),
                        Switch(
                          value: _debugMode,
                          onChanged: (value) => setState(() => _debugMode = value),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),

            // 状态显示
            Card(
              color: Colors.grey[100],
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Container(
                          width: 12,
                          height: 12,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: _isEligible == null
                                ? Colors.grey
                                : (_isEligible! ? Colors.green : Colors.red),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Flexible(
                          child: Text(
                            _statusMessage,
                            style: const TextStyle(fontSize: 14),
                          ),
                        ),
                      ],
                    ),
                    if (_isEligible != null) ...[
                      const SizedBox(height: 8),
                      Text(
                        _isEligible! ? '符合Beta测试条件 ✅' : '不符合条件 ❌',
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          color: _isEligible! ? Colors.green : Colors.red,
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),

            // 操作按钮
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: () => _checkBeta(),
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.blue,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
                child: const Text('检查Beta资格'),
              ),
            ),
            const SizedBox(height: 12),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: () => _checkBeta(forceCheck: true),
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.orange,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
                child: const Text('强制检查（忽略缓存）'),
              ),
            ),
            const SizedBox(height: 12),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: _clearCache,
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.red,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
                child: const Text('清除缓存'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  @override
  void dispose() {
    _serverHostController.dispose();
    _userIdController.dispose();
    super.dispose();
  }
}
