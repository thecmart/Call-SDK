# Call-SDK

## Basic Information: ##

Call-SDK is an open source video and audio calling framework for android. You can test it by cloning it from the master branch and running it on your firebase account.  You can integrate this project into your own application in order to be able to make audio and video calls between users of your app.

## Licence ##

Call-SDK uses the [Apache 2.0 license](https://www.apache.org/licenses/LICENSE-2.0)

## Integration: ##

These are the steps you have to perform in order to integrate WebRTC-New into your application:

Requirements in project:

You will need to add

`classpath 'com.android.tools.build:gradle:7.2.2'`

and

`classpath 'com.google.gms:google-services:4.3.10'`

to your dependencies in the project level build gradle file.
``
buildscript {
     repositories {
          google()
          jcenter()
     }
     dependencies {
          classpath 'com.android.tools.build:gradle:7.2.2'
          classpath 'com.google.gms:google-services:4.3.10'
     }
}
``
## Dependencies: ##

(Need to add the dependencies for my project here)

In your `Manifest.xml` file, you have to add the following:

``<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.DISABLE_KEYGUARD" />``

In your project level `build.gradle` file, in the section
`allprojects {
    repositories {`
you will have to add:

``google()
jcenter()
maven { url "https://chatsdk.jfrog.io/artifactory/release/chat-sdk-android" }
maven { url "https://chatsdk.jfrog.io/artifactory/release/chatkit" }
maven { url "https://chatsdk.jfrog.io/artifactory/release/matisse" }
mavenCentral()``

Make sure these elements are added in that order. I am aware that `jcenter()` is defunct, but Web-RTC still needs it.
In your `settings.gradle` file, you may have to deactivate
``dependencyResolutionManagement {
repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
repositories {
google()
mavenCentral()
maven { url 'https://jitpack.io' }
jcenter()
}
}``
depending on what targeted version of android you have.

Import these elements into the `dependencies` section of your app level `build.gradle` file:

``implementation 'androidx.appcompat:appcompat:1.5.1'
implementation 'com.google.android.material:material:1.7.0'
implementation 'sdk.chat:firestream:5.4.2'
implementation 'sdk.chat:firestream-realtime:5.4.2'
implementation 'org.webrtc:google-webrtc:1.0.30039'
implementation 'com.github.thecmart:Call-SDK:1.0.0'``

**Once you have successfully imported the project:**

The best place to initialize the Call SDK is in the onCreate method of your Application subclass.
If you don't already have this class, create it:

``
public class MainApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Call SDK intialization goes here
   }
}``

Register this class in your `AndroidManifest.xml`:

`<application android:name=".MainApp">`

