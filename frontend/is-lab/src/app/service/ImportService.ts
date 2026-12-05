import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../environment';

export interface ImportItemDto {
  id: number;
  status: 'SUCCESS' | 'FAILED';
  objectsCount: number | null;
  username: string;
}

@Injectable({ providedIn: 'root' })
export class ImportService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/import`;

  importFile(file: File) {
    const data = new FormData();
    data.append('file', file);
    return this.http.post(this.url, data, { responseType: 'text' });
  }

  getHistory() {
    return this.http.get<ImportItemDto[]>(`${this.url}/history`);
  }
}
