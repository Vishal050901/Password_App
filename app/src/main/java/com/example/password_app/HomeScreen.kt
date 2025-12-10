package com.example.password_app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


enum class PasswordStrength {
    VERY_WEAK, WEAK, FAIR, GOOD, STRONG, VERY_STRONG
}


fun calculatePasswordStrength(password: String): PasswordStrength {
    if (password.isEmpty()) return PasswordStrength.VERY_WEAK

    var score = 0


    when {
        password.length >= 12 -> score += 3
        password.length >= 8 -> score += 2
        password.length >= 6 -> score += 1
    }


    if (password.any { it.isUpperCase() }) score += 1
    if (password.any { it.isLowerCase() }) score += 1
    if (password.any { it.isDigit() }) score += 1
    if (password.any { !it.isLetterOrDigit() }) score += 2


    return when (score) {
        0 -> PasswordStrength.VERY_WEAK
        in 1..2 -> PasswordStrength.WEAK
        in 3..4 -> PasswordStrength.FAIR
        in 5..6 -> PasswordStrength.GOOD
        in 7..8 -> PasswordStrength.STRONG
        else -> PasswordStrength.VERY_STRONG
    }
}


fun getStrengthColor(strength: PasswordStrength): Color {
    return when (strength) {
        PasswordStrength.VERY_WEAK -> Color(0xFFE53935) // Red
        PasswordStrength.WEAK -> Color(0xFFFB8C00) // Orange
        PasswordStrength.FAIR -> Color(0xFFFDD835) // Yellow
        PasswordStrength.GOOD -> Color(0xFF43A047) // Light Green
        PasswordStrength.STRONG -> Color(0xFF2E7D32) // Green
        PasswordStrength.VERY_STRONG -> Color(0xFF1B5E20) // Dark Green
    }
}


fun getStrengthText(strength: PasswordStrength): String {
    return when (strength) {
        PasswordStrength.VERY_WEAK -> "Very Weak"
        PasswordStrength.WEAK -> "Weak"
        PasswordStrength.FAIR -> "Fair"
        PasswordStrength.GOOD -> "Good"
        PasswordStrength.STRONG -> "Strong"
        PasswordStrength.VERY_STRONG -> "Very Strong"
    }
}


@Composable
fun PasswordStrengthMeter(
    password: String,
    modifier: Modifier = Modifier
) {
    val strength = calculatePasswordStrength(password)
    val strengthText = getStrengthText(strength)
    val strengthColor = getStrengthColor(strength)

    Column(modifier = modifier) {
        // Strength indicator bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .fillMaxWidth(when (strength) {
                        PasswordStrength.VERY_WEAK -> 0.2f
                        PasswordStrength.WEAK -> 0.35f
                        PasswordStrength.FAIR -> 0.5f
                        PasswordStrength.GOOD -> 0.65f
                        PasswordStrength.STRONG -> 0.8f
                        PasswordStrength.VERY_STRONG -> 1f
                    })
                    .clip(RoundedCornerShape(4.dp))
                    .background(strengthColor)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Strength text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Password Strength:",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
            Text(
                text = strengthText,
                style = MaterialTheme.typography.labelMedium,
                color = strengthColor
            )
        }


        if (strength.ordinal <= PasswordStrength.FAIR.ordinal) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = getPasswordTips(password),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}


