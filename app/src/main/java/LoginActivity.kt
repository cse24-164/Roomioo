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

    private lateinit var tabStudent: TextView
    private lateinit var tabLandlord: TextView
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

    // Tracks which role tab is selected (used for UX hint only — actual role comes from Firestore)
    private var selectedRole: String = "tenant"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        mAuth = FirebaseAuth.getInstance()
        initViews()
        setClickListeners()
    }

    private fun initViews() {
        tabStudent = findViewById(R.id.tabStudent)
        tabLandlord = findViewById(R.id.tabLandlord)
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
        tabStudent.setOnClickListener { selectRole("tenant") }
        tabLandlord.setOnClickListener { selectRole("landlord") }

        btnSignIn.setOnClickListener {
            if (validateInputs()) {
                signInWithEmail(
                    etEmail.text.toString().trim(),
                    etPassword.text.toString()
                )
            }
        }

        btnGoogleSignIn.setOnClickListener {
            Toast.makeText(this, "Google Sign-In coming soon", Toast.LENGTH_SHORT).show()
        }

        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Password reset coming soon", Toast.LENGTH_SHORT).show()
        }

        tvCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvPrivacyPolicy.setOnClickListener {
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show()
        }

        tvTermsOfService.setOnClickListener {
            Toast.makeText(this, "Terms of Service", Toast.LENGTH_SHORT).show()
        }
    }

    private fun selectRole(role: String) {
        selectedRole = role
        if (role == "tenant") {
            tabStudent.setBackgroundResource(R.drawable.category_selected_bg)
            tabStudent.setTextColor(getColor(R.color.white))
            tabLandlord.setBackgroundResource(android.R.color.transparent)
            tabLandlord.setTextColor(getColor(R.color.text_gray))
        } else {
            tabLandlord.setBackgroundResource(R.drawable.category_selected_bg)
            tabLandlord.setTextColor(getColor(R.color.white))
            tabStudent.setBackgroundResource(android.R.color.transparent)
            tabStudent.setTextColor(getColor(R.color.text_gray))
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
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
                            val role = document.getString("role") ?: selectedRole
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
