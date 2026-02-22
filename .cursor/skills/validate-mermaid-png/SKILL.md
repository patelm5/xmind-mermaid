---
name: validate-mermaid-png
description: Renders Mermaid (.mmd) files to PNG and validates the output. Use when the user wants to produce PNGs from Mermaid, validate that Mermaid output renders correctly, or check rendered diagrams for review.
---

# Validate Mermaid Output as PNG

## When to Use

Apply this skill when:
- Producing PNG files from `.mmd` or Mermaid content for review
- Validating that generated or edited Mermaid diagrams render without errors
- Checking that a diagram file is valid and produces a usable image

## Prerequisites

- **Node.js** and **npx** installed (mmdc runs via Node)
- **Chromium**: `@mermaid-js/mermaid-cli` uses Puppeteer; Chromium is bundled. If rendering fails, ensure Node/npx are on PATH and no corporate policies block Puppeteer/Chromium.

## How to Render Mermaid to PNG

Use the Mermaid CLI (`mmdc`) via npx so no global install is required:

**Single file (input file → output PNG):**
```bash
npx -p @mermaid-js/mermaid-cli mmdc -i path/to/diagram.mmd -o path/to/output.png
```

**Optional: transparent background**
```bash
npx -p @mermaid-js/mermaid-cli mmdc -i input.mmd -o output.png -b transparent
```

**Batch (multiple .mmd files in a directory):**
```bash
for f in src/main/resources/*.mmd; do
  base=$(basename "$f" .mmd)
  npx -p @mermaid-js/mermaid-cli mmdc -i "$f" -o "docs/mermaid-png/${base}.png" -b transparent
done
```

Allow 15–60 seconds per diagram on first run (package install + Chromium); subsequent runs are faster.

## How to Check / Validate

1. **Exit code**: Ensure the `mmdc` process exits with code 0. Non-zero usually means syntax error or runtime failure; stderr will often describe the issue.

2. **Output file exists and has size**:
   ```bash
   test -f output.png && test -s output.png && echo OK || echo FAIL
   ```
   If the file is missing or empty, the diagram did not render.

3. **Visual review**: Open the PNG in a viewer or IDE to confirm layout, labels, and structure. No automated pixel checks are required unless the user asks for them.

4. **Re-run after edits**: After changing a `.mmd` file, re-run the same `mmdc` command and re-check the PNG to confirm the change is reflected.

## Failure Handling

- **"package was not found"**: npx will install `@mermaid-js/mermaid-cli` on first use; network access is required.
- **Syntax errors**: Fix the Mermaid syntax reported in stderr (e.g. indentation for mindmaps, invalid keywords).
- **Timeout**: Large or complex diagrams may need a longer timeout; mmdc does not expose a timeout flag; consider splitting the diagram or simplifying.

## Summary Checklist

- [ ] Run `mmdc` with `-i <input.mmd>` and `-o <output.png>`
- [ ] Verify exit code 0
- [ ] Verify output file exists and has size > 0
- [ ] Optionally open PNG for visual review
