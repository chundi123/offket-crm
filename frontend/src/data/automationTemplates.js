/**
 * Pre-built Automation Rule Templates
 * Ready-to-use automation rules for common scenarios
 */

export const automationTemplates = {
  // Lead Automation Templates
  autoAssignLead: {
    name: 'Auto Assign Lead by Source',
    description: 'Automatically assign leads to sales reps based on lead source',
    entityType: 'LEAD',
    triggerType: 'ON_CREATE',
    triggerConditions: {
      source: 'Website',
    },
    actions: {
      assign_lead: {
        userId: null, // Will be set based on round-robin or workload
      },
      send_notification: {
        userId: null,
        title: 'New Lead Assigned',
        message: 'You have been assigned a new lead from {{source}}',
      },
    },
    isActive: true,
    priority: 10,
  },

  leadFollowUpReminder: {
    name: 'Lead Follow-up Reminder',
    description: 'Send reminder to follow up with leads after 24 hours',
    entityType: 'LEAD',
    triggerType: 'SCHEDULED',
    triggerConditions: {
      status: 'New',
      hoursSinceCreation: 24,
    },
    actions: {
      send_notification: {
        userId: null,
        title: 'Follow-up Reminder',
        message: 'Follow up with lead: {{leadName}}',
      },
      send_email: {
        to: null,
        subject: 'Follow-up Reminder: {{leadName}}',
        body: 'Please follow up with {{leadName}} from {{company}}',
      },
    },
    isActive: true,
    priority: 5,
  },

  // Ticket Automation Templates
  autoEscalateTicket: {
    name: 'Auto Escalate High Priority Tickets',
    description: 'Automatically escalate tickets that are high priority and open for more than 2 hours',
    entityType: 'TICKET',
    triggerType: 'ON_CONDITION_MET',
    triggerConditions: {
      priority: 'HIGH',
      status: 'OPEN',
      hoursSinceCreation: 2,
    },
    actions: {
      escalate_ticket: {
        priority: 'CRITICAL',
      },
      send_notification: {
        userId: null,
        title: 'Ticket Escalated',
        message: 'Ticket {{ticketId}} has been escalated to CRITICAL',
      },
    },
    isActive: true,
    priority: 15,
  },

  ticketSLAWarning: {
    name: 'Ticket SLA Warning',
    description: 'Send warning when ticket is approaching SLA deadline',
    entityType: 'TICKET',
    triggerType: 'ON_DEADLINE_APPROACHING',
    triggerConditions: {
      hoursUntilDeadline: 2,
    },
    actions: {
      send_notification: {
        userId: null,
        title: 'SLA Warning',
        message: 'Ticket {{ticketId}} is approaching SLA deadline',
      },
      send_email: {
        to: null,
        subject: 'SLA Warning: Ticket {{ticketId}}',
        body: 'Ticket {{ticketId}} will breach SLA in 2 hours',
      },
      send_whatsapp: {
        phoneNumber: null,
        message: '⚠️ SLA Alert: Ticket {{ticketId}} has 2 hours remaining',
      },
    },
    isActive: true,
    priority: 20,
  },

  // Deal Automation Templates
  dealStaleReminder: {
    name: 'Deal Stale Reminder',
    description: 'Send reminder for deals not updated in 7 days',
    entityType: 'DEAL',
    triggerType: 'SCHEDULED',
    triggerConditions: {
      daysSinceUpdate: 7,
      status: 'OPEN',
    },
    actions: {
      send_notification: {
        userId: null,
        title: 'Stale Deal Reminder',
        message: 'Deal {{dealTitle}} has not been updated in 7 days',
      },
      create_task: {
        title: 'Follow up on stale deal: {{dealTitle}}',
        description: 'Deal has not been updated in 7 days',
        assignedToId: null,
      },
    },
    isActive: true,
    priority: 8,
  },

  dealWonNotification: {
    name: 'Deal Won Celebration',
    description: 'Send notifications and messages when a deal is won',
    entityType: 'DEAL',
    triggerType: 'ON_STATUS_CHANGE',
    triggerConditions: {
      newStatus: 'CLOSED_WON',
    },
    actions: {
      send_notification: {
        userId: null,
        title: '🎉 Deal Won!',
        message: 'Congratulations! Deal {{dealTitle}} has been closed',
      },
      send_email: {
        to: null,
        subject: 'Deal Won: {{dealTitle}}',
        body: 'Great news! The deal {{dealTitle}} worth {{dealValue}} has been closed successfully.',
      },
      send_whatsapp: {
        phoneNumber: null,
        message: '🎉 Congratulations! Deal {{dealTitle}} has been won!',
      },
    },
    isActive: true,
    priority: 12,
  },

  // Payment Automation Templates
  paymentReminder: {
    name: 'Payment Due Reminder',
    description: 'Send reminder for payments due in 3 days',
    entityType: 'DEAL',
    triggerType: 'ON_DEADLINE_APPROACHING',
    triggerConditions: {
      daysUntilDue: 3,
      paymentStatus: 'PENDING',
    },
    actions: {
      send_notification: {
        userId: null,
        title: 'Payment Due Reminder',
        message: 'Payment of {{amount}} is due in 3 days',
      },
      send_email: {
        to: null,
        subject: 'Payment Reminder: {{amount}} due in 3 days',
        body: 'This is a reminder that payment of {{amount}} is due in 3 days.',
      },
      send_sms: {
        phoneNumber: null,
        message: 'Payment reminder: {{amount}} due in 3 days',
      },
    },
    isActive: true,
    priority: 10,
  },

  paymentOverdueAlert: {
    name: 'Payment Overdue Alert',
    description: 'Send alert when payment is overdue',
    entityType: 'DEAL',
    triggerType: 'ON_CONDITION_MET',
    triggerConditions: {
      paymentStatus: 'OVERDUE',
    },
    actions: {
      send_notification: {
        userId: null,
        title: '⚠️ Payment Overdue',
        message: 'Payment of {{amount}} is now overdue',
      },
      send_email: {
        to: null,
        subject: 'URGENT: Payment Overdue - {{amount}}',
        body: 'Payment of {{amount}} is now overdue. Please take immediate action.',
      },
      send_whatsapp: {
        phoneNumber: null,
        message: '⚠️ URGENT: Payment of {{amount}} is overdue',
      },
      create_task: {
        title: 'Follow up on overdue payment: {{amount}}',
        description: 'Payment is overdue and requires immediate attention',
        assignedToId: null,
      },
    },
    isActive: true,
    priority: 25,
  },

  // Task Automation Templates
  taskDueReminder: {
    name: 'Task Due Reminder',
    description: 'Send reminder 1 hour before task due date',
    entityType: 'TASK',
    triggerType: 'ON_DEADLINE_APPROACHING',
    triggerConditions: {
      hoursUntilDue: 1,
      status: 'TODO',
    },
    actions: {
      send_notification: {
        userId: null,
        title: 'Task Due Soon',
        message: 'Task "{{taskTitle}}" is due in 1 hour',
      },
    },
    isActive: true,
    priority: 5,
  },

  // Multi-channel Templates
  newLeadWelcome: {
    name: 'New Lead Welcome Message',
    description: 'Send welcome message via multiple channels when new lead is created',
    entityType: 'LEAD',
    triggerType: 'ON_CREATE',
    triggerConditions: {},
    actions: {
      send_email: {
        to: null,
        subject: 'Welcome to {{companyName}}!',
        body: 'Hi {{leadName}}, thank you for your interest! We will contact you soon.',
      },
      send_whatsapp: {
        phoneNumber: null,
        message: 'Hi {{leadName}}! Thank you for your interest in {{companyName}}. We will contact you soon.',
      },
      send_notification: {
        userId: null,
        title: 'New Lead Created',
        message: 'New lead {{leadName}} has been added to the system',
      },
    },
    isActive: true,
    priority: 8,
  },
};

export const getTemplateByKey = (key) => {
  return automationTemplates[key];
};

export const getAllTemplates = () => {
  return Object.entries(automationTemplates).map(([key, template]) => ({
    key,
    ...template,
  }));
};

export default automationTemplates;

