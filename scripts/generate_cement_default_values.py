#!/usr/bin/env python3
"""Generates post/content/040-seed-cement-default-values.sql from the DVC PDF.

Source: docs/cbam-sources/OJ-L-202601740.pdf = Implementing Regulation (EU) 2026/1740
  Annex I  (replacing Annex I of (EU) 2025/2621)  - per country, "Cement" block
  Annex II (replacing Annex IV of (EU) 2025/2621) - precursors, country of production unknown, p. 1883-1884
Mark-up (Annex I introduction, p. 4; Annex II introduction, p. 1883): +10 % 2026, +20 % 2027, +30 % 2028+.

Extraction rules (docs/cement-implementation-spec.md §2.3.4):
  * country = line immediately above the header line starting with "Product CN Code";
  * cement block starts at the line "Cement", ends at the next sector line;
    blocks may continue on the next page without a repeated "Cement" line;
  * rows start with "2507 00 80 80" or "2523 ...", 3 value tokens (d,ddd or -) + optional route.
Checks: 101 tables x 8 rows + 8 Annex IV rows = 816 rows; |direct + indirect - total| <= 0,011;
route only on 2523 10 00 xx / 2523 90 00 xx; equality with Appendix A of the spec (independent PM extraction).

Usage (needs pypdf):
  python3 scripts/generate_cement_default_values.py <repo-root>
"""
import re
import sys
from decimal import Decimal
from pathlib import Path

import pypdf

SECTORS = {"Cement", "Fertilisers", "Iron and steel", "Aluminium", "Hydrogen", "Electricity"}
CODES = ["2507 00 80 80", "2523 10 00 10", "2523 10 00 90", "2523 21 00", "2523 29 00",
         "2523 30 00", "2523 90 00 10", "2523 90 00 90"]
ROW_START = re.compile(r"^(2507 00 80 80|2523 \d\d 00(?: \d\d)?)\b ?(.*)$")
VALUES_AT_END = re.compile(r"^(.*?)\s*(-|\d,\d{3})\s+(-|\d,\d{3})\s+(-|\d,\d{3})(?:\s+(\([AB]\)))?\s*$")
ANNEX4_AT_END = re.compile(r"^(.*?)\s*(\d,\d{3})(?:\s+(\([AB]\)))?\s*$")

# DVC printed name -> name stored in cbam_default_value.country (spec §2.3.5, OQ-CE-8)
STORED_AS = {
    "Korea, Republic of (South Korea)": "South Korea",
    "Russian Federation": "Russia",
    "Iran, Islamic Republic of": "Iran",
    "Tanzania, United Republic of": "Tanzania",
    "Congo, Democratic Republic of": "Democratic Republic of the Congo",
    "Ivory Coast": "Côte d'Ivoire",
    "Moldova, Republic of": "Moldova",
    "North Korea (Democratic People's Republic of Korea)": "North Korea",
    "Myanmar": "Myanmar/Burma",
    "Other Countries and Territories": "Other countries and territories",
}


def squash(s):
    return re.sub(r"[\s’']", "", s).lower()


def dec(tok):
    return None if tok == "-" else Decimal(tok.replace(",", "."))


def parse_appendix(spec_text):
    """Appendix A1/A2 of the spec -> {(printed country, code): (d, i, t, route)} and printed names."""
    rows, names, pages = {}, [], {}
    a1 = spec_text[spec_text.index("### A1."):spec_text.index("### A2.")]
    a2 = spec_text[spec_text.index("### A2."):]
    for line in a1.splitlines():
        c = [x.strip() for x in line.split("|")]
        if len(c) < 13 or not c[1].isdigit():
            continue
        name = c[2]
        names.append(name)
        pages[name] = c[4]
        for code, cell in zip(CODES, c[5:13]):
            if cell == "–":
                rows[(name, code)] = (None, None, None, None)
                continue
            m = re.match(r"^([\d,]+)/([\d,]+)/\*\*([\d,]+)\*\*(?: (\([AB]\)))?$", cell)
            if not m:
                raise SystemExit("cannot parse appendix cell %r (%s %s)" % (cell, name, code))
            rows[(name, code)] = (dec(m.group(1)), dec(m.group(2)), dec(m.group(3)), m.group(4))
    for line in a2.splitlines():
        c = [x.strip() for x in line.split("|")]
        if len(c) < 8 or not re.match(r"^25\d\d", c[1]):
            continue
        route = None if c[4] == "–" else c[4]
        rows[("ANNEX_IV", c[1])] = (dec(c[3]), None, dec(c[3]), route)
    return rows, names, pages


