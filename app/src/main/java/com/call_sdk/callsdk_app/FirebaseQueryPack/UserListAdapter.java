package com.call_sdk.callsdk_app.FirebaseQueryPack;

import android.annotation.SuppressLint;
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
import com.call_sdk.callsdk_app.ConnectActivity;

import java.util.List;

public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.UserViewHolder> {

    private Context context;
    private List<CallUser> callUsers;

    // This class is for the most part a standard list adapter.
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

    // The suppression of the lint is being suppressed here because this list is only refreshed when the user
    // performs a search, so thhe position will not change that often.
    @Override
    public void onBindViewHolder (@NonNull UserListAdapter.UserViewHolder holder, @SuppressLint("RecyclerView") int position) {
        CallUser callUser = callUsers.get(position);
        holder.textViewUserName.setText(callUser.getUsername());
        holder.textViewUserEmail.setText(callUser.getEmail());
        holder.textViewUserUID.setText(callUser.getUid());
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

            // The user does not need to see the user UID, but it can be made visivle for diagnostic purposes.
            textViewUserUID.setVisibility(View.GONE);

            // If the user clicks on another user, that user will be stored in the call manager as the other user,
            // and we will switch back to the Connect Activity.
            view.setOnClickListener(view -> {
                CallManager.getInstance().setOtherCallUser(callUsers.get(position));
                Intent i = new Intent(context, ConnectActivity.class);
                i.putExtra(Keys.USER_SELECTED, Keys.USER_SELECTED);
                i.putExtra(Keys.USER_TO_BE_CALLED, textViewUserUID.getText().toString());
                i.putExtra(Keys.NAME_TO_BE_CALLED, textViewUserName.getText().toString());
                context.startActivity(i);
            });
        }
    }
}