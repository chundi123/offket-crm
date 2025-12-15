import React, { useState, useRef, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Loader from '../../components/ui/Loader'
import {
  PaperAirplaneIcon,
  SparklesIcon,
  LightBulbIcon,
  ChatBubbleLeftRightIcon,
  DocumentTextIcon,
  UserGroupIcon
} from '@heroicons/react/24/outline'

const AIAssistantPage = () => {
  const [messages, setMessages] = useState([
    {
      id: 1,
      sender: 'ai',
      content: 'Hello! I\'m your AI Assistant. How can I help you today?',
      timestamp: new Date(Date.now() - 300000)
    }
  ])
  const [inputValue, setInputValue] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const messagesEndRef = useRef(null)

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" })
  }

  useEffect(() => {
    scrollToBottom()
  }, [messages])

  const handleSendMessage = async () => {
    if (inputValue.trim() === '') return

    // Add user message
    const newUserMessage = {
      id: messages.length + 1,
      sender: 'user',
      content: inputValue,
      timestamp: new Date()
    }

    setMessages(prev => [...prev, newUserMessage])
    const userInput = inputValue
    setInputValue('')
    setIsLoading(true)

    try {
      // Prepare conversation history for context
      const conversationHistory = messages
        .filter(msg => msg.sender === 'user' || msg.sender === 'ai')
        .slice(-10) // Keep last 10 messages for context
        .map(msg => ({
          role: msg.sender === 'user' ? 'user' : 'assistant',
          content: msg.content,
          timestamp: msg.timestamp
        }))

      // Import AI API
      const aiApi = (await import('../../api/aiApi')).default
      
      // Call real AI API
      const response = await aiApi.chat(userInput, conversationHistory)
      
      const newAiMessage = {
        id: messages.length + 2,
        sender: 'ai',
        content: response.data.message || 'I apologize, but I encountered an error processing your request.',
        timestamp: new Date(response.data.timestamp || Date.now())
      }

      setMessages(prev => [...prev, newAiMessage])
    } catch (error) {
      console.error('Error calling AI API:', error)
      
      // Fallback error message
      const errorMessage = {
        id: messages.length + 2,
        sender: 'ai',
        content: error.response?.data?.message || 
                 'I apologize, but I\'m having trouble connecting to the AI service. Please check your API configuration or try again later.',
        timestamp: new Date()
      }
      
      setMessages(prev => [...prev, errorMessage])
    } finally {
      setIsLoading(false)
    }
  }

  const handleQuickAction = (action) => {
    let prompt = ''
    
    switch (action) {
      case 'leads':
        prompt = 'Show me my best leads for this week'
        break
      case 'deals':
        prompt = 'What is the status of my current deals?'
        break
      case 'reports':
        prompt = 'Generate a summary of this month\'s sales performance'
        break
      case 'schedule':
        prompt = 'What meetings do I have today?'
        break
      default:
        prompt = action
    }
    
    setInputValue(prompt)
  }

  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSendMessage()
    }
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">AI Assistant</h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Your intelligent assistant for sales, marketing, and customer support
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
          {/* Quick Actions Sidebar */}
          <div className="lg:col-span-1">
            <Card>
              <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">Quick Actions</h3>
              
              <div className="space-y-3">
                <Button
                  variant="outline"
                  className="w-full justify-start"
                  onClick={() => handleQuickAction('leads')}
                >
                  <UserGroupIcon className="h-5 w-5 mr-2 text-blue-500" />
                  Best Leads
                </Button>
                
                <Button
                  variant="outline"
                  className="w-full justify-start"
                  onClick={() => handleQuickAction('deals')}
                >
                  <DocumentTextIcon className="h-5 w-5 mr-2 text-green-500" />
                  Deal Status
                </Button>
                
                <Button
                  variant="outline"
                  className="w-full justify-start"
                  onClick={() => handleQuickAction('reports')}
                >
                  <LightBulbIcon className="h-5 w-5 mr-2 text-yellow-500" />
                  Performance Report
                </Button>
                
                <Button
                  variant="outline"
                  className="w-full justify-start"
                  onClick={() => handleQuickAction('schedule')}
                >
                  <ChatBubbleLeftRightIcon className="h-5 w-5 mr-2 text-purple-500" />
                  Today's Schedule
                </Button>
              </div>
              
              <div className="mt-6">
                <h4 className="text-sm font-medium text-gray-900 dark:text-white mb-3">Capabilities</h4>
                <ul className="space-y-2 text-sm text-gray-600 dark:text-gray-400">
                  <li className="flex items-center">
                    <SparklesIcon className="h-4 w-4 mr-2 text-blue-500" />
                    Analyze sales data
                  </li>
                  <li className="flex items-center">
                    <SparklesIcon className="h-4 w-4 mr-2 text-blue-500" />
                    Generate reports
                  </li>
                  <li className="flex items-center">
                    <SparklesIcon className="h-4 w-4 mr-2 text-blue-500" />
                    Identify opportunities
                  </li>
                  <li className="flex items-center">
                    <SparklesIcon className="h-4 w-4 mr-2 text-blue-500" />
                    Summarize information
                  </li>
                </ul>
              </div>
            </Card>
          </div>
          
          {/* Chat Interface */}
          <div className="lg:col-span-3">
            <Card className="flex flex-col h-[calc(100vh-200px)]">
              <div className="flex items-center justify-between mb-4">
                <h3 className="text-lg font-medium text-gray-900 dark:text-white">Conversation</h3>
                <div className="flex items-center">
                  <SparklesIcon className="h-5 w-5 text-blue-500 mr-1" />
                  <span className="text-sm text-gray-600 dark:text-gray-400">AI Powered</span>
                </div>
              </div>
              
              <div className="flex-1 overflow-y-auto mb-4 space-y-4 p-4 bg-gray-50 dark:bg-gray-700/30 rounded-lg">
                {messages.map((message) => (
                  <div
                    key={message.id}
                    className={`flex ${message.sender === 'user' ? 'justify-end' : 'justify-start'}`}
                  >
                    <div
                      className={`max-w-[80%] rounded-lg p-4 ${
                        message.sender === 'user'
                          ? 'bg-blue-600 text-white'
                          : 'bg-white dark:bg-gray-700 border border-gray-200 dark:border-gray-600 text-gray-900 dark:text-white'
                      }`}
                    >
                      <div className="flex items-start">
                        {message.sender === 'ai' && (
                          <div className="flex-shrink-0 mr-3">
                            <div className="h-8 w-8 rounded-full bg-gradient-to-r from-blue-500 to-purple-600 flex items-center justify-center">
                              <SparklesIcon className="h-5 w-5 text-white" />
                            </div>
                          </div>
                        )}
                        <div>
                          <p className="whitespace-pre-wrap">{message.content}</p>
                          <p className={`text-xs mt-2 ${message.sender === 'user' ? 'text-blue-100' : 'text-gray-500 dark:text-gray-400'}`}>
                            {message.timestamp.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                          </p>
                        </div>
                        {message.sender === 'user' && (
                          <div className="flex-shrink-0 ml-3">
                            <div className="h-8 w-8 rounded-full bg-gray-200 dark:bg-gray-600 flex items-center justify-center">
                              <span className="text-gray-700 dark:text-gray-300 font-medium">U</span>
                            </div>
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
                
                {isLoading && (
                  <div className="flex justify-start">
                    <div className="max-w-[80%] rounded-lg p-4 bg-white dark:bg-gray-700 border border-gray-200 dark:border-gray-600 text-gray-900 dark:text-white">
                      <div className="flex items-center">
                        <div className="flex-shrink-0 mr-3">
                          <div className="h-8 w-8 rounded-full bg-gradient-to-r from-blue-500 to-purple-600 flex items-center justify-center">
                            <SparklesIcon className="h-5 w-5 text-white" />
                          </div>
                        </div>
                        <div>
                          <Loader size="sm" />
                        </div>
                      </div>
                    </div>
                  </div>
                )}
                
                <div ref={messagesEndRef} />
              </div>
              
              <div className="border-t border-gray-200 dark:border-gray-700 pt-4">
                <div className="flex">
                  <textarea
                    value={inputValue}
                    onChange={(e) => setInputValue(e.target.value)}
                    onKeyDown={handleKeyPress}
                    placeholder="Ask me anything..."
                    className="flex-1 min-h-[40px] max-h-32 appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-l-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                    rows="1"
                  />
                  <Button
                    variant="primary"
                    onClick={handleSendMessage}
                    disabled={isLoading || inputValue.trim() === ''}
                    className="rounded-l-none"
                  >
                    <PaperAirplaneIcon className="h-5 w-5" />
                  </Button>
                </div>
                
                <div className="mt-2 text-xs text-gray-500 dark:text-gray-400">
                  Press Enter to send, Shift+Enter for new line
                </div>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default AIAssistantPage