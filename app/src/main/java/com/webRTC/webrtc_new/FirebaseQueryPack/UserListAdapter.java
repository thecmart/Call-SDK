package com.webRTC.webrtc_new.FirebaseQueryPack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.callsdk.actualCore.CallManager;
import com.callsdk.actualCore.CallUser;
import com.callsdk.actualCore.Keys;
import com.callsdk.call_sdk_ui.R;
import com.webRTC.webrtc_new.ConnectActivity;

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
        holder.textViewUserName.setText(callUser.username);
        holder.textViewUserEmail.setText(callUser.email);
        holder.textViewUserUID.setText(callUser.uid);
        holder.position = position;
    }

    @Override
    public int getItemCount() {
        return callUsers.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {

        TextView textViewUserName;
        TextView textViewUserEmail;
        TextView textViewUserUID;
        View view;
        int position;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            view = itemView;

            textViewUserName = itemView.findViewById(R.id.text_view_user_name);
            textViewUserEmail = itemView.findViewById(R.id.text_view_user_email);
            textViewUserUID = itemView.findViewById(R.id.text_view_user_UID);

            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    CallManager.getInstance().setOtherCallUser(callUsers.get(position));
                    Intent i = new Intent(context, ConnectActivity.class);
                    i.putExtra(Keys.USER_SELECTED, Keys.USER_SELECTED);
                    i.putExtra(Keys.USER_TO_BE_CALLED, textViewUserUID.getText().toString());
                    i.putExtra(Keys.NAME_TO_BE_CALLED, textViewUserName.getText().toString());
                    context.startActivity(i);
                }
            });
        }
    }
}