package simats.com.oralrehab.presentation.messages

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.Message
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _currentUserState = mutableStateOf<Resource<User>>(Resource.Loading())
    val currentUserState: State<Resource<User>> = _currentUserState

    private val _otherUserState = mutableStateOf<Resource<User>>(Resource.Loading())
    val otherUserState: State<Resource<User>> = _otherUserState

    private val _messagesState = mutableStateOf<Resource<List<Message>>>(Resource.Loading())
    val messagesState: State<Resource<List<Message>>> = _messagesState

    private val _conversationState = mutableStateOf<Resource<List<Message>>>(Resource.Loading())
    val conversationState: State<Resource<List<Message>>> = _conversationState

    init {
        loadCurrentUser()
        getMessages()
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            repository.getCurrentUser().collect { resource ->
                _currentUserState.value = resource
                if (resource is Resource.Success && resource.data != null) {
                    val user = resource.data
                    val doctorId = user.doctorId
                    if (!doctorId.isNullOrBlank()) {
                        loadOtherUser(doctorId)
                    }
                }
            }
        }
    }

    fun loadOtherUser(userId: String) {
        viewModelScope.launch {
            repository.getUserById(userId).collect { resource ->
                _otherUserState.value = resource
            }
        }
    }

    fun getMessages() {
        viewModelScope.launch {
            repository.getUnreadMessages().collect { resource ->
                _messagesState.value = resource
            }
        }
    }

    fun getConversation(otherUserId: String) {
        loadOtherUser(otherUserId)
        viewModelScope.launch {
            repository.getConversation(otherUserId).collect { resource ->
                _conversationState.value = resource
            }
        }
    }

    fun startRealtimeConversationSync(otherUserId: String) {
        loadOtherUser(otherUserId)
        viewModelScope.launch {
            while (true) {
                repository.getConversation(otherUserId).collect { resource ->
                    if (resource is Resource.Success) {
                        _conversationState.value = resource
                    }
                }
                delay(2000L)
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
