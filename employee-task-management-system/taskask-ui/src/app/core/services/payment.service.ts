import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Organization, Plan, Subscription, Payment } from '../models/payment.model';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private readonly baseUrl = `${environment.apiUrl}/payments`;

  constructor(private http: HttpClient) {}

  registerOrganization(org: Organization): Observable<Organization> {
    return this.http.post<Organization>(`${this.baseUrl}/organizations`, org);
  }

  getOrganization(id: number): Observable<Organization> {
    return this.http.get<Organization>(`${this.baseUrl}/organizations/${id}`);
  }

  getPlans(): Observable<Plan[]> {
    return this.http.get<Plan[]>(`${this.baseUrl}/plans`);
  }

  createOrder(orgId: number, planId: number): Observable<any> {
    let params = new HttpParams().set('orgId', orgId.toString()).set('planId', planId.toString());
    return this.http.post<any>(`${this.baseUrl}/orders`, {}, { params });
  }

  verifyPayment(paymentData: any): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/verify`, paymentData);
  }

  getSubscription(orgId: number): Observable<Subscription> {
    return this.http.get<Subscription>(`${this.baseUrl}/subscriptions/${orgId}`);
  }

  getHistory(orgId: number): Observable<Payment[]> {
    return this.http.get<Payment[]>(`${this.baseUrl}/history/${orgId}`);
  }
}
