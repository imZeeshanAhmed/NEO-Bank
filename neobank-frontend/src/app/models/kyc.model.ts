export interface KycRequest {
  documentType: string;
  documentNumber: string;
  fullName: string;
}

export interface KycResponse {
  kycStatus: 'NOT_SUBMITTED' | 'PENDING' | 'VERIFIED' | 'REJECTED';
  documentType: string;
  documentNumber: string;
  fullName: string;
  submittedAt: string;
  verifiedAt: string;
}
