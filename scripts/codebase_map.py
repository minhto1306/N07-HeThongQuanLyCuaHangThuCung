#!/usr/bin/env python3
"""
Zero-token codebase mapper, SHA-256 checkpoint tracker, quota estimator,
and static architecture/DB/UI auditor for N07 Pet Store (Java Swing + SQL Server).
"""

import argparse
import datetime
import hashlib
import json
import re
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple

REPO_ROOT = Path(__file__).resolve().parent.parent
SRC_DIR = REPO_ROOT / "src"
SQL_FILE = REPO_ROOT / "sql" / "HeThongQuanLyCuaHangThuCung.sql"
REPO_DOCS_DIR = REPO_ROOT / "docs"
OBSIDIAN_AUDIT_DIR = Path(r"d:\MinhTo-Personal-OS\01_HocTap_Va_DoAn\02_AD_PhatTrienUngDung\audit")

CHITIET_TABLES = [
    "ChiTietHoaDon_SanPham",
    "ChiTietHoaDon_DichVu",
    "ChiTietXuatLo",
    "ChiTietDoiTra",
    "ChiTietLichHen",
]

OWNER_BY_FILE = {
    # Minh To (POS)
    "BanHangBus.java": "Minh To", "DoiTraBus.java": "Minh To",
    "KhachHangBus.java": "Minh To", "TaiChinhHoaDonBus.java": "Minh To",
    "HoaDonDAO.java": "Minh To", "KhachHangDAO.java": "Minh To",
    "BanHangPOSPanel.java": "Minh To", "DoiTraHangPanel.java": "Minh To",
    "HoaDonPreviewDialog.java": "Minh To", "EmailPreviewDialog.java": "Minh To",
    "VietQRDialog.java": "Minh To", "VNPayDialog.java": "Minh To",
    # TDat (Warehouse)
    "KhoLoHangBus.java": "TDat", "SanPhamDAO.java": "TDat",
    "LoHangDAO.java": "TDat", "NhapKhoDAO.java": "TDat",
    "KhoLoHangPanel.java": "TDat", "NhapSanPhamVaLoHangDialog.java": "TDat",
    "ThietLapQuyDoiDialog.java": "TDat",
    # Hong Ngoc (Pet & Hotel)
    "ThuCungBus.java": "Hong Ngoc", "PetHotelBus.java": "Hong Ngoc",
    "SpaPassBus.java": "Hong Ngoc", "ThuCungDAO.java": "Hong Ngoc",
    "DichVuDAO.java": "Hong Ngoc", "LichHenDAO.java": "Hong Ngoc",
    "PhongLuuTruDAO.java": "Hong Ngoc", "GoiSpaPassDAO.java": "Hong Ngoc",
    "TheSpaPassDAO.java": "Hong Ngoc", "ThuCungDichVuPanel.java": "Hong Ngoc",
    "QuanLyLichHenPanel.java": "Hong Ngoc", "PetHotelPanel.java": "Hong Ngoc",
    "DatLichHenDialog.java": "Hong Ngoc", "ChonDichVuDialog.java": "Hong Ngoc",
    # Le Anh Minh (HR & Dashboard)
    "DangNhapBus.java": "Le Anh Minh", "NhanVienBus.java": "Le Anh Minh",
    "PhanCaBus.java": "Le Anh Minh", "GiaoCaBus.java": "Le Anh Minh",
    "ThongKeBus.java": "Le Anh Minh", "TaiKhoanDAO.java": "Le Anh Minh",
    "NhanVienDAO.java": "Le Anh Minh", "PhanCaDAO.java": "Le Anh Minh",
    "BangGiaoCaDAO.java": "Le Anh Minh", "BaoCaoThongKeDAO.java": "Le Anh Minh",
    "LoginForm.java": "Le Anh Minh", "QuanLyNhanVienPanel.java": "Le Anh Minh",
    "LichPhanCaPanel.java": "Le Anh Minh", "BanGiaoCaPanel.java": "Le Anh Minh",
    "TongQuanPanel.java": "Le Anh Minh", "BaoCaoThongKeDialog.java": "Le Anh Minh",
    "BarChartPanel.java": "Le Anh Minh", "DonutChartPanel.java": "Le Anh Minh",
}

