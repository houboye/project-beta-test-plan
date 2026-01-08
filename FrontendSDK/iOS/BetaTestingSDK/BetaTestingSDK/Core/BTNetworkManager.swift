//
//  BTNetworkManager.swift
//  BetaTestingSDK
//
//  网络请求管理
//

import Foundation

/// 网络错误类型
public enum BTNetworkError: Error {
    case invalidURL
    case invalidResponse
    case serverError(statusCode: Int)
    case parseError
    case networkError(Error)
    case timeout
}

/// 网络请求管理器
public class BTNetworkManager {
    /// 单例实例
    public static let shared = BTNetworkManager()
    
    private let session: URLSession
    
    private init() {
        let config = URLSessionConfiguration.default
        config.timeoutIntervalForRequest = BTConfig.shared.requestTimeout
        config.timeoutIntervalForResource = BTConfig.shared.requestTimeout * 2
        self.session = URLSession(configuration: config)
    }
    
    /// 检查Beta资格
    /// - Parameters:
    ///   - context: 用户上下文
    ///   - completion: 完成回调
    public func checkEligibility(context: BTUserContext, completion: @escaping (Result<BTBetaResponse, BTNetworkError>) -> Void) {
        performRequestWithRetry(context: context, retryCount: 0, completion: completion)
    }
    
    private func performRequestWithRetry(context: BTUserContext, retryCount: Int, completion: @escaping (Result<BTBetaResponse, BTNetworkError>) -> Void) {
        guard let url = BTConfig.shared.apiURL else {
            BTLogger.shared.error("Invalid API URL")
            completion(.failure(.invalidURL))
            return
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        do {
            let bodyData = try JSONSerialization.data(withJSONObject: context.toDictionary(), options: [])
            request.httpBody = bodyData
            
            BTLogger.shared.debug("Sending request to \(url)")
        } catch {
            BTLogger.shared.error("Failed to serialize request body: \(error)")
            completion(.failure(.parseError))
            return
        }
        
        let task = session.dataTask(with: request) { [weak self] data, response, error in
            if let error = error {
                BTLogger.shared.error("Network error: \(error.localizedDescription)")
                
                // 重试逻辑
                if retryCount < BTConfig.shared.maxRetryCount {
                    let delay = BTConfig.shared.retryBaseInterval * pow(2.0, Double(retryCount))
                    BTLogger.shared.info("Retrying in \(delay) seconds (attempt \(retryCount + 1))")
                    
                    DispatchQueue.global().asyncAfter(deadline: .now() + delay) {
                        self?.performRequestWithRetry(context: context, retryCount: retryCount + 1, completion: completion)
                    }
                    return
                }
                
                completion(.failure(.networkError(error)))
                return
            }
            
            guard let httpResponse = response as? HTTPURLResponse else {
                completion(.failure(.invalidResponse))
                return
            }
            
            BTLogger.shared.debug("Response status code: \(httpResponse.statusCode)")
            
            guard httpResponse.statusCode == 200 else {
                completion(.failure(.serverError(statusCode: httpResponse.statusCode)))
                return
            }
            
            guard let data = data else {
                completion(.failure(.invalidResponse))
                return
            }
            
            do {
                if let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String: Any] {
                    let response = BTBetaResponse.from(dictionary: json)
                    BTLogger.shared.debug("Response parsed: eligible=\(response.eligible)")
                    completion(.success(response))
                } else {
                    completion(.failure(.parseError))
                }
            } catch {
                BTLogger.shared.error("Failed to parse response: \(error)")
                completion(.failure(.parseError))
            }
        }
        
        task.resume()
    }
}
