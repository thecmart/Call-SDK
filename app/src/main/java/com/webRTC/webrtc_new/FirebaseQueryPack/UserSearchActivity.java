package com.webRTC.webrtc_new.FirebaseQueryPack;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.callsdk.actualCore.CallUser;
import com.callsdk.actualCore.Keys;
import com.callsdk.queryInterface.QueryInterface;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.webRTC.webrtc_new.R;

import java.util.ArrayList;
import java.util.List;

public class UserSearchActivity extends AppCompatActivity implements QueryInterface {

    EditText editText;
    Button button;

    public RecyclerView recyclerView;
    public UserListAdapter userListAdapter;
    public List<CallUser> callUsers;

    public UserSearchActivity () {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_search);

        editText = findViewById(R.id.search_user_edit_text);
        button = findViewById(R.id.search_button);
        recyclerView = findViewById(R.id.recycler_view);
        callUsers = new ArrayList<>();
        userListAdapter = new UserListAdapter(this, callUsers);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userListAdapter);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String searchString = editText.getText().toString().trim();
                DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS);
                Query query = databaseReference.orderByChild(Keys.EMAIL).equalTo(searchString);
                query.addListenerForSingleValueEvent(valueEventListener);
            }
        });
    }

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