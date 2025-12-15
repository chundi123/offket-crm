import React, { useState, useEffect } from 'react';
import { Search, Plus, MoreVertical, Archive, Trash2, Bell, BellOff, UserPlus } from 'lucide-react';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Card, CardContent } from '../ui/card';
import { Input } from '../ui/input';
import { ScrollArea } from '../ui/scroll-area';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../ui/tabs';
import { WhatsappChat } from './WhatsappChat';
import { WhatsappContact } from './WhatsappContact';

export function WhatsappInbox() {
  const [activeTab, setActiveTab] = useState('chats');
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedChat, setSelectedChat] = useState(null);
  const [chats, setChats] = useState([
    {
      id: 1,
      name: 'John Smith',
      phone: '+1 (555) 123-4567',
      lastMessage: 'Thanks for the update!',
      timestamp: '10:30 AM',
      unread: 2,
      avatar: 'JS',
      status: 'online',
      entityType: 'lead',
      entityId: 101
    },
    {
      id: 2,
      name: 'Acme Corp',
      phone: '+1 (555) 987-6543',
      lastMessage: 'When can we expect the delivery?',
      timestamp: '9:15 AM',
      unread: 0,
      avatar: 'AC',
      status: 'offline',
      entityType: 'deal',
      entityId: 202
    },
    {
      id: 3,
      name: 'Sarah Johnson',
      phone: '+1 (555) 456-7890',
      lastMessage: 'I\'ll get back to you tomorrow',
      timestamp: 'Yesterday',
      unread: 0,
      avatar: 'SJ',
      status: 'away',
      entityType: 'contact',
      entityId: 303
    }
  ]);

  const [contacts, setContacts] = useState([
    {
      id: 1,
      name: 'Mike Davis',
      phone: '+1 (555) 111-2222',
      avatar: 'MD',
      entityType: 'lead',
      entityId: 102
    },
    {
      id: 2,
      name: 'Tech Solutions Inc',
      phone: '+1 (555) 333-4444',
      avatar: 'TS',
      entityType: 'deal',
      entityId: 203
    }
  ]);

  const filteredChats = chats.filter(chat => 
    chat.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    chat.phone.includes(searchTerm)
  );

  const filteredContacts = contacts.filter(contact => 
    contact.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    contact.phone.includes(searchTerm)
  );

  const handleChatSelect = (chat) => {
    setSelectedChat(chat);
  };

  return (
    <div className="flex h-full bg-gray-50">
      {/* Sidebar */}
      <div className="w-80 border-r border-gray-200 bg-white flex flex-col">
        <div className="p-4 border-b border-gray-200">
          <div className="flex items-center justify-between mb-4">
            <h1 className="text-xl font-bold text-gray-900">WhatsApp</h1>
            <Button variant="ghost" size="icon">
              <MoreVertical className="h-5 w-5" />
            </Button>
          </div>
          
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
            <Input
              placeholder="Search chats..."
              className="pl-10"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>
        </div>

        <Tabs value={activeTab} onValueChange={setActiveTab} className="flex-1 flex flex-col">
          <TabsList className="grid w-full grid-cols-2 rounded-none rounded-t-lg">
            <TabsTrigger value="chats" className="rounded-t-lg">Chats</TabsTrigger>
            <TabsTrigger value="contacts" className="rounded-t-lg">Contacts</TabsTrigger>
          </TabsList>
          
          <TabsContent value="chats" className="flex-1 mt-0">
            <ScrollArea className="h-[calc(100vh-180px)]">
              <div className="p-2">
                {filteredChats.map((chat) => (
                  <div 
                    key={chat.id}
                    className={`p-3 rounded-lg cursor-pointer hover:bg-gray-100 ${
                      selectedChat?.id === chat.id ? 'bg-green-50 border-l-4 border-green-500' : ''
                    }`}
                    onClick={() => handleChatSelect(chat)}
                  >
                    <div className="flex items-center space-x-3">
                      <div className="relative">
                        <div className="w-12 h-12 rounded-full bg-green-500 flex items-center justify-center text-white font-medium">
                          {chat.avatar}
                        </div>
                        <div className={`absolute bottom-0 right-0 w-3 h-3 rounded-full border-2 border-white ${
                          chat.status === 'online' ? 'bg-green-500' : 
                          chat.status === 'away' ? 'bg-yellow-500' : 'bg-gray-400'
                        }`} />
                      </div>
                      
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center justify-between">
                          <h3 className="font-medium text-gray-900 truncate">{chat.name}</h3>
                          <span className="text-xs text-gray-500">{chat.timestamp}</span>
                        </div>
                        
                        <div className="flex items-center justify-between">
                          <p className="text-sm text-gray-500 truncate">{chat.lastMessage}</p>
                          {chat.unread > 0 && (
                            <Badge variant="secondary" className="bg-green-500 text-white">
                              {chat.unread}
                            </Badge>
                          )}
                        </div>
                        
                        <div className="flex items-center mt-1">
                          <Badge variant="outline" className="text-xs">
                            {chat.entityType}
                          </Badge>
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </ScrollArea>
          </TabsContent>
          
          <TabsContent value="contacts" className="flex-1 mt-0">
            <ScrollArea className="h-[calc(100vh-180px)]">
              <div className="p-2">
                {filteredContacts.map((contact) => (
                  <div 
                    key={contact.id}
                    className="p-3 rounded-lg cursor-pointer hover:bg-gray-100"
                  >
                    <div className="flex items-center space-x-3">
                      <div className="w-12 h-12 rounded-full bg-blue-500 flex items-center justify-center text-white font-medium">
                        {contact.avatar}
                      </div>
                      
                      <div className="flex-1 min-w-0">
                        <h3 className="font-medium text-gray-900 truncate">{contact.name}</h3>
                        <p className="text-sm text-gray-500 truncate">{contact.phone}</p>
                        
                        <div className="flex items-center mt-1">
                          <Badge variant="outline" className="text-xs">
                            {contact.entityType}
                          </Badge>
                        </div>
                      </div>
                      
                      <Button variant="ghost" size="icon">
                        <UserPlus className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>
                ))}
              </div>
            </ScrollArea>
          </TabsContent>
        </Tabs>
        
        <div className="p-3 border-t border-gray-200 flex space-x-2">
          <Button variant="outline" className="flex-1">
            <Archive className="h-4 w-4 mr-2" />
            Archive
          </Button>
          <Button variant="outline" className="flex-1">
            <Trash2 className="h-4 w-4 mr-2" />
            Delete
          </Button>
        </div>
      </div>

      {/* Main Chat Area */}
      <div className="flex-1 flex flex-col">
        {selectedChat ? (
          <WhatsappChat chat={selectedChat} />
        ) : (
          <div className="flex-1 flex items-center justify-center bg-gray-50">
            <Card className="w-96">
              <CardContent className="p-8 text-center">
                <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                  <svg className="w-8 h-8 text-green-600" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M17.472 14.382c-.297-.149-1.758-.867-2.03-.967-.273-.099-.471-.148-.67.15-.197.297-.767.966-.94 1.164-.173.199-.347.223-.644.075-.297-.15-1.255-.463-2.39-1.475-.883-.788-1.48-1.761-1.653-2.059-.173-.297-.018-.458.13-.606.134-.133.298-.347.446-.52.149-.174.198-.298.298-.497.099-.198.05-.371-.025-.52-.075-.149-.669-1.612-.916-2.207-.242-.579-.487-.5-.669-.51-.173-.008-.371-.01-.57-.01-.198 0-.52.074-.792.372-.272.297-1.04 1.016-1.04 2.479 0 1.462 1.065 2.875 1.213 3.074.149.198 2.096 3.2 5.077 4.487.709.306 1.262.489 1.694.625.712.227 1.36.195 1.871.118.571-.085 1.758-.719 2.006-1.413.248-.694.248-1.289.173-1.413-.074-.124-.272-.198-.57-.347m-5.421 7.403h-.004a9.87 9.87 0 01-5.031-1.378l-.361-.214-3.741.982.998-3.648-.235-.374a9.86 9.86 0 01-1.51-5.26c.001-5.45 4.436-9.884 9.888-9.884 2.64 0 5.122 1.03 6.988 2.898a9.825 9.825 0 012.893 6.994c-.003 5.45-4.437 9.884-9.885 9.884m8.413-18.297A11.815 11.815 0 0012.05 0C5.495 0 .16 5.335.157 11.892c0 2.096.547 4.142 1.588 5.945L.057 24l6.305-1.654a11.882 11.882 0 005.683 1.448h.005c6.554 0 11.89-5.335 11.893-11.893a11.821 11.821 0 00-3.48-8.413z"/>
                  </svg>
                </div>
                <h3 className="text-lg font-medium text-gray-900 mb-2">WhatsApp Business</h3>
                <p className="text-gray-500 mb-6">
                  Select a chat to start messaging or create a new conversation
                </p>
                <Button>
                  <Plus className="h-4 w-4 mr-2" />
                  New Chat
                </Button>
              </CardContent>
            </Card>
          </div>
        )}
      </div>
    </div>
  );
}