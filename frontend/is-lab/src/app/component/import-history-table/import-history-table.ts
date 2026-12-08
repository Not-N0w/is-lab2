import { Component, inject, OnInit, signal } from '@angular/core';
import { TableModule } from 'primeng/table';
import { Tag } from 'primeng/tag';
import { ImportItemDto, ImportService } from '../../service/ImportService';

@Component({
  selector: 'app-import-history-table',
  imports: [TableModule, Tag],
  templateUrl: './import-history-table.html',
  styleUrl: '../table.scss',
})
export class ImportHistoryTable implements OnInit {
  private importService = inject(ImportService);
  protected history = signal<ImportItemDto[]>([]);

  ngOnInit() {
    this.reload();
  }

  reload() {
    this.importService.getHistory().subscribe((items) => this.history.set(items));
  }

  protected statusTagSeverity(status: ImportItemDto['status']): 'success' | 'danger' {
    return status === 'SUCCESS' ? 'success' : 'danger';
  }
}
