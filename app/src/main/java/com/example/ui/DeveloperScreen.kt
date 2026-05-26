package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SupabaseCodeEntry
import com.example.ui.viewmodel.IptvViewModel

@Composable
fun DeveloperScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    val activeUsers by viewModel.activeUsersCount.collectAsState()
    val supabaseCodes by viewModel.supabaseCodes.collectAsState()
    val loadingDevMode by viewModel.loadingDevMode.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<SupabaseCodeEntry?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<SupabaseCodeEntry?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F0E14))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active connected users counter card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF13111B)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF4CAF50).copy(alpha = 0.3f), shape = MaterialTheme.shapes.large)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "إحصائيات الإتصال الفعليّة",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "عدد الأجهزة المتصلة بالتطبيق بالـ 5 دقائق الأخيرة عبر Supabase",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pulsating live green neon circle
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFF4CAF50), shape = CircleShape)
                    )
                    Text(
                        text = "$activeUsers متصل",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF4CAF50)
                    )
                }
            }
        }

        // Action Row header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "إدارة أكواد Xtream الحالية",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Text("إضافة كود جديد")
                }
            }
        }

        // Loader
        if (loadingDevMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFF5722))
            }
        } else if (supabaseCodes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("لا توجد أكواد مسجلة بقاعدة البيانات حالياً! أضف واحداً الآن.", color = Color.White.copy(alpha = 0.5f))
            }
        } else {
            // Lazy codes itemized rows
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                supabaseCodes.forEach { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF191823)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.VpnKey, "Key", tint = Color(0xFFFF5722), modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "كـود التفعيل: ${entry.code}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = { showEditDialog = entry },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.05f))
                                    ) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = { showDeleteConfirmDialog = entry },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Red.copy(alpha = 0.1f))
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }
                            }

                            Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 8.dp))

                            Text(
                                text = "الهوست: ${entry.host}",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "المستخدم: ${entry.username}",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "كلمة المرور: ${entry.password}",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // ADD CODE MODAL DIALOG
    if (showAddDialog) {
        var newCode by remember { mutableStateOf("") }
        var newHost by remember { mutableStateOf("") }
        var newUser by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضـافة كود تفعيل جديد", color = Color.White, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newCode,
                        onValueChange = { newCode = it },
                        label = { Text("رمز الكود (مثال: A3)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newHost,
                        onValueChange = { newHost = it },
                        label = { Text("رابط الهوست (Host)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUser,
                        onValueChange = { newUser = it },
                        label = { Text("اسم المستخدم (Username)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("كلمة المرور (Password)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCode.isNotBlank() && newHost.isNotBlank() && newUser.isNotBlank() && newPass.isNotBlank()) {
                            viewModel.addDeveloperCode(newCode.trim(), newHost.trim(), newUser.trim(), newPass.trim())
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722))
                ) {
                    Text("إضافة وحفظ قاعدة البيانات")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("إلغاء", color = Color.White.copy(alpha = 0.5f))
                }
            },
            containerColor = Color(0xFF1E1C29),
            shape = MaterialTheme.shapes.extraLarge
        )
    }

    // EDIT CODE MODAL DIALOG
    if (showEditDialog != null) {
        val entry = showEditDialog!!
        var editedHost by remember { mutableStateOf(entry.host) }
        var editedUser by remember { mutableStateOf(entry.username) }
        var editedPass by remember { mutableStateOf(entry.password) }

        AlertDialog(
            onDismissRequest = { showEditDialog = null },
            title = { Text("تعديل الكود: ${entry.code}", color = Color.White, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editedHost,
                        onValueChange = { editedHost = it },
                        label = { Text("رابط الهوست (Host)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedUser,
                        onValueChange = { editedUser = it },
                        label = { Text("اسم المستخدم (Username)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedPass,
                        onValueChange = { editedPass = it },
                        label = { Text("كلمة المرور (Password)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFF5722)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedHost.isNotBlank() && editedUser.isNotBlank() && editedPass.isNotBlank()) {
                            viewModel.updateDeveloperCode(entry.code, editedHost.trim(), editedUser.trim(), editedPass.trim())
                            showEditDialog = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722))
                ) {
                    Text("حفظ التعديلات")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = null }) {
                    Text("إلغاء", color = Color.White.copy(alpha = 0.5f))
                }
            },
            containerColor = Color(0xFF1E1C29),
            shape = MaterialTheme.shapes.extraLarge
        )
    }

    // DELETE CONFIRMATION DIALOG
    if (showDeleteConfirmDialog != null) {
        val entry = showDeleteConfirmDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            title = { Text("حـذف كـود التفعيل", color = Color.White, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
            text = {
                Text(
                    "هل أنت متأكد من حذف كود التفعيل [${entry.code}] وقيم اتصاله من قاعدة بيانات Supabase نهائياً؟",
                    color = Color.White.copy(alpha = 0.7f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeDeveloperCode(entry.code)
                        showDeleteConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("حـذف الآن نهائياً")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("إلغاء", color = Color.White.copy(alpha = 0.5f))
                }
            },
            containerColor = Color(0xFF1E1C29),
            shape = MaterialTheme.shapes.extraLarge
        )
    }
}
