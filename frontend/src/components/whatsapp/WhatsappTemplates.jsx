import React, { useState } from 'react';
import { Plus, Edit, Eye, Copy, Trash2, CheckCircle, Clock, XCircle, PauseCircle } from 'lucide-react';
import { Button } from '../ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Input } from '../ui/input';
import { Label } from '../ui/label';
import { Textarea } from '../ui/textarea';
import { Badge } from '../ui/badge';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from '../ui/dialog';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../ui/tabs';

export function WhatsappTemplates() {
  const [templates, setTemplates] = useState([
    {
      id: 1,
      name: 'welcome_message',
      category: 'MARKETING',
      language: 'en_US',
      status: 'APPROVED',
      content: 'Hi {{1}}, welcome to our service! We\'re excited to have you on board. How can we help you today?',
      example: 'Hi John, welcome to our service! We\'re excited to have you on board. How can we help you today?'
    },
    {
      id: 2,
      name: 'payment_reminder',
      category: 'UTILITY',
      language: 'en_US',
      status: 'APPROVED',
      content: 'Hello {{1}}, this is a friendly reminder that your payment of {{2}} is due on {{3}}. Please make the payment at your earliest convenience.',
      example: 'Hello John, this is a friendly reminder that your payment of $150.00 is due on June 30, 2023. Please make the payment at your earliest convenience.'
    },
    {
      id: 3,
      name: 'appointment_confirmation',
      category: 'UTILITY',
      language: 'en_US',
      status: 'PENDING',
      content: 'Hi {{1}}, your appointment with {{2}} has been confirmed for {{3}} at {{4}}. Please arrive 10 minutes early.',
      example: 'Hi John, your appointment with Dr. Smith has been confirmed for June 15, 2023 at 2:30 PM. Please arrive 10 minutes early.'
    },
    {
      id: 4,
      name: 'feedback_request',
      category: 'MARKETING',
      language: 'en_US',
      status: 'REJECTED',
      content: 'Dear {{1}}, we hope you enjoyed our service. Could you please take a moment to share your feedback with us?',
      example: 'Dear John, we hope you enjoyed our service. Could you please take a moment to share your feedback with us?',
      rejectionReason: 'Template contains promotional content in marketing category'
    }
  ]);

  const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false);
  const [newTemplate, setNewTemplate] = useState({
    name: '',
    category: 'UTILITY',
    language: 'en_US',
    content: ''
  });

  const handleCreateTemplate = () => {
    const template = {
      id: templates.length + 1,
      ...newTemplate,
      status: 'PENDING',
      example: newTemplate.content.replace(/\{\{(\d+)\}\}/g, (match, p1) => {
        const placeholders = ['John', '$150.00', 'June 30, 2023', '2:30 PM'];
        return placeholders[p1 - 1] || match;
      })
    };
    
    setTemplates([...templates, template]);
    setNewTemplate({ name: '', category: 'UTILITY', language: 'en_US', content: '' });
    setIsCreateDialogOpen(false);
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case 'APPROVED':
        return <CheckCircle className="h-4 w-4 text-green-500" />;
      case 'PENDING':
        return <Clock className="h-4 w-4 text-yellow-500" />;
      case 'REJECTED':
        return <XCircle className="h-4 w-4 text-red-500" />;
      case 'PAUSED':
        return <PauseCircle className="h-4 w-4 text-gray-500" />;
      default:
        return null;
    }
  };

  const getStatusVariant = (status) => {
    switch (status) {
      case 'APPROVED':
        return 'default';
      case 'PENDING':
        return 'secondary';
      case 'REJECTED':
        return 'destructive';
      case 'PAUSED':
        return 'outline';
      default:
        return 'default';
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">WhatsApp Templates</h1>
          <p className="text-gray-500">Manage your approved message templates</p>
        </div>
        <Dialog open={isCreateDialogOpen} onOpenChange={setIsCreateDialogOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Create Template
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-2xl">
            <DialogHeader>
              <DialogTitle>Create New Template</DialogTitle>
              <DialogDescription>
                Create a new WhatsApp message template. Templates must be approved by WhatsApp before use.
              </DialogDescription>
            </DialogHeader>
            <div className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="template-name">Template Name</Label>
                <Input
                  id="template-name"
                  placeholder="e.g., welcome_message"
                  value={newTemplate.name}
                  onChange={(e) => setNewTemplate({...newTemplate, name: e.target.value})}
                />
              </div>
              
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="template-category">Category</Label>
                  <Select 
                    value={newTemplate.category} 
                    onValueChange={(value) => setNewTemplate({...newTemplate, category: value})}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="UTILITY">Utility</SelectItem>
                      <SelectItem value="MARKETING">Marketing</SelectItem>
                      <SelectItem value="AUTHENTICATION">Authentication</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                
                <div className="space-y-2">
                  <Label htmlFor="template-language">Language</Label>
                  <Select 
                    value={newTemplate.language} 
                    onValueChange={(value) => setNewTemplate({...newTemplate, language: value})}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="en_US">English (US)</SelectItem>
                      <SelectItem value="en_GB">English (UK)</SelectItem>
                      <SelectItem value="es_ES">Spanish</SelectItem>
                      <SelectItem value="fr_FR">French</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>
              
              <div className="space-y-2">
                <Label htmlFor="template-content">Message Content</Label>
                <Textarea
                  id="template-content"
                  placeholder="Type your message template here. Use {{1}}, {{2}}, etc. for variables."
                  value={newTemplate.content}
                  onChange={(e) => setNewTemplate({...newTemplate, content: e.target.value})}
                  rows={4}
                />
                <p className="text-sm text-gray-500">
                  Use placeholders like {{1}}, {{2}} for dynamic content. Templates must comply with WhatsApp policies.
                </p>
              </div>
            </div>
            <DialogFooter>
              <Button variant="outline" onClick={() => setIsCreateDialogOpen(false)}>
                Cancel
              </Button>
              <Button onClick={handleCreateTemplate}>Create Template</Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      </div>

      <Tabs defaultValue="all" className="space-y-6">
        <TabsList>
          <TabsTrigger value="all">All Templates</TabsTrigger>
          <TabsTrigger value="approved">Approved</TabsTrigger>
          <TabsTrigger value="pending">Pending</TabsTrigger>
          <TabsTrigger value="rejected">Rejected</TabsTrigger>
        </TabsList>

        <TabsContent value="all" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {templates.map((template) => (
              <Card key={template.id} className="hover:shadow-md transition-shadow">
                <CardHeader className="pb-3">
                  <div className="flex justify-between items-start">
                    <div>
                      <CardTitle className="text-lg">{template.name}</CardTitle>
                      <CardDescription className="mt-1">
                        {template.category} • {template.language}
                      </CardDescription>
                    </div>
                    <Badge variant={getStatusVariant(template.status)} className="flex items-center gap-1">
                      {getStatusIcon(template.status)}
                      {template.status}
                    </Badge>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="space-y-4">
                    <div>
                      <p className="text-sm text-gray-500 mb-1">Preview:</p>
                      <p className="text-sm bg-gray-50 p-3 rounded-md">{template.example}</p>
                    </div>
                    
                    {template.rejectionReason && (
                      <div>
                        <p className="text-sm text-gray-500 mb-1">Rejection Reason:</p>
                        <p className="text-sm text-red-500 bg-red-50 p-3 rounded-md">
                          {template.rejectionReason}
                        </p>
                      </div>
                    )}
                    
                    <div className="flex justify-end space-x-2">
                      <Button variant="outline" size="sm">
                        <Eye className="h-4 w-4 mr-1" />
                        Preview
                      </Button>
                      <Button variant="outline" size="sm">
                        <Copy className="h-4 w-4 mr-1" />
                        Duplicate
                      </Button>
                      <Button variant="outline" size="sm">
                        <Edit className="h-4 w-4 mr-1" />
                        Edit
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>
        
        <TabsContent value="approved" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {templates.filter(t => t.status === 'APPROVED').map((template) => (
              <Card key={template.id} className="hover:shadow-md transition-shadow">
                <CardHeader className="pb-3">
                  <div className="flex justify-between items-start">
                    <div>
                      <CardTitle className="text-lg">{template.name}</CardTitle>
                      <CardDescription className="mt-1">
                        {template.category} • {template.language}
                      </CardDescription>
                    </div>
                    <Badge variant="default" className="flex items-center gap-1">
                      <CheckCircle className="h-4 w-4" />
                      APPROVED
                    </Badge>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="space-y-4">
                    <div>
                      <p className="text-sm text-gray-500 mb-1">Preview:</p>
                      <p className="text-sm bg-gray-50 p-3 rounded-md">{template.example}</p>
                    </div>
                    
                    <div className="flex justify-end space-x-2">
                      <Button variant="outline" size="sm">
                        <Eye className="h-4 w-4 mr-1" />
                        Preview
                      </Button>
                      <Button variant="outline" size="sm">
                        <Copy className="h-4 w-4 mr-1" />
                        Duplicate
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>
      </Tabs>
    </div>
  );
}