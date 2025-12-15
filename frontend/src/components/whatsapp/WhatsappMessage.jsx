import React from 'react';
import { Check, CheckCheck } from 'lucide-react';

export function WhatsappMessage({ message }) {
  const isMyMessage = message.sender === 'me';
  
  return (
    <div className={`flex ${isMyMessage ? 'justify-end' : 'justify-start'}`}>
      <div className={`max-w-xs md:max-w-md lg:max-w-lg xl:max-w-xl rounded-lg px-4 py-2 ${
        isMyMessage 
          ? 'bg-green-100 text-gray-800 rounded-br-none' 
          : 'bg-white text-gray-800 rounded-bl-none border border-gray-200'
      }`}>
        <p className="whitespace-pre-wrap">{message.content}</p>
        <div className={`flex items-center justify-end mt-1 space-x-1 ${
          isMyMessage ? 'text-gray-500' : 'text-gray-400'
        }`}>
          <span className="text-xs">{message.timestamp}</span>
          {isMyMessage && (
            <>
              {message.status === 'sent' && <Check className="h-4 w-4" />}
              {message.status === 'delivered' && <CheckCheck className="h-4 w-4" />}
              {message.status === 'read' && (
                <CheckCheck className="h-4 w-4" style={{ color: '#53bdeb' }} />
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}