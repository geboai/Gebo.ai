#!/usr/bin/env python3
"""
Writes the administration guides of docs/connection-guides and docs/single-sign-on-guides
(Word) as the Markdown texts the configuration architect reads through its
readAdminGuide... tools: src/main/resources/config-architect-oss-admin-guides.

Run it again whenever a guide changes, from anywhere:

    python3 config.architect.oss/src/main/scripts/admin-guides-to-markdown.py

It needs Python 3 only. What it keeps: every part, step, table, command, address and
menu path of a guide. What it leaves out, being of no use to who cannot see the pages:
the cover, the table of contents, the pictures and their captions.
"""
import re
import sys
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path

W = "{http://schemas.openxmlformats.org/wordprocessingml/2006/main}"
R = "{http://schemas.openxmlformats.org/officeDocument/2006/relationships}"
RELS = "{http://schemas.openxmlformats.org/package/2006/relationships}"

MODULE = Path(__file__).resolve().parents[3]
DOCS = MODULE.parent / "docs"
TARGET = MODULE / "src" / "main" / "resources" / "config-architect-oss-admin-guides"
# the folder of the guides, the folder of their texts, what a file name starts and ends with
SOURCES = [
    ("connection-guides", "connection", "GEBO-AI-", "-CONNECTION-GUIDE"),
    ("single-sign-on-guides", "single-sign-on", "GEBO-AI-SSO-", "-GUIDE"),
]
MONOSPACED = {"Consolas", "Courier New", "Courier"}
# the fill of the one-cell tables holding commands
COMMANDS_FILL = "F4F6F8"
HEADINGS = {"Heading1": "## ", "Heading2": "### ", "Heading3": "#### "}
SKIPPED_STYLES = ("TOC", "Caption")
ADDRESS_NOTE = ("The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local "
                "installation: use the address of this installation in its place.")


