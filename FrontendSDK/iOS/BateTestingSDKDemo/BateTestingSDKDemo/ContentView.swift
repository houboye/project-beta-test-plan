//
//  ContentView.swift
//  BateTestingSDKDemo
//
//  Beta测试SDK演示应用
//
//  集成步骤：
//  1. 在 Xcode 中，将 BetaTestingSDK/BetaTestingSDK/ 文件夹拖入此项目
//  2. 选择 "Copy items if needed" 和 "Create groups"
//  3. 运行项目即可
//

import SwiftUI

struct ContentView: View {
    @State private var serverHost = "http://10.255.0.0:8080"
    @State private var userId = "user_123"
    @State private var isActiveUser = false
    @State private var debugMode = true
    @State private var statusMessage = "等待检查..."
    @State private var isEligible: Bool?
    @State private var showAlert = false
    @State private var alertMessage = ""
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 24) {
                    // Logo
                    Image(systemName: "star.circle.fill")
                        .resizable()
                        .frame(width: 80, height: 80)
                        .foregroundColor(.blue)
                        .padding(.top, 20)
                    
                    Text("Beta Testing SDK")
                        .font(.title)
                        .fontWeight(.bold)
                    
                    Text("演示应用")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                    
                    // 配置区域
                    VStack(alignment: .leading, spacing: 16) {
                        Text("SDK配置")
                            .font(.headline)
                        
                        VStack(alignment: .leading, spacing: 8) {
                            Text("服务器地址")
                                .font(.caption)
                                .foregroundColor(.secondary)
                            TextField("服务器地址", text: $serverHost)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .autocapitalization(.none)
                                .disableAutocorrection(true)
                        }
                        
                        VStack(alignment: .leading, spacing: 8) {
                            Text("用户ID")
                                .font(.caption)
                                .foregroundColor(.secondary)
                            TextField("用户ID", text: $userId)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .autocapitalization(.none)
                        }
                        
                        Toggle("活跃用户", isOn: $isActiveUser)
                        Toggle("调试模式", isOn: $debugMode)
                    }
                    .padding()
                    .background(Color(.systemGray6))
                    .cornerRadius(12)
                    
                    // 状态显示
                    VStack(spacing: 12) {
                        HStack {
                            Circle()
                                .fill(statusColor)
                                .frame(width: 12, height: 12)
                            Text(statusMessage)
                                .font(.subheadline)
                        }
                        
                        if let eligible = isEligible {
                            Text(eligible ? "符合Beta测试条件 ✅" : "不符合条件 ❌")
                                .font(.headline)
                                .foregroundColor(eligible ? .green : .red)
                        }
                    }
                    .padding()
                    .frame(maxWidth: .infinity)
                    .background(Color(.systemGray6))
                    .cornerRadius(12)
                    
                    // 操作按钮
                    VStack(spacing: 12) {
                        Button(action: checkBeta) {
                            HStack {
                                Image(systemName: "checkmark.circle")
                                Text("检查Beta资格")
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(Color.blue)
                            .foregroundColor(.white)
                            .cornerRadius(12)
                        }
                        
                        Button(action: forceCheck) {
                            HStack {
                                Image(systemName: "arrow.clockwise")
                                Text("强制检查（忽略缓存）")
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(Color.orange)
                            .foregroundColor(.white)
                            .cornerRadius(12)
                        }
                        
                        Button(action: clearCache) {
                            HStack {
                                Image(systemName: "trash")
                                Text("清除缓存")
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(Color.red)
                            .foregroundColor(.white)
                            .cornerRadius(12)
                        }
                    }
                    
                    Spacer()
                }
                .padding()
            }
            .navigationTitle("SDK Demo")
            .navigationBarTitleDisplayMode(.inline)
        }
        .alert(isPresented: $showAlert) {
            Alert(title: Text("提示"), message: Text(alertMessage), dismissButton: .default(Text("确定")))
        }
        .onAppear {
            setupSDK()
        }
    }
    
    private var statusColor: Color {
        if isEligible == nil {
            return .gray
        }
        return isEligible == true ? .green : .red
    }
    
    private func setupSDK() {
        // 配置SDK
        BetaTestingSDK.shared.configure(serverHost: serverHost, debugMode: debugMode)
        BetaTestingSDK.shared.setUser(userId: userId, isActiveUser: isActiveUser)
        
        // 设置委托
        BetaTestingSDK.shared.delegate = PopupDelegateImpl.shared
    }
    
    private func checkBeta() {
        updateSDKConfig()
        statusMessage = "检查中..."
        isEligible = nil
        
        // 获取当前窗口场景
        guard let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
              let rootVC = windowScene.windows.first?.rootViewController else {
            alertMessage = "无法获取视图控制器"
            showAlert = true
            return
        }
        
        BetaTestingSDK.shared.checkBeta(in: rootVC) { result in
            switch result {
            case .success(let response):
                isEligible = response.eligible
                statusMessage = response.eligible ? "检查完成 - 符合条件" : "检查完成 - 不符合条件"
                if let message = response.message {
                    statusMessage += " (\(message))"
                }
            case .failure(let error):
                statusMessage = "检查失败: \(error.localizedDescription)"
                alertMessage = "检查失败: \(error.localizedDescription)"
                showAlert = true
            }
        }
    }
    
    private func forceCheck() {
        updateSDKConfig()
        statusMessage = "强制检查中..."
        isEligible = nil
        
        guard let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
              let rootVC = windowScene.windows.first?.rootViewController else {
            alertMessage = "无法获取视图控制器"
            showAlert = true
            return
        }
        
        BetaTestingSDK.shared.checkBeta(in: rootVC, forceCheck: true) { result in
            switch result {
            case .success(let response):
                isEligible = response.eligible
                statusMessage = response.eligible ? "检查完成 - 符合条件" : "检查完成 - 不符合条件"
            case .failure(let error):
                statusMessage = "检查失败: \(error.localizedDescription)"
            }
        }
    }
    
    private func clearCache() {
        BetaTestingSDK.shared.clearCache()
        statusMessage = "缓存已清除"
        isEligible = nil
        alertMessage = "缓存已清除"
        showAlert = true
    }
    
    private func updateSDKConfig() {
        BetaTestingSDK.shared.configure(serverHost: serverHost, debugMode: debugMode)
        BetaTestingSDK.shared.setUser(userId: userId, isActiveUser: isActiveUser)
    }
}

// 弹窗委托实现
class PopupDelegateImpl: BTPopupDelegate {
    static let shared = PopupDelegateImpl()
    
    func popupWillShow(_ info: BTBetaInfo) {
        print("弹窗将要展示: \(info.title)")
    }
    
    func popupDidShow(_ info: BTBetaInfo) {
        print("弹窗已展示: \(info.title)")
    }
    
    func popupDidTapAction(_ info: BTBetaInfo) {
        print("用户点击了操作按钮: \(info.actionUrl)")
    }
    
    func popupDidDismiss(_ info: BTBetaInfo) {
        print("弹窗已关闭")
    }
}

#Preview {
    ContentView()
}
