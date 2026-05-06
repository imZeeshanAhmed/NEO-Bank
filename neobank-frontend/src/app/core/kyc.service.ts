import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { KycRequest, KycResponse } from '../models/kyc.model';

@Injectable({ providedIn: 'root' })
export class KycService {
  private api = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getKycStatus(): Observable<KycResponse> {
    return this.http.get<KycResponse>(`${this.api}/kyc`);
  }

  submitKyc(payload: KycRequest): Observable<KycResponse> {
    return this.http.post<KycResponse>(`${this.api}/kyc`, payload);
  }
}
