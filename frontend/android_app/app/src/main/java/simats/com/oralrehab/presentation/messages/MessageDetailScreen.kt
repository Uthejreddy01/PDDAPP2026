package simats.com.oralrehab.presentation.messages

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDetailScreen(
    otherUserId: String? = null, 
    onBackClick: () -> Unit = {},
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val conversationState by viewModel.conversationState
    val otherUser = (viewModel.otherUserState.value as? Resource.Success)?.data
    val currentUser = (viewModel.currentUserState.value as? Resource.Success)?.data
    var messageText by remember { mutableStateOf("") }

    LaunchedEffect(otherUserId) {
        if (otherUserId != null) {
            viewModel.startRealtimeConversationSync(otherUserId)
        }
    }

    val chatTitle = if (otherUser != null) {
        if (otherUser.name.startsWith("Dr.", ignoreCase = true)) otherUser.name else "Dr. ${otherUser.name}"
    } else "Conversation"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(chatTitle, fontWeight = FontWeight.Bold, color = Color(0xFF00695C)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF1F4F9),
                            unfocusedContainerColor = Color(0xFFF1F4F9),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    FloatingActionButton(
                        onClick = {
                            if (messageText.isNotBlank() && otherUserId != null) {
                                viewModel.sendMessage(otherUserId, messageText)
                                messageText = ""
                            }
                        },
                        containerColor = Color(0xFF00897B),
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, null)
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8F9FF))) {
            when (conversationState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF00897B))
                }
                is Resource.Error -> {
                    Text("Error loading conversation", modifier = Modifier.align(Alignment.Center), color = Color.Red)
                }
                is Resource.Success -> {
                    val messages = conversationState.data ?: emptyList()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        reverseLayout = true,
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(messages.reversed()) { msg ->
                            val isMe = (currentUser != null && msg.senderId == currentUser.uid) || msg.receiverId == otherUserId
                            ChatBubble(msg.content, isMe)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(text: String, isMe: Boolean) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart) {
        Surface(
            color = if (isMe) Color(0xFF00897B) else Color.White,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMe) 16.dp else 4.dp,
                bottomEnd = if (isMe) 4.dp else 16.dp
            ),
            border = if (isMe) null else BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = if (isMe) Color.White else Color.Black,
                fontSize = 14.sp
            )
        }
    }
}
