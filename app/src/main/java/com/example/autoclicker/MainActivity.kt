package com.example.autoclicker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class MainActivity : ComponentActivity() {

    private var floatingWindowManager: FloatingWindowManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        floatingWindowManager = FloatingWindowManager(this)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AutoClickerApp()
                }
            }
        }
    }

    @Composable
    fun AutoClickerApp() {
        var hasOverlay by remember { mutableStateOf(PermissionManager.hasOverlayPermission(this)) }
        var hasAccessibility by remember { mutableStateOf(PermissionManager.hasAccessibilityPermission(this, AutoClickAccessibilityService::class.java)) }
        var showOverlayDialog by remember { mutableStateOf(false) }
        var showAccessibilityDialog by remember { mutableStateOf(false) }

        // Update permissions when resuming
        val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasOverlay = PermissionManager.hasOverlayPermission(this@MainActivity)
                    hasAccessibility = PermissionManager.hasAccessibilityPermission(this@MainActivity, AutoClickAccessibilityService::class.java)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "点击器",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            PermissionStatusRow(
                permissionName = "悬浮窗权限",
                isGranted = hasOverlay
            )
            Spacer(modifier = Modifier.height(16.dp))
            PermissionStatusRow(
                permissionName = "无障碍服务",
                isGranted = hasAccessibility
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if (!hasOverlay) {
                        showOverlayDialog = true
                    } else if (!hasAccessibility) {
                        showAccessibilityDialog = true
                    } else {
                        // Both permissions granted, start floating window
                        floatingWindowManager?.show()
                        moveTaskToBack(true)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (hasOverlay && hasAccessibility) "开启服务" else "授予权限",
                    fontSize = 18.sp
                )
            }
        }

        if (showOverlayDialog) {
            AlertDialog(
                onDismissRequest = { showOverlayDialog = false },
                title = { Text("悬浮窗权限") },
                text = { Text("自动连点器需要“显示在其他应用上层”的权限，以显示控制面板和点击靶心。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showOverlayDialog = false
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        }
                    ) {
                        Text("去设置")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showOverlayDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        if (showAccessibilityDialog) {
            AlertDialog(
                onDismissRequest = { showAccessibilityDialog = false },
                title = { Text("无障碍服务") },
                text = { Text("自动连点器需要开启无障碍服务来模拟点击操作。请在设置的“已下载的服务”中找到“自动连点器”并开启。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showAccessibilityDialog = false
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            startActivity(intent)
                        }
                    ) {
                        Text("去设置")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAccessibilityDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }

    @Composable
    fun PermissionStatusRow(permissionName: String, isGranted: Boolean) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = permissionName, fontSize = 16.sp)
            Text(
                text = if (isGranted) "已授权" else "未授权",
                color = if (isGranted) Color(0xFF4CAF50) else Color(0xFFF44336),
                fontWeight = FontWeight.Bold
            )
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        floatingWindowManager?.hide()
    }
}
