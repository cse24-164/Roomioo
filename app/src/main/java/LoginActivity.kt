package com.example.roomio

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore


class LoginActivity : AppCompatActivity() {

    private lateinit var btnGoogleSignIn: MaterialButton
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnSignIn: MaterialButton
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvCreateAccount: TextView
    private lateinit var tvPrivacyPolicy: TextView
    private lateinit var tvTermsOfService: TextView



    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Init auth before setting click listeners to avoid NPE on fast taps
        mAuth = FirebaseAuth.getInstance()
        initViews()
        setClickListeners()
    }

    private fun initViews() {
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnSignIn = findViewById(R.id.btnSignIn)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvCreateAccount = findViewById(R.id.tvCreateAccount)
        tvPrivacyPolicy = findViewById(R.id.tvPrivacyPolicy)
        tvTermsOfService = findViewById(R.id.tvTermsOfService)
    }

    private fun setClickListeners() {
        btnSignIn.setOnClickListener {
            if (validateInputs()) {
                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString()
                signInWithEmail(email, password)
            }
        }

        btnGoogleSignIn.setOnClickListener {
            // TODO: Implement Google Sign-In
            Toast.makeText(this, "Google Sign-In coming soon", Toast.LENGTH_SHORT).show()
        }

        tvForgotPassword.setOnClickListener {
            // TODO: Navigate to ForgotPasswordActivity
            // startActivity(Intent(this, ForgotPasswordActivity::class.java))
            Toast.makeText(this, "Forgot password tapped", Toast.LENGTH_SHORT).show()
        }

        tvCreateAccount.setOnClickListener {
            // TODO: Navigate to RegisterActivity
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvPrivacyPolicy.setOnClickListener {
            // TODO: Open privacy policy URL
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show()
        }

        tvTermsOfService.setOnClickListener {
            // TODO: Open terms of service URL
            Toast.makeText(this, "Terms of Service", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        // Clear previous errors
        tilEmail.error = null
        tilPassword.error = null

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isEmpty()) {
            tilEmail.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Enter a valid email address"
            isValid = false
        }

        if (password.isEmpty()) {
            tilPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            tilPassword.error = "Password must be at least 6 characters"
            isValid = false
        }

        return isValid
    }

    private fun signInWithEmail(email: String, password: String) {
        btnSignIn.isEnabled = false
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                btnSignIn.isEnabled = true
                if (task.isSuccessful) {
                    val userId = mAuth.currentUser?.uid ?: run {
                        tilPassword.error = "Authentication error. Please try again."
                        return@addOnCompleteListener
                    }

                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .get()
                        .addOnSuccessListener { document: DocumentSnapshot ->
                            val role = document.getString("role")
                            if (role == "landlord") {
                                startActivity(Intent(this, LandlordHomeActivity::class.java))
                            } else {
                                startActivity(Intent(this, TenantHomeActivity::class.java))
                            }
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to fetch user role", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    tilPassword.error = task.exception?.message ?: "Sign in failed"
                }
            }
    }
}