fun getPasswordTips(password: String): String {
    val tips = mutableListOf<String>()

    if (password.length < 8) {
        tips.add("• Use at least 8 characters")
    }
    if (!password.any { it.isUpperCase() }) {
        tips.add("• Add uppercase letters")
    }
    if (!password.any { it.isLowerCase() }) {
        tips.add("• Add lowercase letters")
    }
    if (!password.any { it.isDigit() }) {
        tips.add("• Add numbers")
    }
    if (!password.any { !it.isLetterOrDigit() }) {
        tips.add("• Add special characters (!@#\$%)")
    }

    return if (tips.isEmpty()) {
        "Good password!"
    } else {
        "Tips to improve: ${tips.joinToString(" ")}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: PasswordViewModel) {
    val passwords by viewModel.passwords.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var showAddSheet by remember { mutableStateOf(false) }
    var showDetailsSheet by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<PasswordEntry?>(null) }

    val bottomSheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Password Manager",
                        color = Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.Black
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = Color(0xFF2196F3)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Password",
                    tint = Color.White
                )
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {
            if (passwords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No accounts saved. Tap + to add.",
                        color = Color.Gray
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    passwords.forEach { entry ->
                        PasswordRow(
                            entry = entry,
                            onClick = {
                                selectedEntry = entry
                                showDetailsSheet = true
                            }
                        )
                    }
                }
            }
        }
    }


    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = bottomSheetState,
            containerColor = Color.White
        ) {
            var accountName by remember { mutableStateOf("") }
            var username by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var showPassword by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp)
                        .clip(CircleShape)
                        .background(
                            color = Color.Gray.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                )

                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account Name", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF2196F3),
                        focusedLabelColor = Color(0xFF2196F3),
                        unfocusedLabelColor = Color.Gray
                    )
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username / Email", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF2196F3),
                        focusedLabelColor = Color(0xFF2196F3),
                        unfocusedLabelColor = Color.Gray
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    visualTransformation = if (showPassword)
                        androidx.compose.ui.text.input.VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword)
                                    Icons.Default.Visibility
                                else
                                    Icons.Default.VisibilityOff,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = Color.Gray
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF2196F3),
                        focusedLabelColor = Color(0xFF2196F3),
                        unfocusedLabelColor = Color.Gray
                    )
                )


                PasswordStrengthMeter(
                    password = password,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Button(
                    onClick = {
                        if (accountName.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                            coroutineScope.launch {
                                viewModel.add(accountName, username, password)
                                showAddSheet = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text("Add New Account")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }


    if (showDetailsSheet && selectedEntry != null) {
        val entry = selectedEntry!!
        val decryptedPassword = viewModel.decrypt(entry)

        ModalBottomSheet(
            onDismissRequest = { showDetailsSheet = false },
            sheetState = bottomSheetState,
            containerColor = Color.White
        ) {
            var isEditing by remember { mutableStateOf(false) }
            var name by remember { mutableStateOf(entry.accountName) }
            var username by remember { mutableStateOf(entry.username) }
            var password by remember { mutableStateOf(decryptedPassword) }
            var showPassword by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp)
                        .clip(CircleShape)
                        .background(
                            color = Color.Gray.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                )

                Text(
                    text = "Account Details",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF3F7DE3),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (!isEditing) {
                    // View Mode
                    DetailItem(
                        label = "Account Type",
                        value = name,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    DetailItem(
                        label = "Username / Email",
                        value = username,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Column(modifier = Modifier.padding(bottom = 16.dp)) {
                        Text(
                            text = "Password",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (showPassword) password else "********",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { showPassword = !showPassword }
                            ) {
                                Icon(
                                    imageVector = if (showPassword)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = if (showPassword) "Hide password"
                                    else "Show password",
                                    tint = Color.Gray
                                )
                            }
                        }


                        if (showPassword) {
                            Spacer(modifier = Modifier.height(8.dp))
                            PasswordStrengthMeter(
                                password = password,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Edit")
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.delete(entry)
                                    showDetailsSheet = false
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Delete")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                } else {
                    // Edit Mode
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Account Name", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF2196F3),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF2196F3),
                            focusedLabelColor = Color(0xFF2196F3),
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF2196F3),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF2196F3),
                            focusedLabelColor = Color(0xFF2196F3),
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        visualTransformation = if (showPassword)
                            androidx.compose.ui.text.input.VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = Color.Gray
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF2196F3),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF2196F3),
                            focusedLabelColor = Color(0xFF2196F3),
                            unfocusedLabelColor = Color.Gray
                        )
                    )


                    PasswordStrengthMeter(
                        password = password,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.update(
                                        entry.copy(
                                            accountName = name,
                                            username = username
                                        ),
                                        if (password != decryptedPassword) password else null
                                    )
                                    showDetailsSheet = false
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Save")
                        }

                        OutlinedButton(
                            onClick = {
                                isEditing = false
                                // Reset values
                                name = entry.accountName
                                username = entry.username
                                password = decryptedPassword
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Black
        )
    }
}

@Composable
fun PasswordRow(entry: PasswordEntry, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left side: Account name and password
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = entry.accountName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black
                )
                Text(
                    text = "********",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            // Right side: Arrow
            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = "View details",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}