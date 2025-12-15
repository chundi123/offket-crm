// User types
export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: 'ADMIN' | 'SALES' | 'SUPPORT';
  avatar?: string;
  createdAt: string;
  updatedAt: string;
}

export interface AuthState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  loading: boolean;
  error: string | null;
}

// Lead types
export interface Lead {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  company?: string;
  title?: string;
  source: 'WEBSITE' | 'REFERRAL' | 'EMAIL_CAMPAIGN' | 'SOCIAL_MEDIA' | 'EVENT' | 'PHONE_INBOUND' | 'PHONE_OUTBOUND';
  status: 'NEW' | 'CONTACTED' | 'QUALIFIED' | 'NEGOTIATION' | 'LOST' | 'CONVERTED';
  amountEstimate?: number;
  assignedTo?: User;
  createdBy: User;
  createdAt: string;
  updatedAt: string;
}

export interface LeadFormData {
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  company?: string;
  title?: string;
  source: string;
  status: string;
}

// Deal types
export interface Deal {
  id: number;
  title: string;
  amount: number;
  stage: 'PROSPECTING' | 'QUALIFICATION' | 'NEEDS_ANALYSIS' | 'VALUE_PROPOSITION' | 'PROPOSAL' | 'NEGOTIATION' | 'CLOSED_WON' | 'CLOSED_LOST';
  probability: number;
  closeDate?: string;
  owner: User;
  contact?: Contact;
  lead?: Lead;
  pipelineStage?: DealPipelineStage;
  createdBy: User;
  createdAt: string;
  updatedAt: string;
}

export interface DealPipelineStage {
  id: number;
  name: string;
  orderIndex: number;
  winProbability: number;
  isActive: boolean;
}

// Contact types
export interface Contact {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  company?: string;
  jobTitle?: string;
  address?: string;
  owner: User;
  createdAt: string;
  updatedAt: string;
}

// Task types
export interface Task {
  id: number;
  title: string;
  description?: string;
  dueDate?: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  assignee?: User;
  relatedEntity?: {
    type: 'LEAD' | 'DEAL' | 'CONTACT' | 'TICKET';
    id: number;
  };
  createdBy: User;
  createdAt: string;
  updatedAt: string;
}

// Ticket types
export interface Ticket {
  id: number;
  subject: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  assignee?: User;
  requester: User;
  relatedEntity?: {
    type: 'LEAD' | 'DEAL' | 'CONTACT';
    id: number;
  };
  createdAt: string;
  updatedAt: string;
}

// Notification types
export interface Notification {
  id: number;
  title: string;
  message: string;
  type: 'INFO' | 'SUCCESS' | 'WARNING' | 'ERROR';
  status: 'UNREAD' | 'READ' | 'ARCHIVED';
  reference?: {
    type: 'LEAD' | 'DEAL' | 'CONTACT' | 'TASK' | 'TICKET';
    id: number;
  };
  createdAt: string;
  readAt?: string;
}

// Pagination types
export interface Pagination {
  page: number;
  pageSize: number;
  total: number;
  totalPages: number;
}

export interface PaginatedResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
}