In the section where the Call SDK initialization goes; add this code:

        FirebaseMessaging.getInstance().isAutoInitEnabled();

        // Debug.waitForDebugger();

        // The Firebase app is responsible for the background connection with firebase.
        FirebaseApp.initializeApp(this);
        // Fire Stream is responsible for the packaging of data and direct communicating with Firebase.
        Fire.stream().initialize(this, new RealtimeService());
        // These two settings are needed for the app to be able to receive the latest messages, even if the phone was asleep.
        Fire.stream().getConfig().deleteMessagesOnReceipt = false;
        Fire.stream().getConfig().emitEventForLastMessage = true;
        // Must instantiate the config instance here before we do anything else with it.
        Config.getInstance();
        // This is the number of milliseconds before a call that rings is cancelled due to the other user not responding.
        Config.setRingTimeoutTime(120000);
        // The number of milliseconds a call will go on for before it times out.
        Config.setCallTimeoutTime(3600000);
        // This is the default avatar image placeholder.
        Config.setDefaultProfilePlaceholder(R.drawable.icn_100_profile);
        // This is the STUN Server that is used to generate the ICE candidates.
        Config.setStunServer("stun:stun.l.google.com:19302");
        // This is the number of milliseconds it will take the app to declare the user offline if it does not receive any online report from the other user.
        Config.setOnlineCheckTimeoutTime(30000);
        // This is the number of milliseconds it will take the phone to send another online report to the other phone it is making a call to.
        Config.setOnlineReportInterval(5000);
        // This is the Firebase server key needed for sending firebase push notifications from one phone to another.
        Config.setServerKey("");

        // These are all of the interfaces that communicate with firebase for various reasons.

        // These are the classes that connect the CallManager to the messengers that send and receive non-WebRTC messages from firebase.
        CallManager.getInstance().setSIPMessageReceiverGateway(new SIPMessageReceiverGateway());
        CallManager.getInstance().setSIPMessageSenderGatewayInterface(new SIPMessageSenderGateway());

        // These are the classes that connect the CallManager to the messengers that send and receive WebRTC messages from firebase.
        CallManager.getInstance().setWebRTCMessageReceiverGateway(new WebRTCMessageReceiverGateway());
        CallManager.getInstance().setWebRTCMessageSenderGatewayInterface(new WebRTCMessageSenderGateway());

        // This is the class that directly sends all messages to firebase
        CallManager.getInstance().setFirebaseMessageSenderInterface(new FirebaseMessageSender() {});

        // This is the class that sets this user's individual firebase token, which is needed for sending Firebase Cloud Messages (FCM) to each other.
        CallManager.getInstance().setFirebaseTokenProcessor(new FirebaseTokenProcessor() {});

        // This is the Class that sends the Firebase Cloud messages.
        CallManager.getInstance().setCallNotificationInterface(new CallNotificationHandler());
        CallManager.getInstance().setQueryInterface(new UserSearchActivity());

        // This is the Class that handles the firebase authentication.
        CallManager.getInstance().setFirebaseAuthenticator(new FirebaseAuthState());

        // FCM push notification setup.
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.bell_phone);

        // Creating an Audio Attribute
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build();

        // FCM incoming push notification channel setup.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            NotificationChannel channel = new NotificationChannel("message", "message", NotificationManager.IMPORTANCE_HIGH);
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[] { 1000, 2000, 3000, 4000, 5000 });
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setDescription(Keys.CALL_NOTIFICATIONS);
            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(soundUri,audioAttributes);
            channel.enableLights(true);
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }

        // This is the context of the entire package.
        Context context = this;
        Config.setContext(context);``

You can now modify the initial settings as needed.

## Firebase Setup: ##
1.	Go to the Firebase website and sign up or log in.
2.	Go to the Firebase Console and make a new project.
3.	Click Add project.
4.	Choose a name and a location.
5.	Click Settings (the gear icon). On the General tab, click Add App -> Add Firebase to your Android app.
6.	Enter your package name - found in your app's build.gradle file, app name and SHA-1 key (required for phone sign-in).
7.	Download the google-services.json file and add it to your app project. It should be added inside the app folder.
8.	In the Firebase Console click Database, scroll down and create a new Realtime Database -> Start in test mode.
9.	In the Firebase dashboard click Authentication -> Sign-in method and enable all the appropriate methods.

## Push Notifications: ##

In order to be able to send firebase cloud notifications, you will need to use your firebase server key. In order to retrieve your firebase server key, go to your firebase console. Go into your project. Go to Project Overview -> Project Settings. Click on Cloud Messaging. Copy the server key.
The current setup is to place the server key into the FirebaseMessagingRetrofitClient interface where it says “Authorization:key=” after the = sign. This setup is however not entirely secure, as any user who decompiles the code will be able to retrieve the key. You can change this by setting up your own FCM system within the project.

## Firebase Rules: ##

Make sure your firebase database rules are set up so as to prevent any tampering. At its most basic, what you need to do is make sure that only people who are logged in to your app are able to read or write to your firebase database. On top of that, the rules for the tokens are written such that each user can write his or her own token into the list, but everyone can read all of the tokens.

`
{
  "rules": {
    "firestream": {
      "prod": {
        "users": {
          ".indexOn": ["email", "username"],
          "$user_id": {
            "messages": {
              ".indexOn": [
                "from",
                "date"
              ]
            }
          },
              ".write": "auth != null",
              ".read": "auth != null"
        }
      }
    },
      "Tokens": {
        "$user_id": {
        ".read": "auth != null",
        ".write": "auth != null && $user_id === auth.uid"
        }
      }
  }
}
`

You can however modify the rules if you want in order to further restrict the writing and reading privileges. Any user has to be able to write to another user’s “messages” branch, and any user has to be able to read all the data in another user’s $user_id branch except for the message branch. Each user also has to be able to write and read all of their own data. Other than that, all writing and reading can be restricted if need be.

