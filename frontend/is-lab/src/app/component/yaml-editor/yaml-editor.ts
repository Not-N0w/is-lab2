import { AfterViewInit, Component, ElementRef, OnDestroy, effect, model, viewChild } from '@angular/core';
import { HighlightStyle, syntaxHighlighting } from '@codemirror/language';
import { Decoration, DecorationSet, EditorView, ViewPlugin } from '@codemirror/view';
import { tags } from '@lezer/highlight';
import { basicSetup } from 'codemirror';
import { yaml } from '@codemirror/lang-yaml';

const yamlColors = HighlightStyle.define([
  { tag: tags.definition(tags.propertyName), color: '#7aa2f7' },
  { tag: tags.string, color: '#9ece6a' },
  { tag: tags.content, color: '#c0caf5' },
  { tag: tags.separator, color: '#f7768e' },
  { tag: tags.meta, color: '#f7768e' },
  { tag: tags.lineComment, color: '#7a7f9a', fontStyle: 'italic' },
]);

const scalarColors = ViewPlugin.fromClass(
  class {
    decorations: DecorationSet;

    constructor(view: EditorView) {
      this.decorations = yamlDecorations(view);
    }

    update(update: { view: EditorView; docChanged: boolean; viewportChanged: boolean }) {
      if (update.docChanged || update.viewportChanged) this.decorations = yamlDecorations(update.view);
    }
  },
  { decorations: (plugin) => plugin.decorations },
);

function yamlDecorations(view: EditorView): DecorationSet {
  const ranges: { from: number; to: number; value: Decoration }[] = [];
  const section = Decoration.mark({ class: 'cm-yaml-section' });
  const number = Decoration.mark({ class: 'cm-yaml-number' });
  const enumValue = Decoration.mark({ class: 'cm-yaml-enum' });

  for (const range of view.visibleRanges) {
    let line = view.state.doc.lineAt(range.from);
    while (line.from <= range.to) {
      const key = /^([A-Za-z][\w-]*):/.exec(line.text);
      if (key) ranges.push(section.range(line.from, line.from + key[1].length));

      const numeric = /:\s*(-?(?:\d+\.?\d*|\.\d+))\s*(?:#.*)?$/.exec(line.text);
      const constant = /:\s*([A-Z][A-Z0-9_]*)\s*(?:#.*)?$/.exec(line.text);
      const value = numeric ?? constant;
      if (value) {
        const from = line.from + value.index! + value[0].indexOf(value[1]);
        ranges.push((numeric ? number : enumValue).range(from, from + value[1].length));
      }

      if (line.to >= view.state.doc.length) break;
      line = view.state.doc.lineAt(line.to + 1);
    }
  }

  return Decoration.set(ranges, true);
}

@Component({
  selector: 'app-yaml-editor',
  template: '<div class="editor-shell"><div #host></div></div>',
  styles: [`
    :host { display: block; }
    .editor-shell { overflow: hidden; border: 1px solid #2f2f3a; border-radius: 14px; background: #14141b; }
  `],
})
export class YamlEditor implements AfterViewInit, OnDestroy {
  value = model('');
  private host = viewChild.required<ElementRef<HTMLDivElement>>('host');
  private editor?: EditorView;

  constructor() {
    effect(() => {
      const value = this.value();
      const editor = this.editor;
      if (editor && editor.state.doc.toString() !== value) {
        editor.dispatch({ changes: { from: 0, to: editor.state.doc.length, insert: value } });
      }
    });
  }

  ngAfterViewInit() {
    this.editor = new EditorView({
      parent: this.host().nativeElement,
      doc: this.value(),
      extensions: [
        basicSetup,
        yaml(),
        syntaxHighlighting(yamlColors),
        scalarColors,
        EditorView.lineWrapping,
        EditorView.updateListener.of(({ state, docChanged }) => {
          if (docChanged) this.value.set(state.doc.toString());
        }),
        EditorView.theme(
          {
            '&': {
              height: '24rem',
              color: '#c0caf5',
              backgroundColor: 'var(--p-surface-950)',
              fontFamily: "'JetBrains Mono', 'Fira Code', Consolas, monospace",
              fontSize: '0.9rem',
              lineHeight: '1.6',
            },
            '.cm-scroller': { overflow: 'auto' },
            '.cm-content': { padding: '12px 0' },
            '.cm-gutters': {
              color: '#7a7f9a',
              backgroundColor: 'var(--p-surface-900)',
              borderRight: '1px solid #2f2f3a',
            },
            '.cm-activeLineGutter': { color: '#c0caf5', backgroundColor: 'var(--p-surface-800)' },
            '.cm-activeLine': { backgroundColor: '#1b1b24' },
            '.cm-yaml-section': { color: '#e0af68', fontWeight: '700' },
            '.cm-yaml-number': { color: '#ff9e64' },
            '.cm-yaml-enum': { color: '#bb9af7', fontWeight: '600' },
            '.cm-cursor': { borderLeftColor: '#f7768e' },
            '&.cm-focused': { outline: 'none' },
            '&.cm-focused .cm-selectionBackground, .cm-selectionBackground': {
              backgroundColor: 'var(--p-surface-800)',
            },
          },
          { dark: true },
        ),
      ],
    });
  }

  ngOnDestroy() {
    this.editor?.destroy();
  }
}
