import { Component, inject, output, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Button } from 'primeng/button';
import { Message } from 'primeng/message';
import { SelectButton } from 'primeng/selectbutton';
import { Dialog } from 'primeng/dialog';
import { FileUpload } from 'primeng/fileupload';
import { ImportService } from '../../service/ImportService';
import { YamlEditor } from '../yaml-editor/yaml-editor';

type ImportMode = 'file' | 'text';

@Component({
  selector: 'app-import-form',
  imports: [FormsModule, Button, Message, SelectButton, Dialog, FileUpload, YamlEditor],
  templateUrl: './import-form.html',
  styleUrl: './import-form.scss',
})
export class ImportForm {
  private importService = inject(ImportService);
  private fileUpload = viewChild<FileUpload>('fileUpload');
  imported = output<void>();

  protected mode: ImportMode = 'file';
  protected modes = [
    { label: 'File', value: 'file' },
    { label: 'Text', value: 'text' },
  ];
  protected file: File | null = null;
  protected yaml = '';
  protected loading = signal(false);
  protected success = signal('');
  protected helpVisible = false;

  protected selectFile(file: File | undefined) {
    this.file = file ?? null;
    this.success.set('');
  }

  protected clearSelectedFile() {
    this.file = null;
    this.success.set('');
  }

  protected canSubmit() {
    return !this.loading() && (this.mode === 'file' ? !!this.file : !!this.yaml.trim());
  }

  protected submit() {
    if (!this.canSubmit()) return;

    const file = this.mode === 'file'
      ? this.file!
      : new File([this.yaml], 'import.yaml', { type: 'application/yaml' });

    this.success.set('');
    this.loading.set(true);
    this.importService.importFile(file).subscribe({
      next: () => {
        this.loading.set(false);
        this.file = null;
        this.fileUpload()?.clear();
        this.yaml = '';
        this.success.set('Import completed successfully');
        this.imported.emit();
      },
      error: () => {
        this.loading.set(false);
        this.imported.emit();
      },
    });
  }
}
