package com.nox.boost

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nox.boost.ui.*
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private val permListener = Shizuku.OnRequestPermissionResultListener { _, grant ->
        // state sync via recomposition
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permListener)
        setContent { NoxTheme { BoostScreen() } }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permListener)
        super.onDestroy()
    }
}

@Composable
fun BoostScreen() {
    var gamePkg by remember { mutableStateOf("com.tencent.ig") }
    var results by remember { mutableStateOf<List<BoostResult>>(emptyList()) }
    var status by remember { mutableStateOf("cek shizuku...") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        status = when {
            !ShizukuHelper.isBinderAlive() -> "shizuku belum jalan — buka app Shizuku dulu"
            ShizukuHelper.hasPermission() -> "shizuku ok ✓"
            else -> {
                ShizukuHelper.requestPermission()
                "menunggu izin shizuku..."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RogBg)
            .padding(20.dp)
    ) {
        Text(
            "N O X B O O S T",
            color = RogRed,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            status,
            color = RogCyan,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = gamePkg,
            onValueChange = { gamePkg = it },
            label = { Text("package game (e.g. com.tencent.ig)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RogCyan,
                unfocusedBorderColor = RogRed,
                focusedTextColor = RogText,
                unfocusedTextColor = RogText
            )
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    busy = true
                    scope.launch {
                        results = BoostEngine.run(gamePkg)
                        busy = false
                    }
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = RogRed, contentColor = RogBg),
                modifier = Modifier.weight(1f)
            ) { Text(if (busy) "..." else "BOOST", fontWeight = FontWeight.Bold) }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        results = results + BoostEngine.restore()
                    }
                },
                enabled = !busy,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RogCyan)
            ) { Text("RESTORE") }
        }

        Spacer(Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, RogRed.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .background(RogPanel, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(results) { r ->
                Column {
                    Text(
                        "› ${r.module.uppercase()}",
                        color = RogCyan,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        r.output,
                        color = RogText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
