package com.by.batetestingsdkdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.by.batetestingsdkdemo.ui.theme.BateTestingSDKDemoTheme
import com.by.betatestingsdk.BetaTestingSDK
import com.by.betatestingsdk.model.BTBetaInfo
import com.by.betatestingsdk.ui.BTPopupListener

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BateTestingSDKDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DemoScreen(
                        activity = this,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun DemoScreen(activity: ComponentActivity, modifier: Modifier = Modifier) {
    var serverHost by remember { mutableStateOf("http://10.255.0.0:8080") }
    var userId by remember { mutableStateOf("user_123") }
    var isActiveUser by remember { mutableStateOf(false) }
    var debugMode by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("等待检查...") }
    var isEligible by remember { mutableStateOf<Boolean?>(null) }
    var showSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    
    // 设置SDK监听器
    LaunchedEffect(Unit) {
        BetaTestingSDK.popupListener = object : BTPopupListener {
            override fun onPopupWillShow(info: BTBetaInfo) {
                println("弹窗将要展示: ${info.title}")
            }
            
            override fun onPopupDidShow(info: BTBetaInfo) {
                println("弹窗已展示: ${info.title}")
            }
            
            override fun onPopupDidTapAction(info: BTBetaInfo) {
                println("用户点击了操作按钮: ${info.actionUrl}")
            }
            
            override fun onPopupDidDismiss(info: BTBetaInfo) {
                println("弹窗已关闭")
            }
        }
    }
    
    fun setupSDK() {
        BetaTestingSDK.configure(serverHost, debugMode)
        BetaTestingSDK.setUser(context, userId, isActiveUser)
    }
    
    fun checkBeta(forceCheck: Boolean = false) {
        setupSDK()
        statusMessage = if (forceCheck) "强制检查中..." else "检查中..."
        isEligible = null
        
        BetaTestingSDK.checkBeta(activity, forceCheck) { result ->
            result.fold(
                onSuccess = { response ->
                    isEligible = response.eligible
                    statusMessage = if (response.eligible) {
                        "检查完成 - 符合条件"
                    } else {
                        "检查完成 - 不符合条件"
                    }
                    response.message?.let { msg ->
                        statusMessage += " ($msg)"
                    }
                },
                onFailure = { error ->
                    statusMessage = "检查失败: ${error.message}"
                    snackbarMessage = "检查失败: ${error.message}"
                    showSnackbar = true
                }
            )
        }
    }
    
    fun clearCache() {
        BetaTestingSDK.clearCache(context)
        statusMessage = "缓存已清除"
        isEligible = null
        snackbarMessage = "缓存已清除"
        showSnackbar = true
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // Logo
        Text(
            text = "⭐",
            fontSize = 60.sp
        )
        
        Text(
            text = "Beta Testing SDK",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "演示应用",
            fontSize = 14.sp,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 配置区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SDK配置",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "服务器地址", fontSize = 12.sp, color = Color.Gray)
                OutlinedTextField(
                    value = serverHost,
                    onValueChange = { serverHost = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(text = "用户ID", fontSize = 12.sp, color = Color.Gray)
                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "活跃用户")
                    Switch(
                        checked = isActiveUser,
                        onCheckedChange = { isActiveUser = it }
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "调试模式")
                    Switch(
                        checked = debugMode,
                        onCheckedChange = { debugMode = it }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 状态显示
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = when (isEligible) {
                        true -> Color(0xFF4CAF50)
                        false -> Color(0xFFF44336)
                        null -> Color.Gray
                    }
                    Surface(
                        modifier = Modifier.size(12.dp),
                        shape = MaterialTheme.shapes.small,
                        color = statusColor
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = statusMessage, fontSize = 14.sp)
                }
                
                isEligible?.let { eligible ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (eligible) "符合Beta测试条件 ✅" else "不符合条件 ❌",
                        fontWeight = FontWeight.Bold,
                        color = if (eligible) Color(0xFF4CAF50) else Color(0xFFF44336)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 操作按钮
        Button(
            onClick = { checkBeta(false) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text("检查Beta资格")
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
            onClick = { checkBeta(true) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
        ) {
            Text("强制检查（忽略缓存）")
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
            onClick = { clearCache() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
        ) {
            Text("清除缓存")
        }
    }
    
    if (showSnackbar) {
        Snackbar(
            modifier = Modifier.padding(16.dp),
            action = {
                TextButton(onClick = { showSnackbar = false }) {
                    Text("确定")
                }
            }
        ) {
            Text(snackbarMessage)
        }
    }
}
