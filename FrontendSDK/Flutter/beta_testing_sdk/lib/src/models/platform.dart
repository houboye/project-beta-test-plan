/// 平台枚举
enum BTPlatform {
  iOS('iOS'),
  android('Android'),
  all('all');

  final String value;
  const BTPlatform(this.value);

  static BTPlatform fromString(String? value) {
    if (value == null) return BTPlatform.all;
    switch (value.toLowerCase()) {
      case 'ios':
        return BTPlatform.iOS;
      case 'android':
        return BTPlatform.android;
      default:
        return BTPlatform.all;
    }
  }
}
