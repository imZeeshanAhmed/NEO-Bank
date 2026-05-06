import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Transaction, CreateTransactionRequest, PagedResponse } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private api = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getTransactions(accountId: number, page = 0, size = 20): Observable<PagedResponse<Transaction>> {
    const params = new HttpParams().set('page', page).set('size', size).set('sort', 'transactionDate,desc');
    return this.http.get<PagedResponse<Transaction>>(`${this.api}/accounts/${accountId}/transactions`, { params });
  }

  createTransaction(accountId: number, payload: CreateTransactionRequest): Observable<Transaction> {
    return this.http.post<Transaction>(`${this.api}/accounts/${accountId}/transactions`, payload);
  }
}
