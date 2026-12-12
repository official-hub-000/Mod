#!/usr/bin/env python3
"""Build the offline Bengali guide and source kit for the Pocket UI patches.

Inputs : README-bn.md, Pocket.kt, pocket.yml (this directory)
Outputs: reports/Pocket-UI-kit-bn.zip, reports/Pocket-UI-guide-bn.html

The page is a single file: no network requests, no external fonts. The kit ZIP is
embedded as base64 and downloaded through a Blob so the strict CSP stays intact.
"""
from __future__ import annotations

import base64
import hashlib
import html
import io
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC = Path(__file__).resolve().parent
REPORTS = ROOT / "reports"
GUIDE_MD = SRC / "README-bn.md"
ZIP_OUT = REPORTS / "Pocket-UI-kit-bn.zip"
HTML_OUT = REPORTS / "Pocket-UI-guide-bn.html"
FONT_SOURCE = REPORTS / "MorpheApp-patching-bn.html"


def build_zip() -> bytes:
    files = {
        "Pocket.kt": (SRC / "Pocket.kt").read_bytes(),
        ".github/workflows/pocket.yml": (SRC / "pocket.yml").read_bytes(),
        "README-bn.md": GUIDE_MD.read_bytes(),
    }
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", zipfile.ZIP_DEFLATED) as archive:
        for name, data in files.items():
            info = zipfile.ZipInfo(name, date_time=(2026, 12, 12, 0, 0, 0))
            info.external_attr = 0o644 << 16
            info.compress_type = zipfile.ZIP_DEFLATED
            archive.writestr(info, data)
    data = buffer.getvalue()
    ZIP_OUT.parent.mkdir(parents=True, exist_ok=True)
    ZIP_OUT.write_bytes(data)
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        assert archive.namelist() == list(files)
        for name, blob in files.items():
            assert archive.read(name) == blob, name
    return data


def fonts() -> str:
    """Reuse the two sans Bengali faces embedded in the earlier guide."""
    css = FONT_SOURCE.read_text(encoding="utf-8")
    faces = re.findall(r"@font-face\s*\{[^}]*\}", css)
    sans = [f for f in faces if "Noto Sans Bengali Variable" in f]
    assert len(sans) == 2, len(sans)
    assert all("data:font/woff2;base64," in f for f in sans)
    return "\n".join(sans)


def inline(text: str) -> str:
    out = html.escape(text, quote=False)
    out = re.sub(r"`([^`]+)`", lambda m: "<code>" + m.group(1) + "</code>", out)
    out = re.sub(r"\*\*([^*]+)\*\*", lambda m: "<strong>" + m.group(1) + "</strong>", out)
    out = re.sub(
        r"\[([^\]]+)\]\((https?://[^)\s]+)\)",
        lambda m: '<a href="' + m.group(2) + '" rel="noreferrer">' + m.group(1) + "</a>",
        out,
    )
    return out