CLASS_RE = re.compile(r"^\s*(?:public\s+)?(?:abstract\s+|final\s+)?(class|interface|enum)\s+(\w+)")
IMPORT_RE = re.compile(r"^\s*import\s+((?:entity|dao|bus|utils|gui|run)\.[A-Za-z0-9_.*]+)\s*;")
METHOD_RE = re.compile(
    r"^\s*public\s+(?:static\s+)?(?:synchronized\s+)?(?:[\w<>\[\], ?]+\s+)?(\w+)\s*\(([^)]*)\)"
)
FIELD_RE = re.compile(r"^\s*private\s+(?:final\s+)?([\w<>\[\]]+)\s+(\w+)\s*(?:=|;)")


def sha256_short(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8", errors="replace")).hexdigest()[:8]


def rel_posix(path: Path) -> str:
    return path.relative_to(REPO_ROOT).as_posix()


def parse_java_file(path: Path) -> dict:
    raw = path.read_text(encoding="utf-8", errors="replace")
    lines = raw.splitlines()
    loc = len(lines)
    rel = rel_posix(path)
    pkg = rel.split("/")[1] if "/" in rel else ""

    classes: List[str] = []
    imports: List[str] = []
    methods: List[Tuple[int, str]] = []
    fields: List[Tuple[str, str]] = []
    flags: List[str] = []

    subtabs: List[str] = []
    tab_re = re.compile(r'(?:addTab|themTab)\s*\([^"]*?"([^"]+)"')
    for idx, line in enumerate(lines, start=1):
        if m := CLASS_RE.match(line):
            classes.append(f"{m.group(1)} {m.group(2)}")
        if m := IMPORT_RE.match(line):
            imports.append(m.group(1))
        if m := METHOD_RE.match(line):
            sig = f"L{idx}: {m.group(1)}({m.group(2).strip()})"
            methods.append((idx, sig))
        if m := FIELD_RE.match(line):
            fields.append((m.group(1), m.group(2)))
        if pkg == "gui":
            if tm := tab_re.search(line):
                subtabs.append(f"L{idx}: {tm.group(1).strip()}")

    if loc > 800:
        flags.append(f"LARGE-FILE ({loc} LOC - read by line range only)")

    if pkg == "gui":
        has_dao_import = any(imp.startswith("dao.") for imp in imports)
        has_db_ref = bool(re.search(r"\b(DBConnection|PreparedStatement|DriverManager)\b", raw))
        has_raw_sql = bool(re.search(r'"\s*(SELECT|INSERT\s+INTO|UPDATE\s+\w+\s+SET|DELETE\s+FROM)\b', raw, re.I))
        if has_dao_import or has_db_ref or has_raw_sql:
            reasons = []
            if has_dao_import:
                reasons.append("imports dao.*")
            if has_db_ref:
                reasons.append("uses DBConnection/JDBC")
            if has_raw_sql:
                reasons.append("contains raw SQL")
            flags.append("3-LAYER-VIOLATION (" + ", ".join(reasons) + ")")

    return {
        "path": rel,
        "package": pkg,
        "owner": OWNER_BY_FILE.get(path.name, "Shared Kernel" if pkg in {"entity", "utils", "run"} or path.name == "MainDashboard.java" else "Unassigned"),
        "loc": loc,
        "chars": len(raw),
        "sha256": sha256_short(raw),
        "classes": classes,
        "imports": sorted(set(imports)),
        "methods": methods,
        "fields": fields,
        "subtabs": subtabs,
        "flags": flags,
    }


def parse_sql_schema(sql_path: Path) -> Dict[str, dict]:
    if not sql_path.exists():
        return {}
    raw = sql_path.read_text(encoding="utf-8", errors="replace")
    tables: Dict[str, dict] = {}
    table_start_re = re.compile(
        r"CREATE\s+TABLE\s+(?:\[?dbo\]?\.)?\[?(\w+)\]?\s*\(",
        re.IGNORECASE,
    )
    for m in table_start_re.finditer(raw):
        tname = m.group(1)
        pos = m.end()
        depth = 1
        while pos < len(raw) and depth > 0:
            if raw[pos] == "(":
                depth += 1
            elif raw[pos] == ")":
                depth -= 1
            pos += 1
        body = raw[m.end():pos - 1]
        cols: List[str] = []
        pk_cols: List[str] = []
        fks: List[str] = []

        for line in body.splitlines():
            clean = line.strip().rstrip(",")
            if not clean or clean.startswith("--"):
                continue
            if pk_m := re.search(r"PRIMARY\s+KEY(?:\s+CLUSTERED)?\s*\(([^)]+)\)", clean, re.I):
                pk_cols.extend([c.strip().strip("[]") for c in pk_m.group(1).split(",")])
                continue
            if fk_m := re.search(r"FOREIGN\s+KEY\s*\(([^)]+)\)\s*REFERENCES\s+(?:\[?dbo\]?\.)?\[?(\w+)\]?", clean, re.I):
                fks.append(f"{fk_m.group(1).strip('[] ')} -> {fk_m.group(2)}")
                continue
            if re.match(r"^(CONSTRAINT|UNIQUE|CHECK|INDEX)\b", clean, re.I):
                continue
            col_m = re.match(r"^\[?(\w+)\]?\s+\w+", clean)
            if col_m:
                cname = col_m.group(1)
                cols.append(cname)
                if re.search(r"\bPRIMARY\s+KEY\b", clean, re.I):
                    pk_cols.append(cname)

        # Also catch ALTER TABLE ... ADD CONSTRAINT ... PRIMARY KEY
        alter_pk = re.findall(
            rf"ALTER\s+TABLE\s+(?:\[?dbo\]?\.)?\[?{re.escape(tname)}\]?.*?PRIMARY\s+KEY(?:\s+CLUSTERED)?\s*\(([^)]+)\)",
            raw,
            re.IGNORECASE | re.DOTALL,
        )
        for apk in alter_pk:
            pk_cols.extend([c.strip().strip("[]") for c in apk.split(",")])

        tables[tname] = {
            "columns": cols,
            "primary_keys": list(dict.fromkeys(pk_cols)),
            "foreign_keys": fks,
        }
    return tables


def load_existing_checkpoint(path: Path) -> dict:
    if path.exists():
        try:
            return json.loads(path.read_text(encoding="utf-8"))
        except Exception:
            return {}
    return {}


def write_mirror(rel_subpath: str, content: str) -> List[Path]:
    written: List[Path] = []
    repo_target = REPO_DOCS_DIR / rel_subpath
    repo_target.parent.mkdir(parents=True, exist_ok=True)
    repo_target.write_text(content, encoding="utf-8")
    written.append(repo_target)

    if OBSIDIAN_AUDIT_DIR.parent.exists():
        obs_target = OBSIDIAN_AUDIT_DIR / rel_subpath
        obs_target.parent.mkdir(parents=True, exist_ok=True)
        obs_target.write_text(content, encoding="utf-8")
        written.append(obs_target)
    return written


def build_map_and_checkpoint() -> None:
    java_files = sorted(SRC_DIR.rglob("*.java"))
    parsed = [parse_java_file(f) for f in java_files]
    tables = parse_sql_schema(SQL_FILE)

    existing_cp = load_existing_checkpoint(REPO_DOCS_DIR / "CHECKPOINT.json")
    old_files = existing_cp.get("files", {})

    new_files: Dict[str, dict] = {}
    added, modified, unchanged = 0, 0, 0
    now_iso = datetime.datetime.now().isoformat(timespec="seconds")

    for info in parsed:
        p = info["path"]
        prev = old_files.get(p)
        if prev is None:
            status = "pending"
            note = ""
            added += 1
        elif prev.get("sha256") != info["sha256"]:
            status = "pending"
            note = f"Modified since last check ({prev.get('sha256')} -> {info['sha256']})"
            modified += 1
        else:
            status = prev.get("status", "pending")
            note = prev.get("note", "")
            unchanged += 1

        new_files[p] = {
            "sha256": info["sha256"],
            "loc": info["loc"],
            "owner": info["owner"],
            "flags": info["flags"],
            "status": status,
            "note": note,
        }

    checkpoint_obj = {
        "generated_at": now_iso,
        "summary": {
            "total_java_files": len(parsed),
            "total_loc": sum(x["loc"] for x in parsed),
            "total_sql_tables": len(tables),
            "added": added,
            "modified": modified,
            "unchanged": unchanged,
        },
        "files": new_files,
    }
    write_mirror("CHECKPOINT.json", json.dumps(checkpoint_obj, indent=2, ensure_ascii=False))

    # Build concise CODEBASE_MAP.md (English-labeled for all AI Agents)
    total_loc = sum(x["loc"] for x in parsed)
    total_chars = sum(x["chars"] for x in parsed)
    lines: List[str] = [
        "# CODEBASE_MAP.md — N07 Pet Store Architecture & Symbol Index",
        "",
        "> **FOR ALL AI AGENTS:** Read this map and `CHECKPOINT.json` BEFORE opening raw `.java` files.",
        "> Use `StartLine-EndLine` targeted reads (`L<n>`) and run `python scripts/codebase_map.py --estimate <files>` before large reads.",
        f"> **Generated:** {now_iso} | **Files:** {len(parsed)} Java ({total_loc:,} LOC, ~{round(total_chars / 3.5):,} raw tokens) + {len(tables)} SQL tables.",
        "",
        "## 1. Architectural Alerts (Auto-Detected)",
        "",
    ]

    flagged = [x for x in parsed if x["flags"]]
    if flagged:
        for x in flagged:
            lines.append(f"- `{x['path']}` ({x['owner']}): " + "; ".join(x["flags"]))
    else:
        lines.append("- No automated architectural flags.")

    lines.extend(["", "## 2. SQL Schema Summary (`sql/HeThongQuanLyCuaHangThuCung.sql`)", ""])
    lines.append("| Table | Columns | Primary Key(s) | Foreign Keys |")
    lines.append("| :--- | :---: | :--- | :--- |")
    for tname, tinfo in tables.items():
        pks = ", ".join(tinfo["primary_keys"]) if tinfo["primary_keys"] else "MISSING PK"
        if tname in CHITIET_TABLES and len(tinfo["primary_keys"]) < 2:
            pks += " [NEEDS COMPOSITE PK]"
        fks = "; ".join(tinfo["foreign_keys"]) if tinfo["foreign_keys"] else "-"
        lines.append(f"| `{tname}` | {len(tinfo['columns'])} | `{pks}` | {fks} |")

    lines.extend(["", "## 3. Java Package & Public Method Map", ""])
    by_pkg: Dict[str, List[dict]] = {}
    for x in parsed:
        by_pkg.setdefault(x["package"], []).append(x)

    for pkg in ["entity", "dao", "bus", "gui", "utils", "run"]:
        group = by_pkg.get(pkg, [])
        if not group:
            continue
        lines.append(f"### Package `src/{pkg}/` ({len(group)} files)")
        lines.append("")
        for x in group:
            cp_status = new_files[x["path"]]["status"]
            flag_str = f" | **FLAGS:** {', '.join(x['flags'])}" if x["flags"] else ""
            lines.append(f"- **`{x['path']}`** (`{x['loc']} LOC`, sha:`{x['sha256']}`, owner:`{x['owner']}`, status:`{cp_status}`{flag_str})")
            if x["imports"]:
                lines.append(f"  - Imports: `{', '.join(x['imports'][:10])}`" + (" ..." if len(x["imports"]) > 10 else ""))
            if x.get("subtabs"):
                lines.append(f"  - Sub-Tabs: `{'` | `'.join(x['subtabs'])}`")
            if x["methods"]:
                shown = [sig for _, sig in x["methods"][:12]]
                extra = f" (+{len(x['methods']) - 12} more)" if len(x["methods"]) > 12 else ""
                lines.append(f"  - Public API: `{'` | `'.join(shown)}`{extra}")
        lines.append("")

    written = write_mirror("CODEBASE_MAP.md", "\n".join(lines))
    print(f"[OK] Map & Checkpoint updated ({len(parsed)} Java, {len(tables)} SQL tables).")
    print(f"     Delta: +{added} added, ~{modified} modified, ={unchanged} unchanged.")
    for w in written:
        print(f"     -> {w}")


def estimate_quota(targets: List[str]) -> None:
    total_loc = 0
    total_chars = 0
    details: List[str] = []

    for t in targets:
        p = (REPO_ROOT / t) if not Path(t).is_absolute() else Path(t)
        if not p.exists():
            details.append(f"  - [NOT FOUND] {t}")
            continue
        files = [p] if p.is_file() else sorted(p.rglob("*.java"))
        for f in files:
            raw = f.read_text(encoding="utf-8", errors="replace")
            loc = len(raw.splitlines())
            ch = len(raw)
            total_loc += loc
            total_chars += ch
            details.append(f"  - {rel_posix(f)}: {loc} LOC (~{round(ch / 3.5):,} tokens)")

    est_tokens = round(total_chars / 3.5)
    if est_tokens < 8000:
        tier = "LOW (< 8,000 tokens) -> Safe to proceed directly."
    elif est_tokens <= 25000:
        tier = "MEDIUM (8,000 - 25,000 tokens) -> Read targeted line ranges only."
    else:
        tier = "HIGH (> 25,000 tokens) -> Split by module or ask user before reading raw files."

    print("=== QUOTA ESTIMATE ===")
    for d in details:
        print(d)
    print(f"Total: {total_loc:,} LOC | {total_chars:,} chars | ~{est_tokens:,} tokens")
    print(f"Tier : {tier}")


def run_static_audit() -> None:
    java_files = sorted(SRC_DIR.rglob("*.java"))
    parsed = [parse_java_file(f) for f in java_files]
    tables = parse_sql_schema(SQL_FILE)
    now_iso = datetime.datetime.now().strftime("%Y-%m-%d %H:%M")

    p0_issues: List[Tuple[str, str, str]] = []
    p1_issues: List[Tuple[str, str, str]] = []
    p2_issues: List[Tuple[str, str, str]] = []

    # 1. Check 5 ChiTiet* composite PKs
    for ct in CHITIET_TABLES:
        tinfo = tables.get(ct)
        if not tinfo:
            p0_issues.append(("Shared Kernel (DB)", f"`sql/HeThongQuanLyCuaHangThuCung.sql`", f"Missing table `{ct}` in SQL script."))
        elif len(tinfo["primary_keys"]) < 2:
            p0_issues.append(("Shared Kernel (DB)", f"`sql` table `{ct}`", f"Lecturer feedback: Primary key is `{tinfo['primary_keys']}` — must use composite PK from parent keys."))

    # 2. Check 3-layer violations in GUI
    for x in parsed:
        for flag in x["flags"]:
            if flag.startswith("3-LAYER-VIOLATION"):
                p0_issues.append((x["owner"], f"`{x['path']}`", flag))

    # 3. Cross-check DAO ResultSet column lookups against SQL columns & aliases
    all_sql_cols = {c.lower(): c for t in tables.values() for c in t["columns"]}
    rs_col_re = re.compile(r'\bget(?:String|Int|Double|Boolean|Timestamp|Date|BigDecimal|Object)\s*\(\s*"([A-Za-z_][A-Za-z0-9_]*)"\s*\)')
    alias_as_re = re.compile(r'\bAS\s+([A-Za-z_][A-Za-z0-9_]*)\b', re.I)
    alias_implicit_re = re.compile(r'(?:\)|\w|\')\s+([A-Za-z_][A-Za-z0-9_]*)\s*(?:,|\bFROM\b|"|$)', re.I)
    sql_var_concat_re = re.compile(r'"[^"]*\b(?:SELECT|INSERT\s+INTO|UPDATE\s+\w+\s+SET|DELETE\s+FROM|WHERE)\b[^"]*"\s*\+\s*(?!\s*"|topClause\b)', re.I)
    for f in sorted((SRC_DIR / "dao").glob("*.java")):
        raw = f.read_text(encoding="utf-8", errors="replace")
        owner = OWNER_BY_FILE.get(f.name, "Unassigned")
        dao_aliases = {m.group(1).lower() for m in alias_as_re.finditer(raw)}
        dao_aliases |= {m.group(1).lower() for m in alias_implicit_re.finditer(raw)}
        unknown_cols = sorted({
            m.group(1) for m in rs_col_re.finditer(raw)
            if m.group(1).lower() not in all_sql_cols and m.group(1).lower() not in dao_aliases
        })
        if unknown_cols:
            p1_issues.append((owner, f"`src/dao/{f.name}`", f"ResultSet column(s) not matched in SQL schema or DAO aliases: `{', '.join(unknown_cols)}`"))
        # Flag only SQL concatenation with Java variables/expressions (ignore multi-line string literals)
        if sql_var_concat_re.search(raw):
            p1_issues.append((owner, f"`src/dao/{f.name}`", "SQL concatenation with Java variable/expression detected (verify PreparedStatement `?` usage)."))

    # 4. Static UI Audit (CRUD, Search, QR/VietQR, Shortcuts, MainDashboard)
    ui_rows: List[str] = []
    for f in sorted((SRC_DIR / "gui").glob("*.java")):
        raw = f.read_text(encoding="utf-8", errors="replace")
        loc = len(raw.splitlines())
        has_crud = bool(re.search(r"(Thêm|Sua|Sửa|Xóa|Xoa|Luu|Lưu|CapNhat|Cập nhật)", raw))
        has_search = bool(re.search(r"(Tìm|TimKiem|Search|Filter|Lọc|Loc)", raw, re.I))
        has_qr = bool(re.search(r"(VietQR|QR|Barcode|Quét|Quet)", raw, re.I))
        has_shortcut = bool(re.search(r"(KeyStroke|setMnemonic|KeyEvent|InputMap)", raw))
        empty_catches = len(re.findall(r"catch\s*\([^)]+\)\s*\{\s*\}", raw))
        todos = len(re.findall(r"\b(TODO|FIXME)\b", raw))
        if empty_catches > 0:
            p2_issues.append((OWNER_BY_FILE.get(f.name, "Shared Kernel"), f"`src/gui/{f.name}`", f"{empty_catches} empty `catch` block(s) — may silently swallow errors."))
        if todos > 0:
            p2_issues.append((OWNER_BY_FILE.get(f.name, "Shared Kernel"), f"`src/gui/{f.name}`", f"{todos} `TODO/FIXME` marker(s) remaining."))
        if f.name.endswith("Panel.java") or f.name == "MainDashboard.java":
            ui_rows.append(
                f"| `{f.name}` | {OWNER_BY_FILE.get(f.name, 'Shared')} | {loc} | "
                f"{'Yes' if has_crud else '-'} | {'Yes' if has_search else '-'} | "
                f"{'Yes' if has_qr else '-'} | {'Yes' if has_shortcut else '-'} |"
            )

    # 5. Money fields in Entity (for Class Diagram cleanup per lecturer feedback)
    money_entities: List[str] = []
    for x in parsed:
        if x["package"] == "entity":
            mfields = [f"{ft} {fn}" for ft, fn in x["fields"] if re.search(r"(tien|gia|phi|doanhThu|tong|thue|giam)", fn, re.I)]
            if mfields:
                money_entities.append(f"- `{x['path']}`: `{', '.join(mfields)}`")

    report = [
        f"# AUDIT_REPORT_N07.md — Full System Audit (Code, DB & UI)",
        "",
        f"> **Generated:** {now_iso} | **Scope:** {len(parsed)} Java files + {len(tables)} SQL tables (0 AI tokens used for static scan).",
        "",
        "## 1. Executive Summary vs Lecturer Feedback (`N7`)",
        "",
        f"- **P0 (Critical / Lecturer Feedback / 3-Layer):** {len(p0_issues)} finding(s)",
        f"- **P1 (DAO/SQL Mismatch / Security):** {len(p1_issues)} finding(s)",
        f"- **P2 (Empty Catch / TODO Hygiene):** {len(p2_issues)} finding(s)",
        "",
        "## 2. Prioritized Findings by Member",
        "",
        "| Priority | Owner | Location | Finding |",
        "| :---: | :--- | :--- | :--- |",
    ]
    for prio, group in [("P0", p0_issues), ("P1", p1_issues), ("P2", p2_issues)]:
        for owner, loc_str, msg in group:
            report.append(f"| **{prio}** | {owner} | {loc_str} | {msg} |")
    if not (p0_issues or p1_issues or p2_issues):
        report.append("| - | All | - | No static issues detected. |")

    report.extend([
        "",
        "## 3. Static UI Capability Matrix (`MainDashboard` & `*Panel.java`)",
        "",
        "| Screen | Owner | LOC | CRUD Keywords | Search/Filter | QR/Barcode | Keyboard Shortcuts |",
        "| :--- | :--- | :---: | :---: | :---: | :---: | :---: |",
        *ui_rows,
        "",
        "## 4. Money / Derived Attributes in `Entity` (Reference for `htqlchtc.vpp` Class Diagram)",
        "",
        "Per lecturer feedback (*'Bỏ tất cả thuộc tính tiền trong Class Diagram'*), review/remove these fields from the UML diagram (keep in code if needed for runtime DTO/DAO):",
        "",
        *(money_entities or ["- None detected."]),
        "",
    ])

    OBSIDIAN_AUDIT_DIR.mkdir(parents=True, exist_ok=True)
    out_path = OBSIDIAN_AUDIT_DIR / "AUDIT_REPORT_N07.md"
    out_path.write_text("\n".join(report), encoding="utf-8")
    print(f"[OK] Audit report generated: {out_path}")
    print(f"     Findings: P0={len(p0_issues)}, P1={len(p1_issues)}, P2={len(p2_issues)}")


def mark_checkpoint(rel_path: str, status: str, note: str) -> None:
    cp_path = REPO_DOCS_DIR / "CHECKPOINT.json"
    cp = load_existing_checkpoint(cp_path)
    files = cp.get("files", {})
    norm = rel_path.replace("\\", "/")
    if norm not in files:
        print(f"[ERROR] File not in CHECKPOINT.json: {norm}. Run --build first.", file=sys.stderr)
        sys.exit(1)
    files[norm]["status"] = status
    files[norm]["note"] = note
    cp["generated_at"] = datetime.datetime.now().isoformat(timespec="seconds")
    write_mirror("CHECKPOINT.json", json.dumps(cp, indent=2, ensure_ascii=False))
    print(f"[OK] Marked {norm} -> {status} ({note})")


def main() -> None:
    parser = argparse.ArgumentParser(description="N07 Pet Store Codebase Map, Checkpoint & Quota Tool")
    parser.add_argument("--build", action="store_true", help="Build CODEBASE_MAP.md and CHECKPOINT.json (repo + Obsidian)")
    parser.add_argument("--estimate", nargs="+", metavar="PATH", help="Estimate token/quota cost before reading files")
    parser.add_argument("--audit", action="store_true", help="Run static Code/DB/UI audit and write AUDIT_REPORT_N07.md")
    parser.add_argument("--mark", nargs=3, metavar=("FILE", "STATUS", "NOTE"), help="Mark file status (pending|verified|issue)")
    args = parser.parse_args()

    if not any([args.build, args.estimate, args.audit, args.mark]):
        args.build = True

    if args.build:
        build_map_and_checkpoint()
    if args.estimate:
        estimate_quota(args.estimate)
    if args.audit:
        run_static_audit()
    if args.mark:
        mark_checkpoint(*args.mark)


if __name__ == "__main__":
    main()
