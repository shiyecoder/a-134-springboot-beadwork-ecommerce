import os, sys, win32com.client

base_dir = os.path.dirname(os.path.abspath(__file__))
doc_file = os.path.join(base_dir, "开题报告.doc")
print(f"Reading: {doc_file}")
print(f"Exists: {os.path.exists(doc_file)}")

word = None
try:
    word = win32com.client.Dispatch("Word.Application")
    word.Visible = False
    word.DisplayAlerts = False
    doc = word.Documents.Open(os.path.abspath(doc_file))
    content = doc.Content.Text
    
    table_content = []
    for i in range(1, doc.Tables.Count + 1):
        table = doc.Tables(i)
        for j in range(1, table.Rows.Count + 1):
            row_data = []
            for k in range(1, table.Columns.Count + 1):
                try:
                    cell_text = table.Cell(j, k).Range.Text.strip().replace('\r\x07', '')
                    row_data.append(cell_text)
                except:
                    row_data.append('')
            table_content.append(' | '.join(row_data))
        table_content.append('---')
    
    doc.Close(False)
    
    output = content + '\n\n=== 表格内容 ===\n' + '\n'.join(table_content)
    output_file = os.path.join(base_dir, "开题报告内容.txt")
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write(output)
    print(f"Done! Saved to {output_file}")
except Exception as e:
    print(f"Error: {e}")
    import traceback
    traceback.print_exc()
finally:
    if word:
        try:
            word.Quit()
        except:
            pass