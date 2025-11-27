package com.presentation.viewModel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.presentation.chatBox.ChatListModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayInputStream
import java.io.IOException

class BaseViewModel : ViewModel() {

    fun searchUserByPhoneNumber(
        phoneNumber: String,
        callback: (ChatListModel?) -> Unit
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.e("BaseViewModel", "User is not authenticated")
            callback(null)
            return
        }

        val databaseReference = FirebaseDatabase.getInstance().getReference("users")

        databaseReference.orderByChild("phoneNumber").equalTo(phoneNumber)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    if (dataSnapshot.exists()) {
                        val user =
                            dataSnapshot.children.first().getValue(ChatListModel::class.java)
                        callback(user)
                    } else {
                        callback(null)
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    Log.e("BaseViewModel", "Database Error: ${databaseError.message}")
                    callback(null)
                }
            })
    }

    fun getChatForUser(userId: String, callback: (List<ChatListModel>) -> Unit) {

        val chatRef = FirebaseDatabase.getInstance().getReference("users/$userId/chats")

        chatRef.orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val chatList = mutableListOf<ChatListModel>()

                    for (childSnapshot in snapshot.children) {
                        val chat = childSnapshot.getValue(ChatListModel::class.java)
                        if (chat != null) {
                            chatList.add(chat)
                        }
                    }
                    callback(chatList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("BaseViewModel", "Database Error: ${error.message}")
                    callback(emptyList())
                }
            })
    }

    private val _chatList = MutableStateFlow<List<ChatListModel>>(emptyList())
    val chatList = _chatList.asStateFlow()

    init {
        loadChatData()
    }

    fun loadChatData() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val chatRef = FirebaseDatabase.getInstance().getReference("chats")

        chatRef.orderByChild("userId").equalTo(currentUserId)
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<ChatListModel>()

                    for (childSnapshot in snapshot.children) {
                        val chat = childSnapshot.getValue(ChatListModel::class.java)
                        if (chat != null) {
                            list.add(chat)
                        }
                    }

                    _chatList.value = list
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("BaseViewModel", "Database Error: ${error.message}")
                }
            })
    }

    fun addChat(
        chat: ChatListModel,
        callback: (Boolean) -> Unit
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.e("BaseViewModel", "User is not authenticated, cannot add chat")
            callback(false)
            return
        }

        val newChatRef = FirebaseDatabase.getInstance().getReference("chats")

        val chatToSave = if (chat.userId.isNullOrEmpty()) {
            chat.copy(userId = currentUser.uid)
        } else {
            chat
        }

        val pushedRef = newChatRef.push()

        pushedRef.setValue(chatToSave)
            .addOnSuccessListener {
                Log.d("BaseViewModel", "Chat added successfully with key: ${pushedRef.key}")
                callback(true)
            }
            .addOnFailureListener { e ->
                Log.e("BaseViewModel", "Failed to add chat: ${e.message}")
                callback(false)
            }
    }

    // NOTE: this points to "chats", so when you do .child("messages")
    // the path becomes "chats/messages/...". If you actually want
    // "messages/...", change this to FirebaseDatabase.getInstance().reference.
    private val databaseReference = FirebaseDatabase.getInstance().getReference("chats")

    fun sendMessage(
        senderPhoneNumber: String,
        receiverPhoneNumber: String,
        messageText: String
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.e("BaseViewModel", "User not authenticated, cannot send message")
            return
        }

        val databaseRef = FirebaseDatabase.getInstance().reference

        val messageId = databaseRef.child("messages").push().key ?: return

        val messageData = Message(
            senderPhoneNumber = senderPhoneNumber,
            message = messageText,
            timeStamp = System.currentTimeMillis()
        )

        databaseRef.child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)
            .child(messageId)
            .setValue(messageData)
            .addOnSuccessListener {
                Log.d("BaseViewModel", "Message sent successfully")
            }
            .addOnFailureListener { e ->
                Log.e("BaseViewModel", "Failed to send message: ${e.message}")
            }

        databaseRef.child("messages")
            .child(receiverPhoneNumber)
            .child(senderPhoneNumber)
            .child(messageId)
            .setValue(messageData)
            .addOnSuccessListener {
                Log.d("BaseViewModel", "Message sent successfully")
            }
            .addOnFailureListener { e ->
                Log.e("BaseViewModel", "Failed to send message: ${e.message}")
            }
    }

    fun getMessages(
        senderPhoneNumber: String,
        receiverPhoneNumber: String,
        onNewMessage: (Message) -> Unit
    ) {
        val messagesRef = databaseReference.child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)

        messagesRef.addChildEventListener(object : ChildEventListener {

            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val message = snapshot.getValue(Message::class.java)
                if (message != null) {
                    onNewMessage(message)
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun fetchLastMessageForChat(
        senderPhoneNumber: String,
        receiverPhoneNumber: String,
        onLastMessageFetched: (String, String) -> Unit
    ) {
        val chatRef = FirebaseDatabase.getInstance().reference
            .child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)

        chatRef.orderByChild("timestamp") // or "timeStamp" if that's your DB key
            .limitToLast(1)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val child = snapshot.children.firstOrNull()
                        val lastMessage =
                            child?.child("message")?.value?.toString() ?: "No message"
                        val timestamp =
                            child?.child("timestamp")?.value?.toString() ?: "--:--"
                        onLastMessageFetched(lastMessage, timestamp)
                    } else {
                        onLastMessageFetched("No message", "--:--")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("BaseViewModel", "Error: ${error.message}")
                    onLastMessageFetched("No message", "--:--")
                }
            })
    }

    fun loadChatList(
        currentUserPhoneNumber: String,
        onChatListLoaded: (List<ChatListModel>) -> Unit
    ) {
        val chatList = mutableListOf<ChatListModel>()

        val chatRef = FirebaseDatabase.getInstance().reference
            .child("chats")
            .child(currentUserPhoneNumber)

        chatRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                if (!snapshot.exists()) {
                    onChatListLoaded(emptyList())
                    return
                }

                for (child in snapshot.children) {

                    val phoneNumber = child.key ?: continue
                    val name = child.child("name").value as? String ?: "Unknown"
                    val image = child.child("image").value as? String ?: ""   // ✅ keep as String

                    fetchLastMessageForChat(
                        senderPhoneNumber = currentUserPhoneNumber,
                        receiverPhoneNumber = phoneNumber
                    ) { lastMessage, time ->

                        chatList.add(
                            ChatListModel(
                                name = name,
                                phoneNumber = phoneNumber,   // ✅ good to keep
                                image = image,               // ✅ String, matches model
                                message = lastMessage,
                                time = time
                            )
                        )

                        if (chatList.size == snapshot.childrenCount.toInt()) {
                            onChatListLoaded(chatList)
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("BaseViewModel", "loadChatList cancelled: ${error.message}")
                onChatListLoaded(emptyList())
            }
        })
    }


    // ---------- helpers ----------

    private fun decodeBase64ToBitmap(base64Image: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64Image, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: IllegalArgumentException) {
            Log.e("BaseViewModel", "Base64 decode failed: ${e.message}")
            null
        }
    }

    // Optional helper (not currently used)
    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            val decodedByte = Base64.decode(base64String, Base64.DEFAULT)
            val inputStream = ByteArrayInputStream(decodedByte)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            null
        }
    }
}
