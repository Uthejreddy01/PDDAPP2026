import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { messageApi } from '../../api/shared.api';
import { userApi } from '../../api/user.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Button } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Send, Search, User as UserIcon, MessageCircle, Clock } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

const InboxPage = () => {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const [selectedChat, setSelectedChat] = useState(null);
  const [messageText, setMessageText] = useState('');

  const { data: unread } = useQuery({
    queryKey: ['messages-unread'],
    queryFn: messageApi.getUnread,
    refetchInterval: 2000,
  });

  const { data: conversation, isLoading: loadingChat } = useQuery({
    queryKey: ['conversation', selectedChat?.uid],
    queryFn: () => messageApi.getConversation(selectedChat?.uid),
    enabled: !!selectedChat?.uid,
    refetchInterval: 1000, // Instant 1-second real-time sync
  });

  const sendMutation = useMutation({
    mutationFn: (msg) => messageApi.sendMessage(msg),
    onSuccess: () => {
      setMessageText('');
      queryClient.invalidateQueries(['conversation', selectedChat?.uid]);
      // Trigger instant UI state update
      window.dispatchEvent(new CustomEvent('instant-message-sent', { detail: { chatUid: selectedChat?.uid } }));
    }
  });

  const handleSend = (e) => {
    e.preventDefault();
    if (!messageText.trim() || !selectedChat) return;

    sendMutation.mutate({
      senderId: user.uid,
      receiverId: selectedChat.uid,
      content: messageText,
      timestamp: new Date().toISOString(),
      isRead: false
    });
  };

  const { data: doctor } = useQuery({
    queryKey: ['linked-doctor', user?.linkedDoctorId],
    queryFn: () => userApi.getUser(user?.linkedDoctorId),
    enabled: !!user?.linkedDoctorId && user?.role === 'patient',
  });

  const { data: caretaker } = useQuery({
    queryKey: ['linked-caretaker', user?.linkedCaretakerId],
    queryFn: () => userApi.getUser(user?.linkedCaretakerId),
    enabled: !!user?.linkedCaretakerId && user?.role === 'patient',
  });

  const { data: patient } = useQuery({
    queryKey: ['linked-patient', user?.linkedPatientId],
    queryFn: () => userApi.getUser(user?.linkedPatientId),
    enabled: !!user?.linkedPatientId && user?.role === 'caretaker',
  });

  const { data: patients } = useQuery({
    queryKey: ['patients'],
    queryFn: userApi.getAllPatients,
    enabled: user?.role === 'doctor',
  });

  const chats = React.useMemo(() => {
    const list = [];
    if (user?.role === 'patient') {
      if (doctor) {
        const docName = doctor.name.startsWith('Dr.') ? doctor.name : `Dr. ${doctor.name}`;
        list.push({ uid: doctor.uid || doctor.id, name: docName, role: 'doctor', lastMsg: 'Clinical communication thread', time: 'Today' });
      }
      if (caretaker) {
        list.push({ uid: caretaker.uid || caretaker.id, name: caretaker.name, role: 'caretaker', lastMsg: 'Proxy check-in active', time: 'Today' });
      }
    } else if (user?.role === 'caretaker') {
      if (patient) {
        list.push({ uid: patient.uid || patient.id, name: patient.name, role: 'patient', lastMsg: 'Recovery check-in status', time: 'Today' });
      }
    } else if (user?.role === 'doctor') {
      if (patients) {
        patients.forEach(p => {
          list.push({ uid: p.uid || p.id, name: p.name, role: 'patient', lastMsg: 'View progress dashboard', time: 'Today' });
        });
      }
    }
    return list;
  }, [user, doctor, caretaker, patient, patients]);

  React.useEffect(() => {
    if (!selectedChat && chats.length > 0) {
      setSelectedChat(chats[0]);
    }
  }, [chats, selectedChat]);

  return (
    <div className="h-[calc(100vh-140px)] flex gap-6">
      {/* Sidebar - Chat List */}
      <Card className="w-80 flex flex-col p-0 overflow-hidden">
        <div className="p-4 border-b border-gray-100">
          <h2 className="text-xl font-bold mb-4">Messages</h2>
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary" size={16} />
            <input 
              type="text" 
              placeholder="Search chats..." 
              className="w-full pl-9 pr-4 py-2 bg-gray-50 border-none rounded-lg text-sm focus:ring-1 focus:ring-primary outline-none"
            />
          </div>
        </div>
        <div className="flex-1 overflow-y-auto">
          {chats.map(chat => (
            <button
              key={chat.uid}
              onClick={() => setSelectedChat(chat)}
              className={`w-full p-4 flex items-center gap-3 transition-colors border-l-4 ${
                selectedChat?.uid === chat.uid 
                ? 'bg-primary-light/30 border-primary' 
                : 'border-transparent hover:bg-gray-50'
              }`}
            >
              <div className="w-12 h-12 rounded-full bg-white clinical-shadow flex items-center justify-center text-primary-dark font-bold">
                {chat.name.charAt(0)}
              </div>
              <div className="flex-1 text-left overflow-hidden">
                <div className="flex justify-between items-baseline">
                  <p className="font-bold text-sm truncate">{chat.name}</p>
                  <span className="text-[10px] text-text-secondary">{chat.time}</span>
                </div>
                <p className="text-xs text-text-secondary truncate">{chat.lastMsg}</p>
              </div>
            </button>
          ))}
        </div>
      </Card>

      {/* Main Chat Area */}
      <Card className="flex-1 flex flex-col p-0 overflow-hidden relative">
        <AnimatePresence mode="wait">
          {selectedChat ? (
            <motion.div 
              key={selectedChat.uid}
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              className="flex flex-col h-full"
            >
              <div className="p-4 border-b border-gray-100 flex items-center justify-between bg-surface sticky top-0 z-10">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-full bg-primary-light flex items-center justify-center text-primary-dark font-bold">
                    {selectedChat.name.charAt(0)}
                  </div>
                  <div>
                    <p className="font-bold text-text-primary">{selectedChat.name}</p>
                    <p className="text-[10px] text-success font-bold uppercase tracking-widest">Online</p>
                  </div>
                </div>
                <Button variant="ghost" size="sm" className="text-text-secondary">
                  <Clock size={18} />
                </Button>
              </div>

              <div className="flex-1 overflow-y-auto p-6 space-y-6 bg-gray-50/30">
                {conversation?.map((msg, i) => (
                  <div 
                    key={i} 
                    className={`flex ${msg.senderId === user.uid ? 'justify-end' : 'justify-start'}`}
                  >
                    <div className={`max-w-[70%] p-4 rounded-2xl clinical-shadow text-sm ${
                      msg.senderId === user.uid 
                      ? 'bg-primary text-white rounded-tr-none' 
                      : 'bg-white text-text-primary rounded-tl-none'
                    }`}>
                      {msg.content}
                      <p className={`text-[10px] mt-1 opacity-60 ${msg.senderId === user.uid ? 'text-right' : 'text-left'}`}>
                        {new Date(msg.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </p>
                    </div>
                  </div>
                ))}
                {!conversation && !loadingChat && (
                  <div className="h-full flex flex-col items-center justify-center text-text-secondary">
                    <MessageCircle size={48} className="opacity-10 mb-4" />
                    <p>No messages yet. Say hello!</p>
                  </div>
                )}
                {loadingChat && <p className="text-center text-xs text-text-secondary">Loading messages...</p>}
              </div>

              <form onSubmit={handleSend} className="p-4 bg-white border-t border-gray-100 flex gap-3">
                <input
                  type="text"
                  placeholder="Type a message..."
                  className="flex-1 px-4 py-2 rounded-xl bg-gray-50 border-none outline-none text-sm focus:ring-1 focus:ring-primary transition-all"
                  value={messageText}
                  onChange={(e) => setMessageText(e.target.value)}
                />
                <Button type="submit" size="sm" disabled={!messageText.trim() || sendMutation.isPending}>
                  <Send size={18} />
                </Button>
              </form>
            </motion.div>
          ) : (
            <div className="flex-1 flex flex-col items-center justify-center p-12 text-center">
              <div className="w-24 h-24 bg-primary-light/30 rounded-full flex items-center justify-center text-primary mb-6">
                <MessageCircle size={40} />
              </div>
              <h3 className="text-xl font-display font-bold text-text-primary">Your Inbox</h3>
              <p className="text-text-secondary mt-2 max-w-xs">
                Select a conversation from the sidebar to start messaging your clinical team or patients.
              </p>
            </div>
          )}
        </AnimatePresence>
      </Card>
    </div>
  );
};

export default InboxPage;
