package com.callsdk.ui.FirebaseQueryPack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.callsdk.core.actualCore.CallUser;
import com.callsdk.core.actualCore.Keys;
import com.callsdk.core.queryInterface.Query;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.callsdk.call_sdk_ui.R;

import java.util.ArrayList;
import java.util.List;

public class UserSearchActivity extends AppCompatActivity implements Query {

    protected EditText editText;
    protected Button emailSearchButton;
    protected Button usernameSearchButton;

    protected RecyclerView recyclerView;
    protected UserListAdapter userListAdapter;
    protected List<CallUser> callUsers;

    public UserSearchActivity () {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_search);

        editText = findViewById(R.id.search_user_edit_text);
        emailSearchButton = findViewById(R.id.search_button_email);
        usernameSearchButton = findViewById(R.id.search_button_username);
        recyclerView = findViewById(R.id.recycler_view);
        callUsers = new ArrayList<>();
        userListAdapter = new UserListAdapter(this, callUsers);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userListAdapter);

        // The user can search for other users by either the other user's name or email address.
        emailSearchButton.setOnClickListener(view -> {
            String searchString = editText.getText().toString().trim();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS);
            com.google.firebase.database.Query query = databaseReference.orderByChild(Keys.EMAIL).equalTo(searchString);
            query.addListenerForSingleValueEvent(valueEventListener);
        });

        usernameSearchButton.setOnClickListener(view -> {
            String searchString = editText.getText().toString().trim();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS);
            com.google.firebase.database.Query query = databaseReference.orderByChild(Keys.USERNAME).equalTo(searchString);
            query.addListenerForSingleValueEvent(valueEventListener);
        });
    }

    // When data is returned from the Firebase Database, it is displayed in the recycler view.
    ValueEventListener valueEventListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            callUsers.clear();
            if (snapshot.exists()) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    CallUser callUser = dataSnapshot.getValue(CallUser.class);
                    callUsers.add(callUser);
                }
            }
            userListAdapter.notifyDataSetChanged();
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {

        }
    };
}