#!/usr/bin/env python3
"""Minimal Markdown -> HTML converter for the CurseForge description.

Source: publishing/curseforge/description.md
Target: publishing/curseforge/description.html

Supports the subset used by the addon descriptions: headings, paragraphs,
fenced code blocks, blockquotes, horizontal rules, tables, ul/ol lists,
<details>/<summary> and inline code / bold / links.
"""
import html
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
PUB = os.path.normpath(os.path.join(HERE, "..", "publishing", "curseforge"))
SRC = os.path.join(PUB, "description.md")
DST = os.path.join(PUB, "description.html")


def inline(text):
    parts = text.split("`")
    out = []
    for i, part in enumerate(parts):
        if i % 2 == 1:
            out.append("<code>" + html.escape(part, quote=False) + "</code>")
            continue
        chunk = html.escape(part, quote=False)
        chunk = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", chunk)
        chunk = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r'<a href="\2">\1</a>', chunk)
        out.append(chunk)
    return "".join(out)


def is_sep(line):
    s = line.strip()
    return bool(s) and set(s.replace("|", "").replace(":", "").replace("-", "").replace(" ", "")) == set()


def convert(md):
    lines = md.splitlines()
    out = []
    i = 0
    n = len(lines)
    while i < n:
        line = lines[i]
        s = line.strip()
        if not s:
            i += 1
            continue
        if s.startswith("```"):
            code = []
            i += 1
            while i < n and not lines[i].strip().startswith("```"):
                code.append(lines[i])
                i += 1
            i += 1
            out.append("<pre><code>" + html.escape("\n".join(code), quote=False) + "</code></pre>")
            continue
        m = re.match(r"^(#{1,4})\s+(.*)$", s)
        if m:
            lvl = len(m.group(1))
            out.append("<h%d>%s</h%d>" % (lvl, inline(m.group(2).strip()), lvl))
            i += 1
            continue
        if s == "---":
            out.append("<hr>")
            i += 1
            continue
        if s.startswith("<details") or s.startswith("</details") or s.startswith("<summary"):
            out.append(s)
            i += 1
            continue
        if s.startswith(">"):
            quote = []
            while i < n and lines[i].strip().startswith(">"):
                quote.append(lines[i].strip()[1:].strip())
                i += 1
            out.append("<blockquote><p>%s</p></blockquote>" % inline(" ".join(quote)))
            continue
        if s.startswith("|") and i + 1 < n and is_sep(lines[i + 1]):
            def cells(row):
                row = row.strip()
                if row.startswith("|"):
                    row = row[1:]
                if row.endswith("|"):
                    row = row[:-1]
                return [c.strip() for c in row.split("|")]

            header = cells(lines[i])
            i += 2
            body = []
            while i < n and lines[i].strip().startswith("|"):
                body.append(cells(lines[i]))
                i += 1
            t = ["<table>", "<thead><tr>" + "".join("<th>%s</th>" % inline(c) for c in header) + "</tr></thead>", "<tbody>"]
            for row in body:
                row = row + [""] * (len(header) - len(row))
                t.append("<tr>" + "".join("<td>%s</td>" % inline(c) for c in row) + "</tr>")
            t.append("</tbody></table>")
            out.append("\n".join(t))
            continue
        m = re.match(r"^[-*]\s+(.*)$", s)
        m_ol = re.match(r"^\d+\.\s+(.*)$", s)
        if m or m_ol:
            ordered = bool(m_ol)
            items = []
            while i < n:
                cur = lines[i].strip()
                mm = re.match(r"^\d+\.\s+(.*)$" if ordered else r"^[-*]\s+(.*)$", cur)
                if not mm:
                    break
                items.append("<li>%s</li>" % inline(mm.group(1)))
                i += 1
            tag = "ol" if ordered else "ul"
            out.append("<%s>\n%s\n</%s>" % (tag, "\n".join(items), tag))
            continue
        para = [s]
        i += 1
        while i < n:
            nxt = lines[i].strip()
            if not nxt or nxt.startswith(("#", "```", ">", "|", "- ", "<details", "</details", "<summary", "---")):
                break
            if re.match(r"^\d+\.\s+", nxt):
                break
            para.append(nxt)
            i += 1
        out.append("<p>%s</p>" % inline(" ".join(para)))
    return "\n".join(out) + "\n"


def main():
    with open(SRC, "r", encoding="utf-8") as f:
        md = f.read()
    result = convert(md)
    with open(DST, "w", encoding="utf-8", newline="\n") as f:
        f.write(result)
    print("written", DST, len(result), "chars")


if __name__ == "__main__":
    main()
