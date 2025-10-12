package com.pgsl.campusspace;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Connect to Cloud Firestore ---
        FirebaseFirestore firestoreDb = FirebaseFirestore.getInstance();
        Log.d("Firestore", "Firestore instance obtained");

        //Add data to Firestore
        Map<String, Object> user = new HashMap<>();
        user.put("first", "John");
        user.put("last", "Dao");
        user.put("born", 1900);

        // Add a new document with a generated ID to the "users" collection
        firestoreDb.collection("users")
                .add(user)
                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d("Firestore", "Record added with ID: " + documentReference.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w("Firestore", "Error adding document", e);
                    }
                });


        // --- Connect to Realtime Database ---
        FirebaseDatabase realtimeDb = FirebaseDatabase.getInstance();
        Log.d("RealtimeDB", "Realtime Database instance obtained");

        // Write data to Realtime Database
        DatabaseReference myRef = realtimeDb.getReference("message");
        myRef.setValue("Hello, World!")
                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d("RealtimeDB", "Value was written successfully.");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w("RealtimeDB", "Failed to write value.", e);
                    }
                });
    }
}
