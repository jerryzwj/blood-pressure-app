package com.bloodpressure.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.data.Store
import com.bloodpressure.app.data.UpdateChecker
import com.bloodpressure.app.data.UpdateInfo
import com.bloodpressure.app.data.WdConfig
import com.bloodpressure.app.data.WebdavClient
import com.bloodpressure.app.model.Medicine
import com.bloodpressure.app.ui.components.BpCard
import com.bloodpressure.app.ui.components.BpPageTitle
import com.bloodpressure.app.ui.components.ConfirmDialog
import com.bloodpressure.app.ui.components.UpdateDialog
import com.bloodpressure.app.ui.components.bpPressable
import com.bloodpressure.app.ui.theme.RedAlert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var meds by remember { mutableStateOf<List<Medicine>>(emptyList()) }
    var medName by remember { mutableStateOf("") }
    var medDose by remember { mutableStateOf("") }
    var medUnit by remember { mutableStateOf("片") }

    var wdUrl by remember { mutableStateOf("") }
    var wdUser by remember { mutableStateOf("") }
    var wdPass by remember { mutableStateOf("") }
    var lastBackup by remember { mutableStateOf("") }
    var wdMsg by remember { mutableStateOf("") }
    var wdOk by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf(false) }

    var pendingMedId by remember { mutableStateOf("") }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun config() = WdConfig(wdUrl.trim(), wdUser.trim(), wdPass)

    fun runWd(action: suspend () -> Unit) {
        busy = true
        wdMsg = ""
        scope.launch(Dispatchers.IO) {
            try {
                action()
            } catch (e: Exception) {
                wdOk = false
                wdMsg = e.message ?: "操作失败"
            } finally {
                busy = false
            }
        }
    }

    fun checkUpdate() {
        if (checking) return
        checking = true
        val current = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1"
        } catch (e: Exception) { "0.1" }
        scope.launch(Dispatchers.IO) {
            try {
                val info = UpdateChecker.check(current)
                withContext(Dispatchers.Main) {
                    if (info != null) updateInfo = info
                    else Toast.makeText(context, "已是最新版本", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "检查失败：${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                checking = false
            }
        }
    }

    fun download(url: String) {
        runCatching {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            context.startActivity(intent)
        }
    }

    fun load() {
        meds = Store.fetchMedicines(context)
        val cfg = Store.getWebdavConfig(context)
        wdUrl = cfg["url"] ?: ""
        wdUser = cfg["username"] ?: ""
        wdPass = cfg["password"] ?: ""
        lastBackup = Store.getLastBackupTime(context)
    }

    LaunchedEffect(Unit) { load() }

    val versionName = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1"
    } catch (e: Exception) {
        "0.1"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        BpPageTitle("我的", Modifier.padding(top = 12.dp, bottom = 12.dp))

        BpCard {
            Text("常用药品", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
            Text("服药打卡会按这些药品生成", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(12.dp))
            if (meds.isEmpty()) {
                Text("还没有添加药品", fontSize = 13.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp))
            } else {
                meds.forEach { med ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(med.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurface)
                            Text("  ${med.dose}${med.unit}", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(scheme.error.copy(alpha = 0.10f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .bpPressable { pendingMedId = med._id }
                        ) {
                            Text("删除", fontSize = 12.sp, color = scheme.error, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WdField(medName, { medName = it }, "药名", Modifier.weight(1f))
                WdField(medDose, { medDose = it }, "剂量", Modifier.width(74.dp))
                WdField(medUnit, { medUnit = it }, "单位", Modifier.width(74.dp))
            }
            Spacer(Modifier.height(10.dp))
            ActionButton("添加药品", scheme.primary, scheme.onPrimary, Modifier.fillMaxWidth(), busy = false, enabled = true) {
                if (medName.isBlank()) return@ActionButton
                Store.addMedicine(
                    context,
                    Medicine(
                        _id = Store.genId(),
                        enabled = true,
                        createdAt = Store.nowIso(),
                        name = medName.trim(),
                        dose = medDose.ifBlank { "1" },
                        unit = medUnit.ifBlank { "片" }
                    )
                )
                medName = ""; medDose = ""; medUnit = "片"
                load()
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Text("云端同步 WebDAV", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
            Text("支持坚果云、Nextcloud 等，记录后自动备份", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(12.dp))
            WdField(wdUrl, { wdUrl = it }, "WebDAV 地址", Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            WdField(wdUser, { wdUser = it }, "用户名", Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            WdField(wdPass, { wdPass = it }, "密码", Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("测试连接", scheme.surfaceVariant, scheme.onSurfaceVariant, Modifier.weight(1f), busy, !busy) {
                    runWd {
                        WebdavClient.test(config())
                        wdOk = true
                        wdMsg = "连接成功"
                    }
                }
                ActionButton("保存设置", scheme.primary, scheme.onPrimary, Modifier.weight(1f), busy, !busy) {
                    Store.saveWebdavConfig(context, wdUrl.trim(), wdUser.trim(), wdPass)
                    wdOk = true
                    wdMsg = "设置已保存"
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(if (busy) "处理中…" else "立即备份", scheme.primaryContainer, scheme.onPrimaryContainer, Modifier.weight(1f), busy, !busy) {
                    runWd {
                        val t = WebdavClient.backup(config(), Store.fetchRecords(context), Store.fetchMedicines(context))
                        Store.saveLastBackupTime(context, t)
                        lastBackup = t
                        wdOk = true
                        wdMsg = "备份成功"
                    }
                }
                ActionButton(if (busy) "处理中…" else "从云端恢复", scheme.surfaceVariant, scheme.onSurfaceVariant, Modifier.weight(1f), busy, !busy) {
                    pendingRestore = true
                }
            }
            if (wdMsg.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    wdMsg,
                    fontSize = 12.sp,
                    color = if (wdOk) scheme.primary else RedAlert,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (wdOk) scheme.primaryContainer else scheme.error.copy(alpha = 0.10f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            if (lastBackup.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("上次备份：$lastBackup", fontSize = 12.sp, color = scheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppMark()
                Column(Modifier.padding(start = 12.dp)) {
                    Text("简·血压记录", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                    Text("版本 v$versionName", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Text("数据保存在本机，可通过 WebDAV 同步备份", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
            Spacer(Modifier.height(12.dp))
            ActionButton(if (checking) "检查中…" else "检查更新", scheme.surfaceVariant, scheme.onSurfaceVariant, Modifier.fillMaxWidth(), checking, !checking) {
                checkUpdate()
            }
        }

        Spacer(Modifier.height(28.dp))
    }

    if (pendingMedId.isNotEmpty()) {
        ConfirmDialog(
            title = "删除这个药品？",
            message = "删除后无法恢复",
            confirmText = "删除",
            onConfirm = {
                Store.deleteMedicine(context, pendingMedId)
                pendingMedId = ""
                load()
            },
            onDismiss = { pendingMedId = "" }
        )
    }

    if (pendingRestore) {
        ConfirmDialog(
            title = "从云端恢复？",
            message = "会覆盖本机现有数据，确定继续？",
            confirmText = "恢复",
            onConfirm = {
                pendingRestore = false
                runWd {
                    val data = WebdavClient.restore(config())
                    Store.replaceRecords(context, Store.parseRecords(data.optJSONArray("records")))
                    Store.replaceMedicines(context, Store.parseMedicines(data.optJSONArray("medicines")))
                    load()
                    wdOk = true
                    wdMsg = "恢复成功"
                }
            },
            onDismiss = { pendingRestore = false }
        )
    }

    updateInfo?.let { info ->
        UpdateDialog(
            info = info,
            onDismiss = { updateInfo = null },
            onDownload = { download(it) }
        )
    }
}

@Composable
private fun WdField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier
) {
    val scheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(placeholder, fontSize = 13.sp, color = scheme.onSurfaceVariant.copy(alpha = 0.7f)) },
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = scheme.onSurface),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outline.copy(alpha = 0.5f),
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        modifier = modifier.height(52.dp)
    )
}

@Composable
private fun AppMark() {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .width(42.dp)
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text("简", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = scheme.onPrimary)
    }
}

@Composable
private fun ActionButton(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier,
    busy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = fg.copy(alpha = if (enabled) 1f else 0.5f),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg.copy(alpha = if (enabled) 1f else 0.55f), RoundedCornerShape(50))
            .padding(vertical = 13.dp)
            .bpPressable(enabled = enabled) { onClick() }
    )
}