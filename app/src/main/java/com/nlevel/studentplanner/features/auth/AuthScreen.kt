package com.nlevel.studentplanner.features.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nlevel.studentplanner.R
import com.nlevel.studentplanner.core.network.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

enum class AuthScreenMode {
    WELCOME,
    SIGN_IN,
    SIGN_UP,
    VERIFICATION,
    FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val sessionStatus by SupabaseManager.client.auth.sessionStatus.collectAsStateWithLifecycle(initialValue = SessionStatus.Initializing)
    var hasNavigated by remember { mutableStateOf(false) }

    LaunchedEffect(sessionStatus) {
        if (!hasNavigated && sessionStatus is SessionStatus.Authenticated) {
            hasNavigated = true
            onLoginSuccess()
        }
    }

    var mode by remember { mutableStateOf(AuthScreenMode.WELCOME) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val isLoading = uiState is AuthUiState.Loading
    val context = LocalContext.current
    val coralColor = Color(0xFFFA7268)
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(coralColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Header Area (Coral Background)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.35f),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.7f)
                        quadraticBezierTo(
                            size.width * 0.25f, size.height * 1.1f,
                            size.width * 0.5f, size.height * 0.7f
                        )
                        quadraticBezierTo(
                            size.width * 0.75f, size.height * 0.3f,
                            size.width, size.height * 0.7f
                        )
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                }
            }

            // Bottom White Card Container with Rounded Top Corners & Scrollable Content
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.65f),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(28.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (mode) {
                            AuthScreenMode.WELCOME -> {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Welcome",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Manage your tasks, timetable, and study sessions seamlessly in one student planner.",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    lineHeight = 20.sp
                                )
                            }
                            AuthScreenMode.SIGN_IN -> {
                                Text(
                                    text = "Sign in",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(20.dp))

                                // Email Field
                                Text(text = "Email", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = { Text("demo@email.com", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = Color.Gray) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = coralColor,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                // Password Field
                                Text(text = "Password", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = { Text("••••••••", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.Gray) },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                                contentDescription = null,
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = coralColor,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = rememberMe,
                                            onCheckedChange = { rememberMe = it },
                                            colors = CheckboxDefaults.colors(checkedColor = coralColor)
                                        )
                                        Text(text = "Remember Me", fontSize = 13.sp, color = Color.DarkGray)
                                    }
                                    TextButton(onClick = {
                                        viewModel.clearMessages()
                                        mode = AuthScreenMode.FORGOT_PASSWORD
                                    }) {
                                        Text(text = "Forgot Password?", color = coralColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            AuthScreenMode.SIGN_UP -> {
                                Text(
                                    text = "Sign up",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(text = "Full Name", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    placeholder = { Text("Enter your name", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = Color.Gray) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = coralColor,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(text = "Email", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = { Text("demo@email.com", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = Color.Gray) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = coralColor,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(text = "Password", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = { Text("Set a password (min 8 chars)", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.Gray) },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                                contentDescription = null,
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = coralColor,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                            AuthScreenMode.VERIFICATION -> {
                                Text(
                                    text = "Verification",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Enter the 6-digit OTP sent to your email",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it },
                                    placeholder = { Text("6-digit OTP code") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                            AuthScreenMode.FORGOT_PASSWORD -> {
                                Text(
                                    text = "Reset Password",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "If this email is registered, we have sent password reset instructions to your inbox.",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))

                                Text(text = "Email", fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = { Text("demo@email.com", color = Color.LightGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = Color.Gray) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        ErrorOrSuccessMessage(uiState)
                    }

                    // Bottom Actions
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (mode) {
                            AuthScreenMode.WELCOME -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { mode = AuthScreenMode.SIGN_IN }
                                    ) {
                                        Text(text = "Continue", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = coralColor
                                        )
                                    }
                                }
                            }
                            AuthScreenMode.SIGN_IN -> {
                                Button(
                                    onClick = { viewModel.signIn(email, password, onLoginSuccess) },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = coralColor),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    Text(text = "Sign in", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { viewModel.signInWithGoogle(context, onLoginSuccess) },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    GoogleIcon()
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = "Sign in with Google", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Don't have an Account ? ", color = Color.Gray, fontSize = 13.sp)
                                    TextButton(
                                        onClick = {
                                            viewModel.clearMessages()
                                            mode = AuthScreenMode.SIGN_UP
                                        },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(text = "Sign up", color = coralColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            AuthScreenMode.SIGN_UP -> {
                                Button(
                                    onClick = {
                                        viewModel.signUp(fullName, email, password) {
                                            mode = AuthScreenMode.VERIFICATION
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = coralColor),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    Text(text = "Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { viewModel.signInWithGoogle(context, onLoginSuccess) },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    GoogleIcon()
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = "Sign in with Google", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Already have an Account ? ", color = Color.Gray, fontSize = 13.sp)
                                    TextButton(
                                        onClick = {
                                            viewModel.clearMessages()
                                            mode = AuthScreenMode.SIGN_IN
                                        },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(text = "Sign in", color = coralColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            AuthScreenMode.VERIFICATION -> {
                                Button(
                                    onClick = { viewModel.verifyOtp(email, otpCode, onLoginSuccess) },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = coralColor),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    Text(text = "Verify & Sign in", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            AuthScreenMode.FORGOT_PASSWORD -> {
                                Button(
                                    onClick = {
                                        viewModel.forgotPassword(email) {
                                            mode = AuthScreenMode.SIGN_IN
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = coralColor),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    Text(text = "Send Reset Link", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                TextButton(onClick = {
                                    viewModel.clearMessages()
                                    mode = AuthScreenMode.SIGN_IN
                                }) {
                                    Text(text = "Back to Sign In", color = coralColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleIcon() {
    Image(
        painter = painterResource(id = R.drawable.ic_google),
        contentDescription = "Google",
        modifier = Modifier.size(20.dp)
    )
}

@Composable
fun ErrorOrSuccessMessage(uiState: AuthUiState) {
    when (uiState) {
        is AuthUiState.Loading -> {
            Box(modifier = Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(26.dp), color = Color(0xFFFA7268))
            }
        }
        is AuthUiState.Error -> {
            Text(
                text = uiState.message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        is AuthUiState.Success -> {
            Text(
                text = uiState.message,
                color = Color(0xFFFA7268),
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        else -> {}
    }
}
