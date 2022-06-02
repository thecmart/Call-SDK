package com.callsdk.ui.FirebaseQuearyPack;

import com.callsdk.ui.actualCore.Keys;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

public class FirebaseQuearyClass {

    private static FirebaseQuearyClass instance;
    private static DatabaseReference userDatabase;

    public static FirebaseQuearyClass getInstance() {
        if (instance == null) {
            instance = new FirebaseQuearyClass();
            createDatabaseReference();
        }
        return instance;
    }

    // I HAVE TO FIGURE OUT HOW TO ORGANISE THIS DATA IN FIREBASE
    private static void createDatabaseReference () {
        userDatabase = FirebaseDatabase.getInstance().getReference(Keys.FIRESTREAM_PROD_USERS);
    }

    public Query getListOfUsers(String searchString) {
        return userDatabase.orderByChild(Keys.EMAIL).equalTo(searchString);
    }

    public Query getListOfUserNames(String searchString) {
        return userDatabase.orderByChild(Keys.USERNAME).equalTo(searchString);
    }
}
