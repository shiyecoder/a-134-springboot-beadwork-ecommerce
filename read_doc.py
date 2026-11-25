# -*- coding: utf-8 -*-
"""
读取开题报告(.doc)，将内容输出到文本文件
"""
import os
import sys

def read_doc_with_win32(file_path):
    """使用win32com读取.doc文件"""
    import win32com.client
    word = win32com.client.Dispatch("Word.Application")
    word.Visible = False
    try:
        doc = word.Documents.Open(os.path.abspath(file_path))
        content = doc.Content.Text
        # 读取表格
        table_content = []
        for table in doc.Tables:
            for row in table.Rows:
                row_data = []
                for cell in row.Cells:
                    row_data.append(cell.Range.Text.strip().replace('\r\x07', ''))
                table_content.append(' | '.join(row_data))
        doc.Close()
        return content + '\n\n=== 表格内容 ===\n' + '\n'.join(table_content)
    finally:
        word.Quit()

def main():
    base_dir = os.path.dirname(os.path.abspath(__file__))
    doc_file = os.path.join(base_dir, "开题报告.doc")
    output = []

    if os.path.exists(doc_file):
        print(f"正在读取: {doc_file}")
        try:
            content = read_doc_with_win32(doc_file)
            output.append("=" * 80)
            output.append("【开题报告】")
            output.append("=" * 80)
            output.append(content)
        except Exception as e:
            print(f"读取.doc文件失败: {e}")
            try:
                import textract
                text = textract.process(doc_file).decode('utf-8')
                output.append("=" * 80)
                output.append("【开题报告】")
                output.append("=" * 80)
                output.append(text)
            except:
                print("textract也失败了，跳过此文件")
    else:
        print(f"文件不存在: {doc_file}")

    output_file = os.path.join(base_dir, "开题报告内容.txt")
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write('\n'.join(output))
    print(f"\n内容已保存到: {output_file}")

if __name__ == '__main__':
    main()