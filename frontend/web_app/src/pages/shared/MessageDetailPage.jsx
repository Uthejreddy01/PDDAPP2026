import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, Send, User, Clock, CheckCheck, Paperclip } from 'lucide-react';

const mockMessages = [
  { id: '1', sender: 'Dr. Sarah Jenkins', text: 'Hello, please make sure to hold each jaw stretch for 5 full seconds.', timestamp: '10:30 AM', isDoctor: true },
  { id: '2', sender: 'Patient John', text: 'Thank you doctor! I completed all 10 reps today. Pain was around 3/10.', timestamp: '11:15 AM', isDoctor: false },
  { id: '3', sender: 'Dr. Sarah Jenkins', text: 'Great progress John! Keep up the daily sessions.', timestamp: '01:45 PM', isDoctor: true },
];

export default function MessageDetailPage() {
  const { messageId = 'M001' } = useParams();
  const navigate = useNavigate();
  const [messages, setMessages] = useState(mockMessages);
  const [replyText, setReplyText] = useState('');

  const handleSend = (e) => {
    e.preventDefault();
    if (!replyText.trim()) return;
    setMessages([
      ...messages,
      {
        id: String(Date.now()),
        sender: 'You',
        text: replyText,
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        isDoctor: false
      }
    ]);
    setReplyText('');
  };

  return (
    <div className="p-6 max-w-4xl mx-auto flex flex-col h-[calc(100vh-6rem)]">
      <button 
        onClick={() => navigate(-1)}
        className="flex items-center text-sm text-gray-500 hover:text-gray-700 transition mb-4"
      >
        <ArrowLeft className="w-4 h-4 mr-1" /> Back to Inbox
      </button>

      {/* Message Header */}
      <div className="bg-white p-4 rounded-t-xl border border-gray-200 shadow-sm flex items-center justify-between">
        <div className="flex items-center space-x-3">
          <div className="w-10 h-10 rounded-full bg-teal-100 text-teal-700 flex items-center justify-center font-bold text-sm">
            SJ
          </div>
          <div>
            <h1 className="text-base font-bold text-gray-900">Dr. Sarah Jenkins</h1>
            <p className="text-xs text-gray-500">Rehab Plan Discussion — Thread #{messageId}</p>
          </div>
        </div>
        <span className="px-2.5 py-1 bg-emerald-50 text-emerald-700 rounded-full text-xs font-semibold">
          Active Thread
        </span>
      </div>

      {/* Message List Container */}
      <div className="flex-1 bg-gray-50 p-6 overflow-y-auto border-x border-gray-200 space-y-4">
        {messages.map((m) => (
          <div 
            key={m.id} 
            className={`flex flex-col ${m.sender === 'You' || !m.isDoctor ? 'items-end' : 'items-start'}`}
          >
            <div className="flex items-center space-x-2 text-xs text-gray-400 mb-1">
              <span>{m.sender}</span>
              <span>•</span>
              <span>{m.timestamp}</span>
            </div>
            <div 
              className={`p-4 rounded-2xl max-w-md shadow-sm text-sm leading-relaxed ${
                m.sender === 'You' || !m.isDoctor
                  ? 'bg-teal-600 text-white rounded-tr-none' 
                  : 'bg-white text-gray-800 border border-gray-200 rounded-tl-none'
              }`}
            >
              {m.text}
            </div>
          </div>
        ))}
      </div>

      {/* Input Box */}
      <form onSubmit={handleSend} className="bg-white p-4 rounded-b-xl border border-gray-200 shadow-sm flex items-center space-x-3">
        <button type="button" className="p-2 text-gray-400 hover:text-gray-600 rounded-lg">
          <Paperclip className="w-5 h-5" />
        </button>
        <input 
          type="text" 
          value={replyText}
          onChange={(e) => setReplyText(e.target.value)}
          placeholder="Type your message reply..."
          className="flex-1 p-2.5 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-teal-500"
        />
        <button 
          type="submit"
          disabled={!replyText.trim()}
          className="p-2.5 bg-teal-600 text-white rounded-lg hover:bg-teal-700 disabled:opacity-50 transition"
        >
          <Send className="w-5 h-5" />
        </button>
      </form>
    </div>
  );
}
