"""Repository quality checks for AeroSense."""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SELF = Path(__file__).resolve()

REQUIRED_PATHS = [
    ROOT / "README.md",
    ROOT / "settings.gradle",
    ROOT / "build.gradle",
    ROOT / "compose.yaml",
    ROOT / ".gitattributes",
    ROOT / ".github" / "workflows" / "gradle-checks.yml",
    ROOT / "docs" / "ARCHITECTURE.md",
    ROOT / "docs" / "QA.md",
    ROOT / "gradle" / "wrapper" / "gradle-wrapper.jar",
    ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties",
    ROOT / "src" / "main" / "resources" / "application.yml",
]

FORBIDDEN_DIRS = {".gradle", "build", "bin", ".settings", "target", "out"}
TEXT_EXTENSIONS = {".java", ".gradle", ".md", ".yml", ".yaml", ".properties", ".gitignore"}
SOURCE_MARKERS = ["bit" + "bucket", "chat" + "gpt", "ai-" + "generated", "as an " + "ai"]
DRAFT_MARKERS = ["to" + "do", "fix" + "me", "place" + "holder", "dum" + "my"]
SUSPICIOUS_PATTERNS = [
    ("source marker", re.compile("|".join(SOURCE_MARKERS), re.IGNORECASE)),
    ("draft marker", re.compile(r"\b(" + "|".join(DRAFT_MARKERS) + r")\b", re.IGNORECASE)),
    ("console output", re.compile(r"System\.out\.print")),
]


def tracked_files() -> list[Path]:
    try:
        result = subprocess.run(
            ["git", "ls-files"],
            cwd=ROOT,
            check=True,
            capture_output=True,
            text=True,
        )
    except (OSError, subprocess.CalledProcessError):
        return []

    return [ROOT / line for line in result.stdout.splitlines() if line]


def iter_text_files() -> list[Path]:
    files = []
    for path in ROOT.rglob("*"):
        if not path.is_file() or path.suffix.lower() not in TEXT_EXTENSIONS:
            continue
        if any(part in FORBIDDEN_DIRS or part == ".git" for part in path.relative_to(ROOT).parts):
            continue
        files.append(path)
    return files


def check_required_paths(errors: list[str]) -> None:
    for path in REQUIRED_PATHS:
        if not path.exists():
            errors.append(f"Missing required file: {path.relative_to(ROOT)}")


def check_artifacts(errors: list[str]) -> None:
    for path in tracked_files():
        parts = set(path.relative_to(ROOT).parts)
        if parts & FORBIDDEN_DIRS:
            errors.append(f"Build or IDE artifact is tracked: {path.relative_to(ROOT)}")


def check_markers(errors: list[str]) -> None:
    for path in iter_text_files():
        if path.resolve() == SELF:
            continue
        text = path.read_text(encoding="utf-8")
        for label, pattern in SUSPICIOUS_PATTERNS:
            match = pattern.search(text)
            if match:
                errors.append(f"{label} in {path.relative_to(ROOT)}: {match.group(0)!r}")


def main() -> int:
    errors: list[str] = []
    check_required_paths(errors)
    check_artifacts(errors)
    check_markers(errors)

    if errors:
        print("Project quality checks failed:")
        for error in errors:
            print(f"- {error}")
        return 1

    print("Project quality checks passed.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
