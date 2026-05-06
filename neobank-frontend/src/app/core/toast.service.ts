import { Injectable, signal } from '@angular/core';

export type ToastType = 'success' | 'error' | 'warning' | 'info';

export interface Toast {
  id: number;
  type: ToastType;
  message: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toasts = signal<Toast[]>([]);
  private nextId = 0;

  show(message: string, type: ToastType = 'info', duration = 4500) {
    const id = ++this.nextId;
    this.toasts.update(list => [...list, { id, type, message }]);
    setTimeout(() => this.remove(id), duration);
  }

  success(msg: string, dur = 4000) { this.show(msg, 'success', dur); }
  error(msg: string, dur = 6000)   { this.show(msg, 'error', dur); }
  warning(msg: string, dur = 5000) { this.show(msg, 'warning', dur); }
  info(msg: string, dur = 4500)    { this.show(msg, 'info', dur); }

  remove(id: number) {
    this.toasts.update(list => list.filter(t => t.id !== id));
  }
}
