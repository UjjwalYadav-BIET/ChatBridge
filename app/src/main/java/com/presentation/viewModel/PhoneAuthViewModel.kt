package com.presentation.viewModel

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.presentation.models.PhoneAuthUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class PhoneAuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseDatabase: FirebaseDatabase
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Ideal)
    val authState = _authState.asStateFlow()

    // Realtime DB reference: /users
    private val userRef = firebaseDatabase.reference.child("users")

    fun sendVerificationCode(phoneNumber: String, activity: Activity) {
        _authState.value = AuthState.Loading

        val option = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                super.onCodeSent(id, token)
                Log.d("PhoneAuthViewModel", "onCodeSent triggered. verification ID: $id")
                _authState.value = AuthState.CodeSent(id)
            }

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Activity is a subclass of android.content.Context → OK
                signInWithCredential(credential, context = activity)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.e("PhoneAuthViewModel", "onVerificationFailed: ${exception.message}")
                _authState.value = AuthState.Error(
                    exception.message ?: "Verification failed"
                )
            }
        }

        val phoneAuthOptions = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(option)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(phoneAuthOptions)
    }

    private fun signInWithCredential(
        credential: PhoneAuthCredential,
        context: Context
    ) {
        _authState.value = AuthState.Loading

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val phoneAuthUser = PhoneAuthUser(
                        userId = user?.uid ?: "",
                        phoneNumber = user?.phoneNumber ?: ""
                    )

                    markUserAsSignedIn(context)
                    _authState.value = AuthState.Success(phoneAuthUser)

                    fetchUserFromDatabase(user?.uid ?: "")
                } else {
                    _authState.value = AuthState.Error(
                        task.exception?.message ?: "Verification failed"
                    )
                }
            }
    }

    // mark signed in (SharedPreferences)
    private fun markUserAsSignedIn(context: Context) {
        val sharedPreferences =
            context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putBoolean("isSignedIn", true)
            .apply()
    }

    // Fetch user from Realtime DB if already stored
    private fun fetchUserFromDatabase(userId: String) {
        userRef.child(userId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val user = snapshot.getValue(PhoneAuthUser::class.java)
                    if (user != null) {
                        _authState.value = AuthState.Success(user)
                    }
                }
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error(e.message ?: "Failed to fetch user")
            }
    }

    fun verifyCode(otp: String, context: Context) {
        val currentAuthState = _authState.value
        if (currentAuthState !is AuthState.CodeSent ||
            currentAuthState.verificationId.isEmpty()
        ) {
            Log.e("PhoneAuthViewModel", "Invalid verification ID")
            _authState.value = AuthState.Error("Invalid verification ID")
            return
        }

        val credential = PhoneAuthProvider.getCredential(
            currentAuthState.verificationId,
            otp
        )
        signInWithCredential(credential, context)
    }

    fun saveUserProfile(
        userId: String,
        name: String,
        status: String,
        imageBitmap: Bitmap?
    ) {
        val encodedImage = imageBitmap?.let { convertBitmapToBase64(it) }

        val userProfile = PhoneAuthUser(
            userId = userId,
            name = name,
            status = status,
            phoneNumber = firebaseAuth.currentUser?.phoneNumber ?: "",
            profileImage = encodedImage
        )

        // Re-use injected database / userRef
        userRef.child(userId)
            .setValue(userProfile)
            .addOnSuccessListener {
                _authState.value = AuthState.Success(userProfile)
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error(e.message ?: "Failed to save user profile")
            }
    }

    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun resetAuthState (){
        _authState.value = AuthState.Ideal
    }

    fun signOut(activity: Activity) {
        firebaseAuth.signOut()
        val sharedPreferences = activity.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isSignedIn", false).apply()
    }

}

sealed class AuthState {
    object Ideal : AuthState()
    object Loading : AuthState()
    data class CodeSent(val verificationId: String) : AuthState()
    data class Success(val user: PhoneAuthUser) : AuthState()
    data class Error(val message: String) : AuthState()
}