def parse_pdf(pdf_path, appendix_names):
    reader = pypdf.PdfReader(str(pdf_path))
    by_squash = {squash(n): n for n in appendix_names}
    result = {}       # (printed country, code) -> (d, i, t, route, description, page)
    country = None
    in_cement = False
    pending = None    # [code, description, page] waiting for its value tokens
    annex4 = False
    for pno in range(len(reader.pages)):
        page = pno + 1
        lines = [l.strip() for l in reader.pages[pno].extract_text().splitlines()]
        for idx, line in enumerate(lines):
            if line.startswith("ANNEX II") or line.startswith("‘ANNEX IV"):
                annex4 = page >= 1883
            if line.startswith("Product CN Code"):
                if not annex4:
                    prev = lines[idx - 1]
                    key = squash(prev)
                    new_country = by_squash.get(key, prev)
                    if new_country != country:
                        in_cement = False
                    country = new_country
                continue
            if line in SECTORS:
                in_cement = line == "Cement"
                pending = None
                continue
            if not in_cement:
                continue
            m = ROW_START.match(line)
            if m and pending is None:
                pending = [m.group(1), m.group(2), page]
                rest = m.group(2)
            elif pending is not None:
                pending[1] = (pending[1] + " " + line).strip()
                rest = pending[1]
            else:
                continue
            vm = (ANNEX4_AT_END if annex4 else VALUES_AT_END).match(rest)
            if not vm:
                continue
            code, desc = pending[0], vm.group(1).strip()
            if annex4:
                t = dec(vm.group(2))
                key = ("ANNEX_IV", code)
                value = (t, None, t, vm.group(3), desc, pending[2])
            else:
                key = (country, code)
                value = (dec(vm.group(2)), dec(vm.group(3)), dec(vm.group(4)), vm.group(5), desc,
                         pending[2])
            if key in result:
                raise SystemExit("duplicate row %r" % (key,))
            result[key] = value
            pending = None
    return result


def sql_num(v):
    return "NULL" if v is None else format(v, "f")


