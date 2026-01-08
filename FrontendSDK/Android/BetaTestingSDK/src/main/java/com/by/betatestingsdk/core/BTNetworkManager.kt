package com.by.betatestingsdk.core

import com.by.betatestingsdk.model.BTBetaResponse
import com.by.betatestingsdk.model.BTUserContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.pow

/**
 * 网络错误类型
 */
sealed class BTNetworkError : Exception() {
    object InvalidURL : BTNetworkError()
    object InvalidResponse : BTNetworkError()
    data class ServerError(val statusCode: Int) : BTNetworkError()
    object ParseError : BTNetworkError()
    data class NetworkError(override val cause: Throwable) : BTNetworkError()
    object Timeout : BTNetworkError()
}

/**
 * 网络请求管理器
 */
object BTNetworkManager {
    
    private val executor = Executors.newCachedThreadPool()
    
    /**
     * 检查Beta资格
     */
    fun checkEligibility(
        context: BTUserContext,
        callback: (Result<BTBetaResponse>) -> Unit
    ) {
        executor.execute {
            performRequestWithRetry(context, 0, callback)
        }
    }
    
    private fun performRequestWithRetry(
        context: BTUserContext,
        retryCount: Int,
        callback: (Result<BTBetaResponse>) -> Unit
    ) {
        val urlStr = BTConfig.apiUrl
        if (urlStr.isEmpty()) {
            BTLogger.e("Invalid API URL")
            callback(Result.failure(BTNetworkError.InvalidURL))
            return
        }
        
        try {
            BTLogger.d("Sending request to $urlStr")
            
            val url = URL(urlStr)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                connectTimeout = BTConfig.requestTimeout.toInt()
                readTimeout = BTConfig.requestTimeout.toInt()
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            
            // 写入请求体
            val requestBody = context.toJson().toString()
            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(requestBody)
                writer.flush()
            }
            
            val responseCode = connection.responseCode
            BTLogger.d("Response status code: $responseCode")
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                callback(Result.failure(BTNetworkError.ServerError(responseCode)))
                return
            }
            
            // 读取响应
            val responseBody = connection.inputStream.bufferedReader().use(BufferedReader::readText)
            
            val json = JSONObject(responseBody)
            val response = BTBetaResponse.fromJson(json)
            
            BTLogger.d("Response parsed: eligible=${response.eligible}")
            callback(Result.success(response))
            
        } catch (e: Exception) {
            BTLogger.e("Network error: ${e.message}", e)
            
            // 重试逻辑
            if (retryCount < BTConfig.maxRetryCount) {
                val delay = (BTConfig.retryBaseInterval * 2.0.pow(retryCount.toDouble())).toLong()
                BTLogger.i("Retrying in ${delay}ms (attempt ${retryCount + 1})")
                
                Thread.sleep(delay)
                performRequestWithRetry(context, retryCount + 1, callback)
                return
            }
            
            callback(Result.failure(BTNetworkError.NetworkError(e)))
        }
    }
}
