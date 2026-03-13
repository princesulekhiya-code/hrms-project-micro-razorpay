import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PaymentService } from '../../../core/services/payment.service';
import { Plan, Organization } from '../../../core/models/payment.model';
import { environment } from '../../../../environments/environment';

declare var Razorpay: any;

@Component({
  selector: 'app-subscription-plans',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './subscription-plans.component.html',
  styleUrls: ['./subscription-plans.scss']
})
export class SubscriptionPlansComponent implements OnInit {
  plans: Plan[] = [];
  currentOrg: Organization | null = null;
  loading = false;
  error = '';

  constructor(
    private paymentService: PaymentService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadPlans();
    // Simulate getting the current organization
    // In a real flow, this comes from the auth context
    this.currentOrg = { id: 1, name: 'Acme Corp', email: 'acme@test.com', phone: '9999999999' };
  }

  loadPlans(): void {
    this.loading = true;
    this.paymentService.getPlans().subscribe({
      next: (data: Plan[]) => {
        this.plans = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err: any) => {
        this.error = 'Failed to load plans.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  subscribe(plan: Plan): void {
    if (!this.currentOrg?.id) {
      alert('Organization context missing.');
      return;
    }

    this.paymentService.createOrder(this.currentOrg.id, plan.id).subscribe({
      next: (orderData: any) => {
        this.openRazorpay(orderData, plan.id);
      },
      error: (err: any) => {
        alert('Failed to initiate payment.');
      }
    });
  }

  openRazorpay(orderData: any, planId: number): void {
    const options = {
      key: orderData.keyId,
      amount: orderData.amount * 100, // Amount is in currency subunits. 
      currency: orderData.currency,
      name: orderData.orgName,
      description: `Subscription for ${orderData.planName}`,
      order_id: orderData.orderId,
      handler: (response: any) => {
        // Add plan_id to the response payload to verify it
        response.plan_id = planId.toString();
        this.verifyPayment(response);
      },
      prefill: {
        name: this.currentOrg?.name,
        email: this.currentOrg?.email,
        contact: this.currentOrg?.phone
      },
      theme: {
        color: '#3f51b5'
      }
    };

    const rzp = new Razorpay(options);
    rzp.open();
  }

  verifyPayment(response: any): void {
    this.paymentService.verifyPayment(response).subscribe({
      next: (res: any) => {
        alert('Payment successful! Subscription active.');
        // Navigate or update UI
      },
      error: (err: any) => {
        alert('Payment verification failed.');
      }
    });
  }
}
