import React from 'react';
import { Phone, MessageCircle, User, Building, Mail, Tag } from 'lucide-react';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';

export function WhatsappContact({ contact }) {
  return (
    <div className="p-6 border-b border-gray-200">
      <div className="flex flex-col items-center mb-6">
        <div className="w-24 h-24 rounded-full bg-blue-500 flex items-center justify-center text-white text-2xl font-bold mb-4">
          {contact.avatar}
        </div>
        <h2 className="text-xl font-bold text-gray-900">{contact.name}</h2>
        <p className="text-gray-500">{contact.phone}</p>
        <Badge className="mt-2">{contact.entityType.toUpperCase()}</Badge>
      </div>
      
      <div className="space-y-4">
        <div className="flex items-center space-x-3">
          <Phone className="h-5 w-5 text-gray-400" />
          <span className="text-gray-700">{contact.phone}</span>
        </div>
        
        <div className="flex items-center space-x-3">
          <Mail className="h-5 w-5 text-gray-400" />
          <span className="text-gray-700">{contact.email || 'No email provided'}</span>
        </div>
        
        <div className="flex items-center space-x-3">
          {contact.entityType === 'deal' ? (
            <Building className="h-5 w-5 text-gray-400" />
          ) : (
            <User className="h-5 w-5 text-gray-400" />
          )}
          <span className="text-gray-700">
            {contact.entityType === 'deal' ? 'Company' : 'Individual'} contact
          </span>
        </div>
        
        <div className="flex items-center space-x-3">
          <Tag className="h-5 w-5 text-gray-400" />
          <span className="text-gray-700">#{contact.entityId}</span>
        </div>
      </div>
      
      <div className="flex space-x-3 mt-6">
        <Button className="flex-1">
          <Phone className="h-4 w-4 mr-2" />
          Call
        </Button>
        <Button variant="outline" className="flex-1">
          <MessageCircle className="h-4 w-4 mr-2" />
          Message
        </Button>
      </div>
    </div>
  );
}