# Implement Forgot Password Feature

Implement a complete, secure **Forgot Password** workflow for NLEVEL Student Planner using Firebase Authentication password reset emails and a dedicated, user-friendly UI screen.

## User Review Required

> [!IMPORTANT]
> The Forgot Password feature sends an actual Firebase password reset email to the user's registered email address. Firebase handles link generation and password token validation automatically.

> [!NOTE]
> We will add a "Forgot Password?" text button right below the password field on `LoginScreen`, which navigates to the dedicated `ForgotPasswordScreen`.

## Open Questions

- None. The architecture follows NLEVEL's existing MVVM + Repository pattern and Material 3 design guidelines.

## Proposed Changes

### Auth Repository & Data Layer

#### [MODIFY] [AuthRepository.kt](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/java/com/nlevel/studentplanner/features/auth/data/AuthRepository.kt)
- Add `PasswordResetResult` sealed class (`Success`, `Error`).
- Add `sendPasswordResetEmail(email: String): PasswordResetResult` function utilizing `firebaseAuth.sendPasswordResetEmail(email.trim())` with comprehensive error handling (`ERROR_USER_NOT_FOUND`, `ERROR_INVALID_EMAIL`, `ERROR_TOO_MANY_REQUESTS`, etc.).

---

### Auth ViewModel & State Management

#### [MODIFY] [AuthViewModel.kt](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/java/com/nlevel/studentplanner/features/auth/presentation/AuthViewModel.kt)
- Add `isResetEmailSent: Boolean = false` property to `AuthUiState`.
- Add `sendPasswordResetEmail(email: String)` function with email format validation and state management.

---

### Presentation & Navigation Layer

#### [NEW] [ForgotPasswordScreen.kt](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/java/com/nlevel/studentplanner/features/auth/presentation/ForgotPasswordScreen.kt)
- Create `ForgotPasswordScreen` with:
  - Header: Title "Reset Password" and descriptive guidance subtitle.
  - Email input field with leading `Icons.Outlined.Email` icon.
  - "Send Reset Email" primary button (with loading spinner during request).
  - Success message banner & "Return to Sign In" action after email is sent.
  - Back navigation icon button in TopAppBar.

#### [MODIFY] [LoginScreen.kt](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/java/com/nlevel/studentplanner/features/auth/presentation/LoginScreen.kt)
- Add "Forgot Password?" text button right below the Password input field.
- Pass `onNavigateToForgotPassword: () -> Unit` parameter to `LoginScreen`.

#### [MODIFY] [NLevelNavHost.kt](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/java/com/nlevel/studentplanner/core/navigation/NLevelNavHost.kt)
- Add `const val FORGOT_PASSWORD = "forgot_password"` to `AuthRoutes`.
- Add `composable(AuthRoutes.FORGOT_PASSWORD)` route in `NLevelNavHost` and wire `LoginScreen` to navigate to `AuthRoutes.FORGOT_PASSWORD`.

---

### UI Resources & Strings

#### [MODIFY] [strings.xml](file:///C:/Users/Hp/StudioProjects/NLevel-Student-Planner/app/src/main/res/values/strings.xml)
- Add string resources for `forgot_password_title`, `forgot_password_subtitle`, `forgot_password_send_btn`, `forgot_password_success_msg`, and `forgot_password_back_to_login`.

## Verification Plan

### Automated Tests
- Run Gradle unit tests using `gradle_build("app:testDebugUnitTest")`.

### Manual Verification
- Launch the application and tap "Forgot Password?" on `LoginScreen`.
- Enter an email address and tap "Send Reset Email".
- Verify loading indicator, success banner state, and back navigation return to `LoginScreen`.