def convert(markdown: str) -> tuple[str, list[tuple[str, str]], str]:
    lines = markdown.splitlines()
    title = ""
    out: list[str] = []
    toc: list[tuple[str, str]] = []
    index = 0
    section = 0
    while index < len(lines):
        line = lines[index]
        if not line.strip():
            index += 1
            continue
        fence = re.match(r"^```(\w*)$", line)
        if fence:
            index += 1
            body: list[str] = []
            while index < len(lines) and not lines[index].startswith("```"):
                body.append(lines[index])
                index += 1
            assert index < len(lines), "unclosed code fence"
            index += 1
            code = "\n".join(body)
            out.append(
                '<div class="code"><button class="copy" type="button" aria-label="কোড কপি">কপি</button>'
                "<pre><code>" + html.escape(code, quote=False) + "</code></pre></div>"
            )
            continue
        heading = re.match(r"^(#{1,3})\s+(.*)$", line)
        if heading:
            level = len(heading.group(1))
            text = heading.group(2).strip()
            if level == 1:
                assert not title, "only one H1 is supported"
                title = inline(text)
            elif level == 2:
                section += 1
                anchor = f"sec-{section}"
                plain = re.sub(r"[`*]", "", text)
                toc.append((anchor, plain))
                out.append(f'<h2 id="{anchor}">{inline(text)}</h2>')
            else:
                out.append("<h3>" + inline(text) + "</h3>")
            index += 1
            continue
        if line.startswith("|"):
            rows: list[list[str]] = []
            while index < len(lines) and lines[index].startswith("|"):
                cells = [c.strip() for c in lines[index].strip().strip("|").split("|")]
                rows.append(cells)
                index += 1
            assert len(rows) >= 2 and all(set(c) <= set("-: ") for c in rows[1]), rows[:2]
            head, body = rows[0], rows[2:]
            table = ['<div class="tablewrap"><table><thead><tr>']
            table += ["<th>" + inline(c) + "</th>" for c in head]
            table.append("</tr></thead><tbody>")
            for row in body:
                assert len(row) == len(head), row
                table.append("<tr>" + "".join("<td>" + inline(c) + "</td>" for c in row) + "</tr>")
            table.append("</tbody></table></div>")
            out.append("".join(table))
            continue
        if line.startswith("> "):
            body = []
            while index < len(lines) and lines[index].startswith("> "):
                body.append(lines[index][2:].strip())
                index += 1
            out.append("<blockquote><p>" + inline(" ".join(body)) + "</p></blockquote>")
            continue
        if re.match(r"^\d+\.\s", line) or line.startswith("- "):
            ordered = bool(re.match(r"^\d+\.\s", line))
            items: list[tuple[str, list[str]]] = []
            while index < len(lines):
                item = re.match(r"^(?:\d+\.|-)\s+(.*)$", lines[index])
                if not item:
                    break
                continuation: list[str] = []
                index += 1
                while index < len(lines) and re.match(r"^\s{2,}\S", lines[index]):
                    continuation.append(lines[index].strip())
                    index += 1
                items.append((item.group(1), continuation))
            tag = "ol" if ordered else "ul"
            out.append(f"<{tag}>")
            for text, extra in items:
                out.append("<li>" + inline(text))
                nested = [e for e in extra if e.startswith("- ")]
                rest = [e for e in extra if not e.startswith("- ")]
                for chunk in rest:
                    out.append("<p>" + inline(chunk) + "</p>")
                if nested:
                    out.append("<ul>")
                    out.extend("<li>" + inline(n[2:]) + "</li>" for n in nested)
                    out.append("</ul>")
                out.append("</li>")
            out.append(f"</{tag}>")
            continue
        paragraph: list[str] = []
        while index < len(lines) and lines[index].strip() and not re.match(
            r"^(#{1,3}\s|```|\||> |\d+\.\s|- )", lines[index]
        ):
            paragraph.append(lines[index].strip())
            index += 1
        out.append("<p>" + inline(" ".join(paragraph)) + "</p>")
    assert title, "the guide needs a title"
    return "\n".join(out), toc, title