## Interaction with the project / Module designation: ##

**In the `MainApplication` class, the various modules that perform specific functions are loaded into the app. These can be exchanged or modified as needed:**

The Firebase app is responsible for the background connection with firebase.
`FirebaseApp.initializeApp(this);`

Fire Stream is responsible for the packaging of data and direct communicating with Firebase.
`Fire.stream().initialize(this, new RealtimeService());`

These two settings are needed for the app to be able to receive the latest messages, even if the phone was asleep.
`Fire.stream().getConfig().deleteMessagesOnReceipt = false;`

Same as above.
`Fire.stream().getConfig().emitEventForLastMessage = true;`

Must instantiate the config instance here before we do anything else with it.
`Config.getInstance();`

This is the number of milliseconds before a call that rings is cancelled due to the other user not responding.
`Config.setRingTimeoutTime(120000);`

The number of milliseconds a call will go on for before it times out.
`Config.setCallTimeoutTime(3600000);`

This is the default avatar image placeholder.
`Config.setDefaultProfilePlaceholder(R.drawable.icn_100_profile);`

This is the STUN Server that is used to generate the ICE candidates.
`Config.setStunServer("stun:stun.l.google.com:19302");`

This is the number of milliseconds it will take the app to declare the user offline if it does not receive any online report from the other user.
`Config.setOnlineCheckTimeoutTime(15000);`

This is the number of milliseconds it will take the phone to send another online report to the other phone it is making a call to.
`Config.setOnlineReportInterval(5000);`


**These are all of the interfaces that communicate with firebase for various reasons:**

These are the classes that connect the CallManager to the messengers that send and receive non-WebRTC messages from firebase.
`CallManager.getInstance().setSIPMessageReceiverGateway(new SIPMessageReceiverGateway());`
`CallManager.getInstance().setSIPMessageSenderGatewayInterface(new SIPMessageSenderGateway());`

These are the classes that connect the CallManager to the messengers that send and receive WebRTC messages from firebase.
`CallManager.getInstance().setWebRTCMessageReceiverGateway(new WebRTCMessageReceiverGateway());`
`CallManager.getInstance().setWebRTCMessageSenderGatewayInterface(new WebRTCMessageSenderGateway());`

This is the class that directly sends all messages to firebase.
`CallManager.getInstance().setFirebaseMessageSenderInterface(new FirebaseMessageSender() {});`

This is the class that sets this user's individual firebase token, which is needed for sending Firebase Cloud Messages (FCM) to each other.
`CallManager.getInstance().setFirebaseTokenProcessor(new FirebaseTokenProcessor() {});`

This is the class that sends the Firebase Cloud messages.
`CallManager.getInstance().setCallNotificationInterface(new CallNotificationHandler());`

This is the class that carries out the search for a user to call.
`CallManager.getInstance().setQueryInterface(new UserSearchActivity());`

This is the class that handles the firebase authentication.
`CallManager.getInstance().setFirebaseAuthenticator(new FirebaseAuthState());`

## Staging Activity (Connect Activity): ##

The primary means of interacting with the app is with the `ConnectActivity`. This is where another user whom you want to call can be selected via the search activity, and a call can be made.  You can either use the Activity as it appears in the demo version, or you can subclass it and use it as you will. In order to subclass it you can extend it by writing `Extends ConnectActivity`.

**The method setup of the activity is as follows:**

`createSignInIntent()` is the method that performs the sign in into Firebase.

`getAndPresentMessage()` is the method that presets messages to the user that are sent from the `CallManager`.

`updateToken()` contacts Firebase and re-sets the token on the Firebase database which is required for the Firebase Cloud Messaging (FCM) to work.

`getUserNameForUID()` is the method retrieves the username of another user from Firebase and loads it into the `ConnectActivity`.

`setOtherUserName()` this writes the name of the other user into the appropriate space in the `ConnectActivity`.

`showToast()` places messages on the screen.

`setAllFirebaseAndUIData()` this method is triggered when a user logs in or when the activity is resumed. It triggers `updateToken()` and `checkIfUserHasUsername()`.

`updateUI()` changes what is on the screen based on if a user is logged in or not.

`toggleLoginButtons()` is controlled by updateUI.

