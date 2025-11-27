package com.presentation.chatBox

data class ChatListModel(
    val name: String = "",
    val phoneNumber: String = "",
    val image: String = "",
    val userId: String = "",
    val time: String = "",
    val message: String = "",
    val profileImage: String = ""
){
    constructor() : this("", "", "", "", "", "", "")
}
