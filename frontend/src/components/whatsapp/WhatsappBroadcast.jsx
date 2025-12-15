import React, { useState } from 'react';
import { Send, Calendar, Users, FileText, Clock, BarChart3 } from 'lucide-react';
import { Button } from '../ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Input } from '../ui/input';
import { Label } from '../ui/label';
import { Textarea } from '../ui/textarea';
import { Badge } from '../ui/badge';
import { Switch } from '../ui/switch';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../ui/tabs';

export function WhatsappBroadcast() {
  const [message, setMessage] = useState('');
  const [recipients, setRecipients] = useState([]);
  const [scheduled, setScheduled] = useState(false);
  const [scheduleDate, setScheduleDate] = useState('');
  const [scheduleTime, setScheduleTime] = useState('');

  const sampleBroadcasts = [
    {
      id: 1,
      name: 'Summer Sale Promotion',
      message: 'Get 20% off on all products this summer! Limited time offer.',
      recipients: 1247,
      sent: 1247,
      delivered: 1205,
      read: 980,
      status: 'completed',
      createdAt: '2023-06-15'
    },
    {
      id: 2,
      name: 'New Product Launch',
      message: 'Introducing our latest innovation. Check it out now!',
      recipients: 892,
      sent: 892,
      delivered: 876,
      read: 654,
      status: 'completed',
      createdAt: '2023-06-10'
    },
    {
      id: 3,
      name: 'Customer Feedback Request',
      message: 'We value your opinion. Please share your feedback with us.',
      recipients: 2156,
      sent: 2156,
      delivered: 2101,
      read: 1432,
      status: 'completed',
      createdAt: '2023-06-05'
    }
  ];

  const handleSubmit = (e) => {
    e.preventDefault();
    // Handle broadcast submission
    console.log('Broadcast submitted:', { message, recipients, scheduled, scheduleDate, scheduleTime });
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">WhatsApp Broadcast</h1>
        <p className="text-gray-500">Send messages to multiple contacts at once</p>
      </div>

      <Tabs defaultValue="create" className="space-y-6">
        <TabsList>
          <TabsTrigger value="create">Create Broadcast</TabsTrigger>
          <TabsTrigger value="history">Broadcast History</TabsTrigger>
          <TabsTrigger value="analytics">Analytics</TabsTrigger>
        </TabsList>

        <TabsContent value="create" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Create New Broadcast</CardTitle>
              <CardDescription>
                Send a message to multiple contacts simultaneously
              </CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleSubmit} className="space-y-6">
                <div className="space-y-2">
                  <Label htmlFor="broadcast-name">Broadcast Name</Label>
                  <Input id="broadcast-name" placeholder="e.g., Summer Sale Promotion" />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="message">Message</Label>
                  <Textarea
                    id="message"
                    placeholder="Type your message here..."
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    rows={4}
                  />
                  <p className="text-sm text-gray-500">
                    {message.length}/1000 characters
                  </p>
                </div>

                <div className="space-y-2">
                  <Label>Recipients</Label>
                  <div className="flex flex-wrap gap-2">
                    <Badge variant="secondary">All Leads (245)</Badge>
                    <Badge variant="secondary">Premium Customers (187)</Badge>
                    <Button variant="outline" size="sm">+ Add Recipients</Button>
                  </div>
                </div>

                <div className="flex items-center space-x-2">
                  <Switch
                    id="scheduled"
                    checked={scheduled}
                    onCheckedChange={setScheduled}
                  />
                  <Label htmlFor="scheduled">Schedule for later</Label>
                </div>

                {scheduled && (
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="schedule-date">Date</Label>
                      <Input
                        id="schedule-date"
                        type="date"
                        value={scheduleDate}
                        onChange={(e) => setScheduleDate(e.target.value)}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="schedule-time">Time</Label>
                      <Input
                        id="schedule-time"
                        type="time"
                        value={scheduleTime}
                        onChange={(e) => setScheduleTime(e.target.value)}
                      />
                    </div>
                  </div>
                )}

                <div className="flex justify-end space-x-3">
                  <Button variant="outline">Save Draft</Button>
                  <Button type="submit">
                    <Send className="h-4 w-4 mr-2" />
                    Send Broadcast
                  </Button>
                </div>
              </form>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="history" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Broadcast History</CardTitle>
              <CardDescription>
                View your previous broadcasts and their performance
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {sampleBroadcasts.map((broadcast) => (
                  <div key={broadcast.id} className="border rounded-lg p-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <h3 className="font-medium text-gray-900">{broadcast.name}</h3>
                        <p className="text-sm text-gray-500 mt-1">{broadcast.message}</p>
                        <div className="flex items-center space-x-4 mt-2">
                          <span className="text-sm text-gray-500">
                            <Users className="inline h-4 w-4 mr-1" />
                            {broadcast.recipients} recipients
                          </span>
                          <span className="text-sm text-gray-500">
                            <Clock className="inline h-4 w-4 mr-1" />
                            {broadcast.createdAt}
                          </span>
                          <Badge variant={
                            broadcast.status === 'completed' ? 'default' : 'secondary'
                          }>
                            {broadcast.status}
                          </Badge>
                        </div>
                      </div>
                      <Button variant="outline" size="sm">View Details</Button>
                    </div>
                    
                    <div className="grid grid-cols-4 gap-4 mt-4 pt-4 border-t">
                      <div className="text-center">
                        <div className="text-lg font-medium">{broadcast.sent}</div>
                        <div className="text-sm text-gray-500">Sent</div>
                      </div>
                      <div className="text-center">
                        <div className="text-lg font-medium">{broadcast.delivered}</div>
                        <div className="text-sm text-gray-500">Delivered</div>
                      </div>
                      <div className="text-center">
                        <div className="text-lg font-medium">{broadcast.read}</div>
                        <div className="text-sm text-gray-500">Read</div>
                      </div>
                      <div className="text-center">
                        <div className="text-lg font-medium">
                          {Math.round((broadcast.read / broadcast.sent) * 100)}%
                        </div>
                        <div className="text-sm text-gray-500">Read Rate</div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="analytics" className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">Total Broadcasts</CardTitle>
                <BarChart3 className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">24</div>
                <p className="text-xs text-muted-foreground">+2 from last month</p>
              </CardContent>
            </Card>
            
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">Total Recipients</CardTitle>
                <Users className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">12,892</div>
                <p className="text-xs text-muted-foreground">+180 from last month</p>
              </CardContent>
            </Card>
            
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">Avg. Delivery Rate</CardTitle>
                <Send className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">96.8%</div>
                <p className="text-xs text-muted-foreground">+1.2% from last month</p>
              </CardContent>
            </Card>
            
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">Avg. Read Rate</CardTitle>
                <FileText className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">68.2%</div>
                <p className="text-xs text-muted-foreground">+3.1% from last month</p>
              </CardContent>
            </Card>
          </div>
          
          <Card>
            <CardHeader>
              <CardTitle>Broadcast Performance</CardTitle>
              <CardDescription>
                Track your broadcast campaign effectiveness over time
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="h-64 flex items-center justify-center">
                <p className="text-gray-500">Performance chart would be displayed here</p>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}