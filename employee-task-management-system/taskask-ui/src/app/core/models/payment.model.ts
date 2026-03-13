export interface Organization {
  id?: number;
  name: string;
  email: string;
  phone: string;
  address?: string;
  gstin?: string;
}

export interface Plan {
  id: number;
  name: string;
  description: string;
  price: number;
  durationMonths: number;
  maxEmployees: number;
  features: string;
}

export interface Subscription {
  id: number;
  organization: Organization;
  plan: Plan;
  startDate: string;
  endDate: string;
  status: string;
  autoRenew: boolean;
}

export interface Payment {
  id: number;
  organization: Organization;
  subscription?: Subscription;
  razorpayOrderId?: string;
  razorpayPaymentId?: string;
  amount: number;
  currency: string;
  status: string;
  createdAt: string;
}
