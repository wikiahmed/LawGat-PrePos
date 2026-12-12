package com.lawgat.prep.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lawgat.prep.config.AppConfig
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun isValidEmail(value: String): Boolean = EMAIL_REGEX.matches(value.trim())

/** Login shell. Backend not connected yet: honest pending state, no fake success.
 *  Flow (owner decision 2026-12-12): student provides email -> academy
 *  activates it -> student receives login/password -> signs in here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: LawGatViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    val emailValid = isValidEmail(email)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Student Login", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Use the email and password provided by your academy after your access request is approved.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, singleLine = true,
            isError = submitted && !emailValid,
            supportingText = { if (submitted && !emailValid) Text("Enter a valid email address") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().testTag("login_email")
        )
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().testTag("login_password")
        )
        Button(
            onClick = { submitted = true },
            enabled = emailValid && password.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().testTag("login_submit")
        ) { Text("Log in") }
        if (submitted && !AppConfig.BACKEND_CONNECTED) {
            Text(
                "Login is not connected yet. The academy backend is being set up; your account will work here once it is live.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("login_backend_pending")
            )
        }
        TextButton(onClick = { viewModel.navigateTo(Screen.AccessRequest) }) {
            Text("New student? Request access")
        }
        TextButton(onClick = { viewModel.navigateTo(Screen.Home) }) { Text("Continue to demo") }
    }
}

/** Access-request form: student provides email; academy activates it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessRequestScreen(viewModel: LawGatViewModel) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    val nameValid = fullName.trim().length >= 3
    val emailValid = isValidEmail(email)
    val phoneValid = phone.isBlank() || phone.trim().length >= 10

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Request Student Access", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Provide your email. The academy will review and activate it, then give you your login and password.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = fullName, onValueChange = { fullName = it },
            label = { Text("Full name") }, singleLine = true,
            isError = submitted && !nameValid,
            supportingText = { if (submitted && !nameValid) Text("Enter your full name") },
            modifier = Modifier.fillMaxWidth().testTag("access_name")
        )
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, singleLine = true,
            isError = submitted && !emailValid,
            supportingText = { if (submitted && !emailValid) Text("Enter a valid email address") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().testTag("access_email")
        )
        OutlinedTextField(
            value = phone, onValueChange = { phone = it },
            label = { Text("Phone (optional)") }, singleLine = true,
            isError = submitted && !phoneValid,
            supportingText = { if (submitted && !phoneValid) Text("Enter a valid phone number or leave blank") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().testTag("access_phone")
        )
        Button(
            onClick = { submitted = true },
            enabled = nameValid && emailValid && phoneValid,
            modifier = Modifier.fillMaxWidth().testTag("access_submit")
        ) { Text("Submit request") }
        if (submitted && !AppConfig.BACKEND_CONNECTED) {
            Text(
                "Requests are not connected yet. The academy backend is being set up; please contact your academy to activate your email.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("access_backend_pending")
            )
        }
        TextButton(onClick = { viewModel.navigateTo(Screen.Login) }) {
            Text("Already have login? Sign in")
        }
    }
}
