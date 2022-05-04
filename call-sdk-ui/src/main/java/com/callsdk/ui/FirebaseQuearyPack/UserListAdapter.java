package com.callsdk.ui.FirebaseQuearyPack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.webrtc.call_sdk_ui.R;

import java.util.List;

public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.UserViewHolder> {

    private Context context;
    private List<CallUser> callUsers;

    public UserListAdapter (Context context, List<CallUser> callUsers) {
        super();
        this.context = context;
        this.callUsers = callUsers;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recyclerview_users, parent, false);
        return new UserListAdapter.UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder (@NonNull UserListAdapter.UserViewHolder holder, int position) {
        CallUser callUser = callUsers.get(position);
        // holder.textViewUsername.setText(callUser.username);
        holder.textViewUserEmail.setText(callUser.email);
    }

    @Override
    public int getItemCount() {
        return callUsers.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {

        TextView textViewUsername;
        TextView textViewUserEmail;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewUsername = itemView.findViewById(R.id.text_view_username);
            textViewUserEmail = itemView.findViewById(R.id.text_view_user_email);
        }
    }
}