STYLE = """
:root{--bg:#f6f7f5;--panel:#fff;--ink:#1b2521;--muted:#5a6b63;--line:#d9e2dc;--brand:#0f6b52;--brand-soft:#e4f3ec;--warn:#8a4b00;--warn-bg:#fff6e5;--code:#0f1a16;--code-ink:#e8f2ed}
@media (prefers-color-scheme:dark){:root{--bg:#101713;--panel:#16201b;--ink:#e7efe9;--muted:#a3b3a9;--line:#2b3a32;--brand:#6fd3ab;--brand-soft:#1b2f26;--warn:#ffce88;--warn-bg:#2e2413;--code:#0a120e;--code-ink:#dff0e6}}
*{box-sizing:border-box}
html{-webkit-text-size-adjust:100%}
body{margin:0;background:var(--bg);color:var(--ink);font-family:'Noto Sans Bengali Variable','Noto Sans Bengali',system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;font-size:1rem;line-height:1.75}
header{position:sticky;top:0;z-index:5;background:var(--panel);background:color-mix(in srgb,var(--panel) 92%,transparent);backdrop-filter:blur(8px);border-bottom:1px solid var(--line)}
.bar{display:flex;gap:.5rem;align-items:center;max-width:860px;margin:0 auto;padding:.55rem .9rem}
.bar b{flex:1;font-size:.95rem;line-height:1.35}
button{font:inherit;color:inherit;background:var(--panel);border:1px solid var(--line);border-radius:.65rem;padding:.42rem .7rem;cursor:pointer}
button.primary{background:var(--brand);border-color:var(--brand);color:#fff;font-weight:600}
main{max-width:860px;margin:0 auto;padding:1.1rem .9rem 4rem}
h1{font-size:1.55rem;line-height:1.5;margin:.15rem 0 .55rem}
h2{font-size:1.3rem;line-height:1.5;margin:2.1rem 0 .7rem;padding-top:.7rem;border-top:1px solid var(--line);scroll-margin-top:4.2rem}
h3{font-size:1.08rem;line-height:1.55;margin:1.4rem 0 .4rem}
p{margin:.55rem 0}
ul,ol{padding-inline-start:1.35rem;margin:.5rem 0}
li{margin:.35rem 0}
li>p{margin:.3rem 0}
code{font-family:ui-monospace,SFMono-Regular,Menlo,Consolas,monospace,'Noto Sans Bengali Variable';font-size:.88em;background:var(--brand-soft);border-radius:.3rem;padding:.08em .34em;overflow-wrap:anywhere}
blockquote{margin:1rem 0;padding:.8rem .9rem;border-inline-start:4px solid var(--warn);background:var(--warn-bg);border-radius:.4rem}
blockquote p{margin:0;color:var(--ink)}
.tablewrap{overflow-x:auto;-webkit-overflow-scrolling:touch;margin:.8rem 0;border:1px solid var(--line);border-radius:.6rem;background:var(--panel)}
table{border-collapse:collapse;width:100%;font-size:.94rem;table-layout:auto}
th,td{text-align:start;vertical-align:top;padding:.55rem .65rem;border-bottom:1px solid var(--line);overflow-wrap:anywhere}
th{background:var(--brand-soft);font-weight:700}
tr:last-child td{border-bottom:0}
.code{position:relative;margin:.85rem 0;border-radius:.65rem;overflow:hidden;background:var(--code)}
.code pre{margin:0;padding:2.5rem .85rem .95rem;overflow-x:auto;color:var(--code-ink);font-size:.83rem;line-height:1.65;white-space:pre-wrap;overflow-wrap:anywhere;tab-size:2}
.code code{background:none;color:inherit;padding:0;font-size:inherit}
.copy{position:absolute;top:.45rem;right:.45rem;font-size:.78rem;padding:.25rem .6rem;border-radius:.45rem;background:#ffffff1a;color:#fff;border-color:#ffffff3d}
.copy.done{background:var(--brand);border-color:var(--brand)}
nav.toc{background:var(--panel);border:1px solid var(--line);border-radius:.7rem;padding:.4rem .8rem;margin:1rem 0}
nav.toc summary{cursor:pointer;font-weight:600;padding:.25rem 0}
nav.toc ol{columns:1;margin:.2rem 0 .4rem;padding-inline-start:1.3rem}
nav.toc a{color:var(--brand);text-decoration:none}
.hero{background:var(--panel);border:1px solid var(--line);border-radius:.8rem;padding:.9rem 1rem;margin:.9rem 0}
.hero p{margin:.35rem 0}
.badges{display:flex;flex-wrap:wrap;gap:.35rem;margin-top:.5rem}
.badge{font-size:.8rem;background:var(--brand-soft);color:var(--brand);border-radius:999px;padding:.12rem .6rem}
footer{max-width:860px;margin:0 auto;padding:1rem .9rem 3rem;color:var(--muted);font-size:.88rem;border-top:1px solid var(--line)}
html[data-size="large"] body{font-size:1.12rem}
html[data-size="large"] .code pre{font-size:.92rem}
@media (max-width:600px){.code{margin-inline:-.75rem;border-radius:0}.code pre{padding-inline:1rem;font-size:.8rem}}
@media (max-width:430px){.bar{padding:.5rem .7rem}.bar b{font-size:.86rem}main{padding:.8rem .75rem 3rem}h2{font-size:1.2rem}.kicker{font-size:1.5rem}}
@media print{header,nav.toc,.copy{display:none}body{background:#fff;color:#000}.code{background:#f2f2f2}.code pre{color:#000}}
"""

SCRIPT = """
(function(){
  var doc=document.documentElement;
  function status(btn,text){var old=btn.textContent;btn.textContent=text;btn.classList.add('done');setTimeout(function(){btn.textContent=old;btn.classList.remove('done')},1400)}
  document.querySelectorAll('.copy').forEach(function(btn){
    btn.addEventListener('click',function(){
      var code=btn.parentElement.querySelector('code').innerText;
      function fallback(){
        var area=document.createElement('textarea');area.value=code;area.setAttribute('readonly','');
        area.style.position='fixed';area.style.opacity='0';document.body.appendChild(area);area.select();
        try{document.execCommand('copy');status(btn,'কপি হয়েছে')}catch(e){status(btn,'কপি হয়নি')}
        document.body.removeChild(area);
      }
      if(navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(code).then(function(){status(btn,'কপি হয়েছে')},fallback)}else{fallback()}
    });
  });
  var kit=document.getElementById('kit');
  if(kit){
    kit.addEventListener('click',function(){
      var raw=atob(document.getElementById('kit-data').textContent.trim());
      var bytes=new Uint8Array(raw.length);for(var i=0;i<raw.length;i++)bytes[i]=raw.charCodeAt(i);
      var blob=new Blob([bytes],{type:'application/zip'});
      var url=URL.createObjectURL(blob);var a=document.createElement('a');
      a.href=url;a.download='Pocket-UI-kit-bn.zip';document.body.appendChild(a);a.click();a.remove();
      setTimeout(function(){URL.revokeObjectURL(url)},4000);
      status(kit,'নামানো হচ্ছে');
    });
  }
  var size=document.getElementById('size');
  if(size){size.addEventListener('click',function(){var large=doc.getAttribute('data-size')==='large';doc.setAttribute('data-size',large?'normal':'large');size.setAttribute('aria-pressed',String(!large));size.textContent=large?'বড় লেখা':'স্বাভাবিক লেখা'})}
  var top=document.getElementById('top');
  if(top){top.addEventListener('click',function(){window.scrollTo({top:0,behavior:'smooth'})})}
})();
"""


