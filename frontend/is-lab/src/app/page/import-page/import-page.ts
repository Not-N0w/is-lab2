import { Component } from '@angular/core';
import { ImportForm } from '../../component/import-form/import-form';
import { ImportHistoryTable } from '../../component/import-history-table/import-history-table';

@Component({
  selector: 'app-import-page',
  imports: [ImportForm, ImportHistoryTable],
  templateUrl: './import-page.html',
  styleUrl: './import-page.scss',
})
export class ImportPage {}