`checkIfUserHasUsername()` checks if the account that the user that has just logged in on actually has an official user name in the firebase database.

`makeUserGetAUsername()` if the user has no username, this method is triggered.

`writeUsernameToFirebase()` when a username is selected, it will check to see that no one else has that name in firebase, and then writes it to the user’s account if no one else has it yet.

`signInAnonymously()` you can use this method if you want to set up anonymous login.

`onRequestPermissionResult()` this method responds to what the user inputs for the permissions. There are several permissions that are required for the app to function. If the user inputs no to any one of them the app will inform the user that it is requires and then turn itself off.

`messageFromCallManager()` this method handles the messages that are sent to it from the `CallManager`.

## Search Activity: ##

The `UserSearchActivity` is used to find a user on firebase that you can then make a call to.

The `UserSearchActivity` is located in the `FirebaseQueryPack`. It’s methods are as follows:

`onCreate()` is what sets the search by email and search by username buttons. These have the effect of accessing firebase and searching for a given username or email address. Your firebase database will have to be configured to allow indexing for each of these data points. See the FirebaseSetup section for more information. When the data returns from firebase, the valueEventListener responds and the user is presented in the recycler view below the buttons, called userListView in this case. Clicking on one of the users will result in that user being designated as the other call user in the `CallManager`, and the current activity is re-set to the `ConnectActivity`.

Using your own Search Activity:

If you want to subclass the `UserSearchActivity` or use your own Search Activity, the interfacing points are as follows:

The `UserSearchActivity` is triggered from the `ConnectActivity` with the search button.

It uses the `userListAdapter` object to list the users, and then when a particular user is clicked, an intent is created to start the `ConnectActivity` again. Before the intent is sent, the line `CallManager.getInstance().setOtherCallUser(callUsers.get(position));` is used to set the selected user as the party to be called.

The intent is then triggered and the `ConnectActivity` uses the data to designate the selected user as the user to be called in the `CallManager`. 

## Ringing Activity: ##

The `RingingActivity` is what the user sees while making a call, or receiving a call. Once a call is answered it then switches to the `CallActivity`.

`oncreate()` creates the views, which change depending on whether the pending call is going to be a video call or an audio call.

`messageFromCallManager()` is the method which is called when the `CallManager` sends a message to the activity. If the call is accepted or declined, or an error occurs, the message is sent to this method.

`displayCallEndedMessage()` displays a dialog box to the user in the event that the call in declined by the other user or if there is an internet connection problem.

## Call Activity: ##

This is where the call actually happens. There are two fragments the activity employs; the `VideoCallFragment` and `AudioCallFragment`, depending on whether the call is a video call or an audio call.

`onCreate()` is where the appropriate fragment is selected based on what kind of call it is.

`executeCreateCallModel()` is how the call model is instantiated and loaded with the data of the current call.

`messageFromCallManager()` is the method which is called when the `CallManager` sends a message to the activity. If the call is ended, if the internet connection fails, or an error occurs, the message is sent to this method.

`cancelTimer()` when the call is ended, the relevant fragment is told to end its call timer that is displayed on screen.

`displayCallEndedMessage()` is used to show a dialog box when the call is ended, either by the user ending the call, or the other user ending it, or by an internet connection failure.

## Audio Call Fragment ##

The `AudioCallFragment` receives a weak reference to the CallActivity when it is instantiated.

`onCreateView()` is used to set up all if the views and buttons. In this case there are no video screen to worry about.

`setUserImage()` can be used if you want to post an avatar image of the user you are calling on the screen. You will need give the method the URL of the image.

`startTimer()` creates the timer that you see at the top of the screen.

`onRequestVideoCallReceived()` is triggered when the other user requests to switch to a video call.

`onRequestVideoCallDenied()` is triggered when you request the other user to switch to a video call and the other user denies it.

`onRequestForVideoCallCancelled()` is triggered if the other user requests to switch to a video call and then retracts the request.

`setOtherUserId()` writes the UID of the other user to the fragment.

`cancelTimer()` this ends the call timer on the screen.

## Video Call Fragment ##

The `VideoCallFragment` receives a weak reference to the CallActivity when it is instantiated.

`onCreateView()` is used to set up all if the views and buttons. The video surfaces are configured using objects from the `CallManager`.