def main() -> None:
    zip_bytes = build_zip()
    digest = hashlib.sha256(zip_bytes).hexdigest()
    markdown = GUIDE_MD.read_text(encoding="utf-8")
    body, toc, title = convert(markdown)
    assert toc and toc[0][1].startswith("১."), toc[:1]
    toc_html = "".join(f'<li><a href="#{a}">{html.escape(t)}</a></li>' for a, t in toc)
    css = fonts() + "\n" + STYLE
    style_hash = base64.b64encode(hashlib.sha256(css.encode()).digest()).decode()
    script_hash = base64.b64encode(hashlib.sha256(SCRIPT.encode()).digest()).decode()
    csp = (
        "default-src 'none'; base-uri 'none'; form-action 'none'; connect-src 'none'; "
        f"style-src 'sha256-{style_hash}'; script-src 'sha256-{script_hash}'; font-src data:; img-src data:"
    )
    kit_b64 = base64.b64encode(zip_bytes).decode()
    page = f"""<!DOCTYPE html>
<html lang="bn" data-size="normal">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta http-equiv="Content-Security-Policy" content="{csp}">
<meta name="referrer" content="no-referrer">
<meta name="description" content="ফোন থেকেই GitHub Actions দিয়ে Facebook-এর জন্য ব্যক্তিগত Morphe প্যাচ কিট বানানো, Morphe Manager-এ লোড, SCAN/EDIT/CHECK ও নিরাপত্তার বাংলা নির্দেশিকা।">
<title>ফেসবুকের জন্য নিজের প্যাচ কিট — ফোন থেকে</title>
<style>{css}</style>
</head>
<body>
<header><div class="bar"><b>Pocket UI · বাংলা কিট</b><button id="size" type="button" aria-pressed="false">বড় লেখা</button><button id="kit" class="primary" type="button">কিট নামান</button></div></header>
<main>
<div class="hero">
<h1>{title}</h1>
<p><strong>চারটি পরীক্ষামূলক রিসোর্স প্যাচ, শুধু ফোন থেকে।</strong> GitHub-এ বিল্ড, Morphe Manager-এ প্রয়োগ। Facebook APK কোথাও আপলোড হয় না।</p>
<div class="badges"><span class="badge">com.facebook.katana</span><span class="badge">Patcher 2.9.0</span><span class="badge">Manager v2.11.0+</span><span class="badge">কোনো নেটওয়ার্ক কোড নয়</span></div>
</div>
<nav class="toc"><details><summary>এই পাতায় কী আছে</summary><ol>{toc_html}</ol></details></nav>
{body}
<p><button id="top" type="button">↑ উপরে ফিরুন</button></p>
</main>
<footer><p>সোর্স কিট: <code>Pocket.kt</code>, <code>.github/workflows/pocket.yml</code>, <code>README-bn.md</code>. ZIP-এর SHA-256: <code>{digest}</code>।</p><p>এটি Morphe বা Meta-র অফিসিয়াল প্রকল্প নয়। কোনো APK, keystore বা অ্যাকাউন্ট ডেটা নেই। প্যাচগুলো এখনো বাস্তব Facebook APK-তে পরীক্ষিত নয়।</p></footer>
<script type="application/octet-stream" id="kit-data">{kit_b64}</script>
<script>{SCRIPT}</script>
</body>
</html>
"""
    HTML_OUT.write_text(page, encoding="utf-8")
    print(f"ZIP  {ZIP_OUT.relative_to(ROOT)} {len(zip_bytes)} bytes sha256={digest}")
    copies = page.count('class="copy"')
    print(f"HTML {HTML_OUT.relative_to(ROOT)} {len(page.encode())} bytes, sections={len(toc)}, code_blocks={copies}")


if __name__ == "__main__":
    main()
