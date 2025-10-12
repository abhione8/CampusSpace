package com.pgsl.campusspace;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar; // Import ProgressBar
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends Activity implements View.OnClickListener {

    private static final String TAG = "AuthActivity";

    private FirebaseAuth mAuth;

    private EditText mEmailField;
    private EditText mPasswordField;
    private TextView mStatusTextView;
    private Button mSignOutButton;
    private Button mAnonymousSignInButton;
    private Button mLoginButton;
    private Button mSignupButton;

    // Add ProgressBar to your class variables
    @VisibleForTesting
    public ProgressBar mProgressBar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth); // Set the layout

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        mEmailField = findViewById(R.id.fieldEmail);
        mPasswordField = findViewById(R.id.fieldPassword);
        mStatusTextView = findViewById(R.id.textStatus);
        mSignOutButton = findViewById(R.id.buttonSignOut);
        mAnonymousSignInButton = findViewById(R.id.buttonAnonymousSignIn);
        mLoginButton = findViewById(R.id.buttonLogin);
        mSignupButton = findViewById(R.id.buttonSignup);

        // Initialize ProgressBar
        mProgressBar = findViewById(R.id.progressBar);

        // Set OnClick Listeners
        mLoginButton.setOnClickListener(this);
        mSignupButton.setOnClickListener(this);
        mAnonymousSignInButton.setOnClickListener(this);
        mSignOutButton.setOnClickListener(this);
    }

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);
    }

    @Override
    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.buttonSignup) {
            createAccount(mEmailField.getText().toString(), mPasswordField.getText().toString());
        } else if (i == R.id.buttonLogin) {
            signIn(mEmailField.getText().toString(), mPasswordField.getText().toString());
        } else if (i == R.id.buttonAnonymousSignIn) {
            signInAnonymously();
        } else if (i == R.id.buttonSignOut) {
            signOut();
        }
    }

    private void showProgressBar() {
        if (mProgressBar != null) {
            mProgressBar.setVisibility(View.VISIBLE);
        }
        // Disable buttons to prevent multiple clicks
        mLoginButton.setEnabled(false);
        mSignupButton.setEnabled(false);
        mAnonymousSignInButton.setEnabled(false);
    }

    private void hideProgressBar() {
        if (mProgressBar != null) {
            mProgressBar.setVisibility(View.GONE);
        }
        // Enable buttons
        mLoginButton.setEnabled(true);
        mSignupButton.setEnabled(true);
        mAnonymousSignInButton.setEnabled(true);
    }

    private void createAccount(String email, String password) {
        if (!validateForm()) {
            return;
        }
        showProgressBar(); // Show progress bar

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                        } else {
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            Toast.makeText(AuthActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            updateUI(null);
                        }
                        hideProgressBar(); // Hide progress bar
                    }
                });
    }

    private void signIn(String email, String password) {
        if (!validateForm()) {
            return;
        }
        showProgressBar(); // Show progress bar

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                            // Navigate to your MainActivity after successful login
                            startActivity(new Intent(AuthActivity.this, MainActivity.class));
                            finish(); // Finish AuthActivity so user can't go back
                        } else {
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            Toast.makeText(AuthActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            updateUI(null);
                        }
                        hideProgressBar(); // Hide progress bar
                    }
                });
    }

    private void signInAnonymously() {
        showProgressBar(); // Show progress bar

        mAuth.signInAnonymously()
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "signInAnonymously:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                            // Navigate to your MainActivity after successful anonymous login
                            startActivity(new Intent(AuthActivity.this, MainActivity.class));
                            finish();
                        } else {
                            Log.w(TAG, "signInAnonymously:failure", task.getException());
                            Toast.makeText(AuthActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                            updateUI(null);
                        }
                        hideProgressBar(); // Hide progress bar
                    }
                });
    }

    private void signOut() {
        mAuth.signOut();
        updateUI(null);
    }

    private void updateUI(FirebaseUser user) {
        hideProgressBar(); // Always hide progress bar when UI updates
        if (user != null) {
            // User is signed in
            String status = "Signed in as: " + (user.isAnonymous() ? "Anonymous" : user.getEmail());
            mStatusTextView.setText(status);

            findViewById(R.id.fieldEmail).setVisibility(View.GONE);
            findViewById(R.id.fieldPassword).setVisibility(View.GONE);
            findViewById(R.id.buttonLayout).setVisibility(View.GONE);
            mAnonymousSignInButton.setVisibility(View.GONE);

            mSignOutButton.setVisibility(View.VISIBLE);
        } else {
            // User is signed out
            mStatusTextView.setText("Not signed in");

            findViewById(R.id.fieldEmail).setVisibility(View.VISIBLE);
            findViewById(R.id.fieldPassword).setVisibility(View.VISIBLE);
            findViewById(R.id.buttonLayout).setVisibility(View.VISIBLE);
            mAnonymousSignInButton.setVisibility(View.VISIBLE);

            mSignOutButton.setVisibility(View.GONE);
        }
    }

    private boolean validateForm() {
        boolean valid = true;

        String email = mEmailField.getText().toString();
        if (TextUtils.isEmpty(email)) {
            mEmailField.setError("Required.");
            valid = false;
        } else {
            mEmailField.setError(null);
        }

        String password = mPasswordField.getText().toString();
        if (TextUtils.isEmpty(password)) {
            mPasswordField.setError("Required.");
            valid = false;
        } else {
            mPasswordField.setError(null);
        }

        return valid;
    }
}
