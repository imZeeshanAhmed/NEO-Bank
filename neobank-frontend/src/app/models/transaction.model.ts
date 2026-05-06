export interface Transaction {
  id: number;
  type: 'DEBIT' | 'CREDIT';
  amount: number;
  description: string;
  transactionDate: string;
  balanceAfter: number;
}

export interface CreateTransactionRequest {
  type: 'DEBIT' | 'CREDIT';
  amount: number;
  description: string;
}

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
