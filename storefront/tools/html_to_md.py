#!/usr/bin/env python3
"""Minimal HTML -> Markdown converter for the CurseForge description.

Only handles the tags used in publishing/curseforge/description.html.
"""
import html
import os
import re
import sys
from html.parser import HTMLParser

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.normpath(os.path.join(HERE, "..", "publishing", "curseforge", "description.html"))
DST = os.path.normpath(os.path.join(HERE, "..", "publishing", "curseforge", "description.md"))


class Node:
    def __init__(self, tag=None, text=None, attrs=None):
        self.tag = tag
        self.text = text
        self.attrs = dict(attrs or [])
        self.children = []


VOID = {"br", "hr", "img"}


class Parser(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.root = Node("root")
        self.stack = [self.root]

    def handle_starttag(self, tag, attrs):
        node = Node(tag, attrs=attrs)
        self.stack[-1].children.append(node)
        if tag not in VOID:
            self.stack.append(node)

    def handle_startendtag(self, tag, attrs):
        self.stack[-1].children.append(Node(tag, attrs=attrs))

    def handle_endtag(self, tag):
        for i in range(len(self.stack) - 1, 0, -1):
            if self.stack[i].tag == tag:
                del self.stack[i:]
                break

    def handle_data(self, data):
        self.stack[-1].children.append(Node(text=data))


def esc(text):
    # Escape markdown-significant characters in bare text (keep it readable).
    return text.replace("\\", "\\\\").replace("*", "\\*").replace("_", "\\_").replace("|", "\\|")


def inline(node):
    out = []
    for ch in node.children:
        if ch.text is not None:
            out.append(esc(ch.text))
        elif ch.tag in ("strong", "b"):
            out.append("**" + inline(ch).strip() + "**")
        elif ch.tag in ("em", "i"):
            out.append("*" + inline(ch).strip() + "*")
        elif ch.tag == "code":
            out.append("`" + text_of(ch).strip() + "`")
        elif ch.tag == "a":
            label = inline(ch).strip() or ch.attrs.get("href", "")
            out.append("[%s](%s)" % (label, ch.attrs.get("href", "")))
        elif ch.tag == "br":
            out.append("  \n")
        else:
            out.append(inline(ch))
    return "".join(out)


def iter_descendants(node, tag):
    for ch in node.children:
        if ch.tag == tag:
            yield ch
        elif ch.tag:
            yield from iter_descendants(ch, tag)


def text_of(node):
    if node.text is not None:
        return node.text
    return "".join(text_of(c) for c in node.children)


def blocks(node, depth=0):
    out = []
    for ch in node.children:
        if ch.text is not None:
            if ch.text.strip():
                out.append(inline(ch).strip())
            continue
        t = ch.tag
        if t in ("h1", "h2", "h3", "h4"):
            lvl = int(t[1])
            out.append("#" * lvl + " " + inline(ch).strip())
        elif t == "p":
            out.append(inline(ch).strip())
        elif t == "hr":
            out.append("---")
        elif t in ("ul", "ol"):
            lines = []
            n = 0
            for li in ch.children:
                if li.tag != "li":
                    continue
                n += 1
                bullet = "- " if t == "ul" else "%d. " % n
                body = inline(li).strip()
                body = re.sub(r"\s*\n\s*", "\n  ", body)
                lines.append(bullet + body)
            out.append("\n".join(lines))
        elif t == "pre":
            code = text_of(ch)
            out.append("```\n" + code.rstrip() + "\n```")
        elif t == "table":
            rows = []
            for tr in iter_descendants(ch, "tr"):
                cells = [inline(td).strip().replace("\n", " ") for td in tr.children if td.tag in ("th", "td")]
                rows.append(cells)
            if rows:
                md = ["| " + " | ".join(rows[0]) + " |",
                      "|" + "|".join([" --- "] * len(rows[0])) + "|"]
                for r in rows[1:]:
                    while len(r) < len(rows[0]):
                        r.append("")
                    md.append("| " + " | ".join(r) + " |")
                out.append("\n".join(md))
        elif t == "div":
            out.append(blocks(ch))
        else:
            out.append(inline(ch).strip())
    return "\n\n".join(x for x in out if x)


def main():
    with open(SRC, "r", encoding="utf-8") as f:
        raw = f.read()
    p = Parser()
    p.feed(raw)
    md = blocks(p.root)
    md = re.sub(r"\n{3,}", "\n\n", md).strip() + "\n"
    with open(DST, "w", encoding="utf-8", newline="\n") as f:
        f.write(md)
    print("written", DST, len(md), "chars")


if __name__ == "__main__":
    main()