class Guide:
    def __init__(self, path):
        with zipfile.ZipFile(path) as archive:
            self.body = ET.fromstring(archive.read("word/document.xml")).find(W + "body")
            self.links = {}
            for relation in ET.fromstring(archive.read("word/_rels/document.xml.rels")).iter(RELS + "Relationship"):
                if relation.get("TargetMode") == "External":
                    self.links[relation.get("Id")] = relation.get("Target")
            self.ordered = self.ordered_lists(ET.fromstring(archive.read("word/numbering.xml")))
        self.counters = {}

    @staticmethod
    def ordered_lists(numbering):
        """The ids of the lists whose items are numbered."""
        formats = {}
        for abstract in numbering.iter(W + "abstractNum"):
            level = abstract.find(W + "lvl")
            fmt = level.find(W + "numFmt") if level is not None else None
            formats[abstract.get(W + "abstractNumId")] = fmt.get(W + "val") if fmt is not None else "bullet"
        ordered = set()
        for num in numbering.iter(W + "num"):
            if formats.get(num.find(W + "abstractNumId").get(W + "val")) != "bullet":
                ordered.add(num.get(W + "numId"))
        return ordered

    # --- text of a paragraph -------------------------------------------------------

    def pieces(self, paragraph):
        """The runs of a paragraph as (text, bold, italic, monospaced, address)."""
        found = []

        def run(element, address=None):
            properties = element.find(W + "rPr")
            fonts = properties.find(W + "rFonts") if properties is not None else None
            text = ""
            for child in element:
                if child.tag == W + "t":
                    text += child.text or ""
                elif child.tag in (W + "br", W + "cr"):
                    text += "\n"
                elif child.tag == W + "tab":
                    text += " "
            if text:
                found.append((text, flag(properties, "b"), flag(properties, "i"),
                              fonts is not None and fonts.get(W + "ascii") in MONOSPACED, address))

        for child in paragraph:
            if child.tag == W + "r":
                run(child)
            elif child.tag == W + "hyperlink":
                for inner in child.iter(W + "r"):
                    run(inner, self.links.get(child.get(R + "id")))
        return found

    def plain(self, paragraph):
        return "".join(piece[0] for piece in self.pieces(paragraph)).strip()

    def inline(self, paragraph, in_table=False):
        """A paragraph as Markdown, its runs of the same kind joined."""
        merged = []
        for text, bold, italic, mono, address in self.pieces(paragraph):
            if merged and merged[-1][1:] == (bold, italic, mono, address):
                merged[-1] = (merged[-1][0] + text, bold, italic, mono, address)
            else:
                merged.append((text, bold, italic, mono, address))
        out = ""
        for text, bold, italic, mono, address in merged:
            lead = text[:len(text) - len(text.lstrip())]
            trail = text[len(text.rstrip()):] if text.strip() else ""
            core = text.strip()
            if not core:
                out += text
                continue
            if in_table:
                core = core.replace("|", "\\|")
            if mono:
                core = "`" + core + "`"
            if bold:
                core = "**" + core + "**"
            elif italic:
                core = "*" + core + "*"
            if address and address.rstrip("/") != text.strip().rstrip("/"):
                core += " (" + address + ")"
            out += lead + core + trail
        return re.sub(r"[ \t]+", " ", out.replace("\n", " " if not in_table else "<br>")).strip()

    # --- blocks ------------------------------------------------------------------

    def paragraph(self, paragraph):
        properties = paragraph.find(W + "pPr")
        style = value(properties, "pStyle") or ""
        if style.startswith(SKIPPED_STYLES):
            return None
        text = self.inline(paragraph)
        if not text:
            return None
        if style in HEADINGS:
            return HEADINGS[style] + text.replace("**", "")
        numbering = properties.find(W + "numPr") if properties is not None else None
        if numbering is not None:
            list_id = value(numbering, "numId")
            indent = "  " * int(value(numbering, "ilvl") or 0)
            if list_id in self.ordered:
                self.counters[list_id] = self.counters.get(list_id, 0) + 1
                return indent + str(self.counters[list_id]) + ". " + text
            return indent + "- " + text
        return text

    def table(self, table):
        rows = [[cell for cell in row.findall(W + "tc")] for row in table.findall(W + "tr")]
        if not rows:
            return None
        if len(rows) == 1 and len(rows[0]) == 1:
            cell = rows[0][0]
            shade = cell.find(W + "tcPr/" + W + "shd")
            paragraphs = cell.findall(W + "p")
            if shade is not None and shade.get(W + "fill") == COMMANDS_FILL:
                # commands: a line each, as they are typed
                return "```\n" + "\n".join("".join(piece[0] for piece in self.pieces(p)) for p in paragraphs) + "\n```"
            # a note, a warning, a tip
            lines = [self.inline(p) for p in paragraphs]
            return "\n".join("> " + line for line in lines if line)
        width = max(len(row) for row in rows)
        lines = []
        for index, row in enumerate(rows):
            cells = ["<br>".join(filter(None, (self.inline(p, True) for p in cell.findall(W + "p")))) for cell in row]
            cells += [""] * (width - len(cells))
            if index == 0:
                cells = [cell.replace("**", "") for cell in cells]
            lines.append("| " + " | ".join(cells) + " |")
            if index == 0:
                lines.append("|" + " --- |" * width)
        return "\n".join(lines)

    def markdown(self, name):
        blocks = []
        cover = []
        started = False
        previous_list = False
        for element in self.body:
            if element.tag == W + "sdt":
                continue  # the table of contents
            if element.tag == W + "tbl":
                block = self.table(element) if started else None
                is_list = False
            elif element.tag == W + "p":
                if not started:
                    if value(element.find(W + "pPr"), "pStyle") == "Heading1":
                        started = True
                    else:
                        text = self.plain(element)
                        if text:
                            cover.append(text)
                        continue
                block = self.paragraph(element)
                is_list = block is not None and re.match(r"\s*(\d+\.|-) ", block) is not None
            else:
                continue
            if block is None:
                continue
            # the items of a list stay together
            if is_list and previous_list:
                blocks[-1] += "\n" + block
            else:
                blocks.append(block)
            previous_list = is_list
        if len(cover) < 3 or not blocks:
            raise ValueError(name + ": the cover or the first part was not found")
        # the cover: the product, the title of the guide, what it is for
        head = ["# Gebo.ai: " + cover[1], cover[2], ADDRESS_NOTE]
        text = "\n\n".join(head + blocks)
        # the pointers to the files of the repository say nothing to who reads here
        text = "\n".join(line for line in text.split("\n") if not line.startswith("Gebo.ai documentation in the repository:"))
        return re.sub(r"\n{3,}", "\n\n", text).strip() + "\n"


def flag(properties, name):
    element = properties.find(W + name) if properties is not None else None
    return element is not None and element.get(W + "val") not in ("0", "false")


def value(properties, name):
    element = properties.find(W + name) if properties is not None else None
    return element.get(W + "val") if element is not None else None


def main():
    written = 0
    for folder, target, prefix, suffix in SOURCES:
        (TARGET / target).mkdir(parents=True, exist_ok=True)
        for old in (TARGET / target).glob("*.md"):
            old.unlink()
        for path in sorted((DOCS / folder).glob("*.docx")):
            if not (path.stem.startswith(prefix) and path.stem.endswith(suffix)):
                raise ValueError("Unexpected guide name: " + path.name)
            slug = path.stem[len(prefix):len(path.stem) - len(suffix)].lower()
            text = Guide(path).markdown(path.name)
            (TARGET / target / (slug + ".md")).write_text(text, encoding="utf-8")
            print(f"{target}/{slug}.md  {len(text)} chars")
            written += 1
    print(written, "guides written to", TARGET)
    return 0


if __name__ == "__main__":
    sys.exit(main())
