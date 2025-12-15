# Complete Directory Structure

```
src/
│
├── app/
│   ├── App.jsx
│   └── routes.jsx
│
├── assets/
│   ├── images/
│   │   ├── logos/
│   │   ├── illustrations/
│   │   └── avatars/
│   └── icons/
│
├── components/
│   ├── common/
│   │   ├── Avatar.jsx
│   │   ├── Badge.jsx
│   │   ├── Button.jsx
│   │   ├── Card.jsx
│   │   ├── Modal.jsx
│   │   ├── Spinner.jsx
│   │   └── Table.jsx
│   │
│   ├── dashboard/
│   │   ├── DashboardHeader.jsx
│   │   ├── StatsCard.jsx
│   │   ├── RecentActivity.jsx
│   │   └── UpcomingTasks.jsx
│   │
│   ├── forms/
│   │   ├── FormField.jsx
│   │   ├── FormInput.jsx
│   │   ├── FormSelect.jsx
│   │   └── FormTextArea.jsx
│   │
│   ├── layout/
│   │   ├── Header.jsx
│   │   ├── Sidebar.jsx
│   │   ├── Footer.jsx
│   │   └── Layout.jsx
│   │
│   └── ui/
│       ├── Accordion.jsx
│       ├── Alert.jsx
│       ├── Breadcrumb.jsx
│       ├── Dropdown.jsx
│       ├── Pagination.jsx
│       ├── Tabs.jsx
│       └── Tooltip.jsx
│
├── features/
│   ├── auth/
│   │   ├── authSlice.js
│   │   ├── components/
│   │   │   ├── LoginForm.jsx
│   │   │   └── RegisterForm.jsx
│   │   ├── hooks/
│   │   │   └── useAuth.js
│   │   └── utils/
│   │       └── authUtils.js
│   │
│   ├── contacts/
│   │   ├── contactSlice.js
│   │   ├── components/
│   │   │   ├── ContactList.jsx
│   │   │   ├── ContactForm.jsx
│   │   │   └── ContactDetail.jsx
│   │   └── hooks/
│   │       └── useContacts.js
│   │
│   ├── deals/
│   │   ├── dealSlice.js
│   │   ├── components/
│   │   │   ├── DealList.jsx
│   │   │   ├── DealForm.jsx
│   │   │   ├── DealDetail.jsx
│   │   │   └── PipelineView.jsx
│   │   └── hooks/
│   │       └── useDeals.js
│   │
│   ├── leads/
│   │   ├── leadSlice.js
│   │   ├── components/
│   │   │   ├── LeadList.jsx
│   │   │   ├── LeadForm.jsx
│   │   │   ├── LeadDetail.jsx
│   │   │   └── LeadListToolbar.jsx
│   │   └── hooks/
│   │       └── useLeads.js
│   │
│   ├── notifications/
│   │   ├── notificationSlice.js
│   │   ├── components/
│   │   │   ├── NotificationBell.jsx
│   │   │   └── NotificationList.jsx
│   │   └── hooks/
│   │       └── useNotifications.js
│   │
│   ├── tasks/
│   │   ├── taskSlice.js
│   │   ├── components/
│   │   │   ├── TaskList.jsx
│   │   │   ├── TaskForm.jsx
│   │   │   └── TaskCalendar.jsx
│   │   └── hooks/
│   │       └── useTasks.js
│   │
│   └── tickets/
│       ├── ticketSlice.js
│       ├── components/
│       │   ├── TicketList.jsx
│       │   ├── TicketForm.jsx
│       │   └── TicketDetail.jsx
│       └── hooks/
│           └── useTickets.js
│
├── hooks/
│   ├── auth/
│   │   └── useAuthRedirect.js
│   ├── data/
│   │   ├── useLocalStorage.js
│   │   ├── usePrevious.js
│   │   └── useApi.js
│   └── ui/
│       ├── useToggle.js
│       ├── useModal.js
│       └── useToast.js
│
├── lib/
│   ├── axios/
│   │   └── axiosInstance.js
│   └── chart/
│       └── chartConfig.js
│
├── pages/
│   ├── auth/
│   │   ├── LoginPage.jsx
│   │   └── RegisterPage.jsx
│   │
│   ├── contacts/
│   │   ├── ContactsPage.jsx
│   │   └── ContactsDetailPage.jsx
│   │
│   ├── dashboard/
│   │   └── DashboardPage.jsx
│   │
│   ├── deals/
│   │   ├── DealsPage.jsx
│   │   └── DealsDetailPage.jsx
│   │
│   ├── leads/
│   │   ├── LeadsPage.jsx
│   │   └── LeadsDetailPage.jsx
│   │
│   ├── settings/
│   │   ├── SettingsPage.jsx
│   │   └── ProfilePage.jsx
│   │
│   ├── tasks/
│   │   └── TasksPage.jsx
│   │
│   └── tickets/
│       └── TicketsPage.jsx
│
├── routes/
│   └── router.js
│
├── store/
│   ├── rootReducer.js
│   └── store.js
│
├── styles/
│   ├── globals.css
│   └── tailwind.css
│
├── types/
│   └── index.ts
│
├── utils/
│   ├── formatters.js
│   ├── helpers.js
│   ├── validators.js
│   └── constants.js
│
├── main.jsx
└── ENTERPRISE_FOLDER_STRUCTURE.md
```