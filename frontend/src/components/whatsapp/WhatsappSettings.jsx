import React, { useState } from 'react';
import { Save, Key, Phone, Shield, Bell, Palette, Globe } from 'lucide-react';
import { Button } from '../ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Input } from '../ui/input';
import { Label } from '../ui/label';
import { Switch } from '../ui/switch';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../ui/tabs';

export function WhatsappSettings() {
  const [settings, setSettings] = useState({
    phoneNumber: '+1 (555) 123-4567',
    displayName: 'Acme Inc Support',
    about: 'We provide 24/7 customer support',
    address: '123 Business Ave, City, State 12345',
    email: 'support@acme.com',
    website: 'https://www.acme.com',
    businessHours: {
      monday: { open: '09:00', close: '17:00', enabled: true },
      tuesday: { open: '09:00', close: '17:00', enabled: true },
      wednesday: { open: '09:00', close: '17:00', enabled: true },
      thursday: { open: '09:00', close: '17:00', enabled: true },
      friday: { open: '09:00', close: '17:00', enabled: true },
      saturday: { open: '10:00', close: '14:00', enabled: false },
      sunday: { open: '10:00', close: '14:00', enabled: false }
    },
    notifications: {
      messageNotifications: true,
      groupNotifications: true,
      showPreviews: true,
      sound: true
    },
    privacy: {
      lastSeen: 'contacts',
      profilePhoto: 'everyone',
      about: 'everyone',
      readReceipts: true,
      groups: 'contacts'
    },
    appearance: {
      theme: 'light',
      fontSize: 'medium'
    }
  });

  const handleSave = () => {
    // Save settings logic
    console.log('Saving settings:', settings);
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">WhatsApp Settings</h1>
        <p className="text-gray-500">Manage your WhatsApp Business account settings</p>
      </div>

      <Tabs defaultValue="account" className="space-y-6">
        <TabsList>
          <TabsTrigger value="account">Account</TabsTrigger>
          <TabsTrigger value="notifications">Notifications</TabsTrigger>
          <TabsTrigger value="privacy">Privacy</TabsTrigger>
          <TabsTrigger value="appearance">Appearance</TabsTrigger>
        </TabsList>

        <TabsContent value="account" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Key className="h-5 w-5" />
                API Credentials
              </CardTitle>
              <CardDescription>
                Configure your WhatsApp Business API connection
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="access-token">Access Token</Label>
                  <Input id="access-token" type="password" placeholder="Enter access token" />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="phone-number-id">Phone Number ID</Label>
                  <Input id="phone-number-id" placeholder="Enter phone number ID" />
                </div>
              </div>
              <div className="space-y-2">
                <Label htmlFor="webhook-verify-token">Webhook Verify Token</Label>
                <Input id="webhook-verify-token" placeholder="Enter webhook verify token" />
              </div>
              <Button>Test Connection</Button>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Phone className="h-5 w-5" />
                Business Profile
              </CardTitle>
              <CardDescription>
                Your business information visible to customers
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="display-name">Display Name</Label>
                  <Input 
                    id="display-name" 
                    value={settings.displayName}
                    onChange={(e) => setSettings({...settings, displayName: e.target.value})}
                    placeholder="Business name" 
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="phone">Phone Number</Label>
                  <Input 
                    id="phone" 
                    value={settings.phoneNumber}
                    onChange={(e) => setSettings({...settings, phoneNumber: e.target.value})}
                    placeholder="Business phone" 
                  />
                </div>
              </div>
              <div className="space-y-2">
                <Label htmlFor="about">About</Label>
                <Input 
                  id="about" 
                  value={settings.about}
                  onChange={(e) => setSettings({...settings, about: e.target.value})}
                  placeholder="Brief description of your business" 
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="address">Address</Label>
                <Input 
                  id="address" 
                  value={settings.address}
                  onChange={(e) => setSettings({...settings, address: e.target.value})}
                  placeholder="Business address" 
                />
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="email">Email</Label>
                  <Input 
                    id="email" 
                    type="email"
                    value={settings.email}
                    onChange={(e) => setSettings({...settings, email: e.target.value})}
                    placeholder="Business email" 
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="website">Website</Label>
                  <Input 
                    id="website" 
                    type="url"
                    value={settings.website}
                    onChange={(e) => setSettings({...settings, website: e.target.value})}
                    placeholder="Business website" 
                  />
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Clock className="h-5 w-5" />
                Business Hours
              </CardTitle>
              <CardDescription>
                Set your availability for automatic responses
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              {Object.entries(settings.businessHours).map(([day, hours]) => (
                <div key={day} className="flex items-center justify-between p-3 border rounded-lg">
                  <div className="font-medium capitalize">{day}</div>
                  <div className="flex items-center space-x-4">
                    <Switch 
                      checked={hours.enabled}
                      onCheckedChange={(checked) => 
                        setSettings({
                          ...settings,
                          businessHours: {
                            ...settings.businessHours,
                            [day]: {
                              ...hours,
                              enabled: checked
                            }
                          }
                        })
                      }
                    />
                    {hours.enabled ? (
                      <div className="flex items-center space-x-2">
                        <Input 
                          type="time" 
                          value={hours.open}
                          onChange={(e) => 
                            setSettings({
                              ...settings,
                              businessHours: {
                                ...settings.businessHours,
                                [day]: {
                                  ...hours,
                                  open: e.target.value
                                }
                              }
                            })
                          }
                          className="w-24"
                        />
                        <span>-</span>
                        <Input 
                          type="time" 
                          value={hours.close}
                          onChange={(e) => 
                            setSettings({
                              ...settings,
                              businessHours: {
                                ...settings.businessHours,
                                [day]: {
                                  ...hours,
                                  close: e.target.value
                                }
                              }
                            })
                          }
                          className="w-24"
                        />
                      </div>
                    ) : (
                      <span className="text-gray-500">Closed</span>
                    )}
                  </div>
                </div>
              ))}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="notifications" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Bell className="h-5 w-5" />
                Notification Settings
              </CardTitle>
              <CardDescription>
                Customize how you receive notifications
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <Label>Message Notifications</Label>
                  <p className="text-sm text-gray-500">Receive notifications for new messages</p>
                </div>
                <Switch 
                  checked={settings.notifications.messageNotifications}
                  onCheckedChange={(checked) => 
                    setSettings({
                      ...settings,
                      notifications: {
                        ...settings.notifications,
                        messageNotifications: checked
                      }
                    })
                  }
                />
              </div>
              
              <div className="flex items-center justify-between">
                <div>
                  <Label>Group Notifications</Label>
                  <p className="text-sm text-gray-500">Receive notifications for group messages</p>
                </div>
                <Switch 
                  checked={settings.notifications.groupNotifications}
                  onCheckedChange={(checked) => 
                    setSettings({
                      ...settings,
                      notifications: {
                        ...settings.notifications,
                        groupNotifications: checked
                      }
                    })
                  }
                />
              </div>
              
              <div className="flex items-center justify-between">
                <div>
                  <Label>Show Previews</Label>
                  <p className="text-sm text-gray-500">Show message previews in notifications</p>
                </div>
                <Switch 
                  checked={settings.notifications.showPreviews}
                  onCheckedChange={(checked) => 
                    setSettings({
                      ...settings,
                      notifications: {
                        ...settings.notifications,
                        showPreviews: checked
                      }
                    })
                  }
                />
              </div>
              
              <div className="flex items-center justify-between">
                <div>
                  <Label>Notification Sound</Label>
                  <p className="text-sm text-gray-500">Play sound for new notifications</p>
                </div>
                <Switch 
                  checked={settings.notifications.sound}
                  onCheckedChange={(checked) => 
                    setSettings({
                      ...settings,
                      notifications: {
                        ...settings.notifications,
                        sound: checked
                      }
                    })
                  }
                />
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="privacy" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Shield className="h-5 w-5" />
                Privacy Settings
              </CardTitle>
              <CardDescription>
                Control who can see your information
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label>Last Seen</Label>
                <Select 
                  value={settings.privacy.lastSeen}
                  onValueChange={(value) => 
                    setSettings({
                      ...settings,
                      privacy: {
                        ...settings.privacy,
                        lastSeen: value
                      }
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="everyone">Everyone</SelectItem>
                    <SelectItem value="contacts">My Contacts</SelectItem>
                    <SelectItem value="nobody">Nobody</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              
              <div className="space-y-2">
                <Label>Profile Photo</Label>
                <Select 
                  value={settings.privacy.profilePhoto}
                  onValueChange={(value) => 
                    setSettings({
                      ...settings,
                      privacy: {
                        ...settings.privacy,
                        profilePhoto: value
                      }
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="everyone">Everyone</SelectItem>
                    <SelectItem value="contacts">My Contacts</SelectItem>
                    <SelectItem value="nobody">Nobody</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              
              <div className="space-y-2">
                <Label>About</Label>
                <Select 
                  value={settings.privacy.about}
                  onValueChange={(value) => 
                    setSettings({
                      ...settings,
                      privacy: {
                        ...settings.privacy,
                        about: value
                      }
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="everyone">Everyone</SelectItem>
                    <SelectItem value="contacts">My Contacts</SelectItem>
                    <SelectItem value="nobody">Nobody</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              
              <div className="flex items-center justify-between">
                <div>
                  <Label>Read Receipts</Label>
                  <p className="text-sm text-gray-500">Show when you've read messages</p>
                </div>
                <Switch 
                  checked={settings.privacy.readReceipts}
                  onCheckedChange={(checked) => 
                    setSettings({
                      ...settings,
                      privacy: {
                        ...settings.privacy,
                        readReceipts: checked
                      }
                    })
                  }
                />
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="appearance" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Palette className="h-5 w-5" />
                Appearance
              </CardTitle>
              <CardDescription>
                Customize the look and feel of your WhatsApp
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label>Theme</Label>
                <Select 
                  value={settings.appearance.theme}
                  onValueChange={(value) => 
                    setSettings({
                      ...settings,
                      appearance: {
                        ...settings.appearance,
                        theme: value
                      }
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="light">Light</SelectItem>
                    <SelectItem value="dark">Dark</SelectItem>
                    <SelectItem value="system">System Default</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              
              <div className="space-y-2">
                <Label>Font Size</Label>
                <Select 
                  value={settings.appearance.fontSize}
                  onValueChange={(value) => 
                    setSettings({
                      ...settings,
                      appearance: {
                        ...settings.appearance,
                        fontSize: value
                      }
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="small">Small</SelectItem>
                    <SelectItem value="medium">Medium</SelectItem>
                    <SelectItem value="large">Large</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      <div className="flex justify-end">
        <Button onClick={handleSave}>
          <Save className="h-4 w-4 mr-2" />
          Save Changes
        </Button>
      </div>
    </div>
  );
}