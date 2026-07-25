package simats.com.oralrehab.presentation.messages

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.Message
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _messagesState = mutableStateOf<Resource<List<Message>>>(Resource.Loading())
    val messagesState: State<Resource<List<Message>>> = _messagesState

    private val _conversationState = mutableStateOf<Resource<List<Message>>>(Resource.Loading())
    val conversationState: State<Resource<List<Message>>> = _conversationState

    init {
        getMessages()
    }

    fun getMessages() {
        viewModelScope.launch {
            // For Inbox, we might want to fetch all messages or unread ones
            // For now, let's fetch unread as a starting point
            repository.getUnreadMessages().collect { resource ->
                _messagesState.value = resource
            }
        }
    }

    fun getConversation(otherUserId: String) {
        viewModelScope.launch {
            repository.getConversation(otherUserId).collect { resource ->
                _conversationState.value = resource
            }
        }
    }

    fun sendMessage(receiverId: String, content: String) {
        viewModelScope.launch {
            val message = Message(
                receiverId = receiverId,
                content = content
            )
            repository.sendMessage(message).collect {
                if (it is Resource.Success) {
                    getConversation(receiverId)
                }
            }
        }
    }
}