`startTimer()` creates the timer that you see at the top of the screen.

`onTouch()` configures how the video surfaces respond to being touched. You can move the little screen around the larger one, and it will snap into place in the closest of the four corners.

`setSwappedFeeds()` when triggered switches the views of the large and small video surfaces. It is triggered by clicking on the small video surface.

`setOtherUserId()` writes the UID of the other user to the fragment.

`cancelTimer()` this ends the call timer on the screen.

`releasePipRenderer()` this is triggered when the call ends. It deactivates the rendering engine since the screens no longer exist.

## Firebase Cloud Messaging (FCM): ##

In order for the app to work, it has to be able to send Firebase Cloud Messages (FCM) from one phone to another. This is because the phone you are calling will probably have this app in the background, or the phone itself will be asleep. The FCM message wakes the phone up and/or pulls the app into the foreground.

**The current way this is set up is as follows:**

The FCM messaging is done in the call-sdk-notifications module. The FCM messages are sent via the `CallNotificationHandler` class. Volley is used via the client class and the `FCMSenderSingleton` interface is used to set up the actual message.

**IMPORTANT! THIS CONCERNS YOUR SERVER KEY!**

In the `CallNotificationHandler` you will find the firebase server key authorization key, which is taken from the `Config` file. In order for this app to work for you, you will need to retrieve your own authorization key from your firebase console and store it in the `Config` file via `Config.setServerKey()` in the `MainApplication` class. This system is not as secure as it could be, and you may want to configure your FCM sending mechanism in a more secure manner depending on what kinds of clientele will have access to your app.

The FCM messages are constructed in the `FirebaseCloudMessageJSONGenerator` class. The `FirebaseTokenProcessor` loads the token of the individual user into firebase so that other users can retrieve that token in order to be able to contact you as a user directly using FCM messages in order to start calls. The `MyResponse` class is where the integers are located that allow you to process the response from firebase in `CallNotificationHandler` when you get a response back from firebase as to the sending of an FCM. The class `MyFireBaseMessagingService` handles the incoming FCM message. At the moment the appropriate method is empty, but it can be modified to suit your specific needs.
The messages as of right now only serve to wake the other phone up and/or pull the app into the foreground so that it can respond to the incoming call. The messages are triggered in two places in the `ConnectActivity`. Once for triggering a video call, and once for an audio call. Look for the two `callNotificationHandler.sendNotifications` lines. When the respective buttons for these are clicked, the `CallNotificationHandler` interface in the `ConnectActivity` is given the command to start either a video call or an audio call depending on which button was pressed. The `CallNotificationHandler` interface connecting the `CallNotificationHandler` to the `ConnectActivity` is set in the `MainApplication`. You can configure this setup to send and receive notifications in any way you like.

Currently, if one is called while either the phone is asleep or the app is in the background, one will receive a notification. If one clicks on the notification, one is taken through the start up process of the app. As there will be a start call message pending, the `ConnectActivity` will be started, and it will immediately switch to the `RingingActivity`, as the `messageFromCallManager` method will be triggered in `ConnectActivity` with the `InternalMessage.Start_Call` tag. When you integrate this project into your own you will have to make your initially launched activity a subclass of the `ConnectActivity` so that the `RingingActivity` can be launched from it.

**Adding your own FCM messaging setup:**

If you would like to add your own FCM messaging setup, there are several interfacing points that are important. You can modify the `FirebaseCloudMessage` class to change the way the FCM messages are created. The only critical parts of them are the string `to`, which is the token code used to identify the user the message will be sent to, and the `channel_id` strings, which in this case have to be called "message", so that the receiving app will be able to the receive the message. If you are going to change this then you will also have to change the `message` strings in the `MainApplication` class in the `FCM incoming push notification channel setup` section. This creates the channel for the incoming FCM messages. Beyond this, the strings `body` and `title` are what control what the receiver sees on the incoming message.
You can alter how the message is received in `MyFirebaseMessagingService` if you so choose. Please consult the following [https://miro.medium.com/max/4800/1*MmFVYxlyWlZ7PGEWX30dug.png](https://miro.medium.com/max/4800/1*MmFVYxlyWlZ7PGEWX30dug.png "image") if you want to learn how android handles incoming push messages.