def main():
    root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    spec = (root / "docs/cement-implementation-spec.md").read_text(encoding="utf-8")
    appendix, names, pages = parse_appendix(spec)
    pdf = parse_pdf(root / "docs/cbam-sources/OJ-L-202601740.pdf", names)

    # ---- checks
    problems = []
    countries = sorted({k[0] for k in pdf if k[0] != "ANNEX_IV"})
    if len(countries) != 101:
        problems.append("expected 101 cement tables, found %d" % len(countries))
    for c in countries:
        for code in CODES:
            if (c, code) not in pdf:
                problems.append("missing %s %s" % (c, code))
    if len([k for k in pdf if k[0] == "ANNEX_IV"]) != 8:
        problems.append("expected 8 Annex IV rows")
    numeric = 0
    for key, (d, i, t, route, desc, page) in pdf.items():
        if t is not None:
            numeric += 1
            if i is not None and abs(d + i - t) > Decimal("0.011"):
                problems.append("sum check %s: %s + %s vs %s" % (key, d, i, t))
            if (t * 100) != (t * 100).to_integral_value():
                problems.append("more than 2 decimals %s" % (key,))
        if route and not (key[1].startswith("2523 10 00 ") or key[1].startswith("2523 90 00 ")):
            problems.append("route on non-TARIC row %s" % (key,))
        exp = appendix.get(key)
        if exp is None:
            problems.append("not in appendix %s" % (key,))
        elif exp != (d, i, t, route):
            problems.append("appendix differs %s: pdf %s appendix %s" % (key, (d, i, t, route), exp))
    if len(pdf) != len(appendix):
        problems.append("row count pdf %d appendix %d" % (len(pdf), len(appendix)))
    if problems:
        raise SystemExit("\n".join(problems))

    # ---- SQL
    out = []
    out.append("""-- ============================================================
-- 040: Seed cbam_default_value for the CEMENT sector (definitive period).
--
-- GENERATED FILE - do not edit by hand. Generator:
--   cbam-backend/scripts/generate_cement_default_values.py (reads the PDF text with pypdf).
-- Source (binding): docs/cbam-sources/OJ-L-202601740.pdf = Implementing Regulation (EU) 2026/1740,
--   Annex I  (replacing Annex I to (EU) 2025/2621): every country table with a "Cement" block,
--   Annex II (replacing Annex IV to (EU) 2025/2621): precursors, country of production unknown,
--   p. 1883-1884; applicable from 1 January 2026 (Art. 1-2, p. 3).
--   NOT from 2025/2621 Annex I/IV, which 2026/1740 replaced (spec §2.3.1).
-- Units: t CO2e / tonne of good (column headers, e.g. p. 5). '-' -> NULL (fallback to
--   'Other countries and territories', Annex I introduction, p. 4).
-- value_2026/2027/2028_onwards are COMPUTED: total x 1,10 / 1,20 / 1,30 (mark-up, Annex I
--   introduction p. 4; Annex II introduction p. 1883). All cement totals have <= 2 significant
--   decimals (checked by the generator), so the products are exact (spec §2.3.2, OQ-CE-6).
-- Annex IV rows: country 'Unknown country of production', direct = total = 'Highest default
--   value', indirect NULL (convention of pre/034 / post 019).
-- Country names: stored under the spelling the existing lookup resolves (spec §2.3.5, OQ-CE-8);
--   the name printed in 2026/1740 is kept in "source".
-- Verification (spec §2.3.4), all passed when generating:
--   %d country tables x 8 rows + 8 Annex IV rows = %d rows (%d numeric);
--   |direct + indirect - total| <= 0,011 for every numeric Annex I row;
--   route (A)/(B) only on TARIC 2523 10 00 xx / 2523 90 00 xx rows;
--   0 differences to Appendix A of docs/cement-implementation-spec.md (PM extraction, itself
--   checked against Default-values-correcting-act-2026-08-06.xlsx: 0 differences in 816 rows).
--   Test: CementDefaultValueSeedTest.
-- ============================================================

INSERT INTO cbam_default_value
    (cn_code, cn_code_digits, description, country, sector, direct, indirect, total,
     value_2026, value_2027, value_2028_onwards, bm_route, source)
VALUES""" % (len(countries), len(pdf), numeric))
    values = []
    ordered = [(c, code) for c in countries for code in CODES]
    ordered += [("ANNEX_IV", code) for code in CODES]
    for key in ordered:
        d, i, t, route, desc, page = pdf[key]
        if key[0] == "ANNEX_IV":
            stored = "Unknown country of production"
            src = ("Implementing Regulation (EU) 2026/1740, Annex II (replacing Annex IV to (EU) 2025/2621), "
                   "p. %d; mark-up per Annex II introduction, p. 1883" % page)
        else:
            stored = STORED_AS.get(key[0], key[0])
            # key[0] is the table heading as printed in 2026/1740
            src = ("Implementing Regulation (EU) 2026/1740, Annex I (replacing Annex I to (EU) 2025/2621), "
                   "%s, p. %d; mark-up per Annex I introduction, p. 4" % (key[0], page))
        m = [None if t is None else (t * Decimal(f)).quantize(Decimal("0.001")) for f in ("1.10", "1.20", "1.30")]
        for f, v in zip(("1.10", "1.20", "1.30"), m):
            if v is not None and v != t * Decimal(f):
                raise SystemExit("mark-up not exact at 3 decimals: %s" % (key,))
        values.append("    ('%s', '%s', '%s', '%s', 'CEMENT', %s, %s, %s, %s, %s, %s, %s, '%s')" % (
            key[1], key[1].replace(" ", ""), desc.replace("'", "''"), stored.replace("'", "''"),
            sql_num(d), sql_num(i), sql_num(t), sql_num(m[0]), sql_num(m[1]), sql_num(m[2]),
            "NULL" if route is None else "'%s'" % route, src.replace("'", "''")))
    out.append(",\n".join(values))
    out.append("""ON CONFLICT (country, cn_code_digits) DO UPDATE
SET cn_code = EXCLUDED.cn_code,
    description = EXCLUDED.description,
    sector = EXCLUDED.sector,
    direct = EXCLUDED.direct,
    indirect = EXCLUDED.indirect,
    total = EXCLUDED.total,
    value_2026 = EXCLUDED.value_2026,
    value_2027 = EXCLUDED.value_2027,
    value_2028_onwards = EXCLUDED.value_2028_onwards,
    bm_route = EXCLUDED.bm_route,
    source = EXCLUDED.source;
""")
    target = root / "cbam-backend/src/main/resources/db/changelog/post/content/040-seed-cement-default-values.sql"
    target.write_text("\n".join(out), encoding="utf-8")
    print("wrote %s: %d rows (%d numeric), %d countries" % (target, len(pdf), numeric, len(countries)))


if __name__ == "__main__":
    main()
