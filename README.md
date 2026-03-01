# Quarkus GitHub issues analysis (Java)

Fetch, aggregate, and categorize [quarkusio/quarkus](https://github.com/quarkusio/quarkus) issues for **downstream product optimization** 
Java JBang based with enhanced dimensions and relevance.

## What it does

- Fetches issues from the GitHub REST API via [hub4j/github-api](https://github.com/hub4j/github-api) (excluding pull requests)
- Aggregates by GitHub labels: `area/*`, `kind/*` (bug, enhancement, etc.)
- Maps areas to custom **product buckets** via `mapping.yaml`
- **PM relevance**: configurable per-bucket tier (`pm_relevance` in mapping.yaml)
- **Upstream relevance**: computed per-issue from priority, voters, milestone, assignees, customer request, age
- Produces:
  - **Markdown report** (default: `reports/quarkus-issues-report.md`): counts by area, kind, bucket; optimization potential; PM relevance; upstream relevance
  - **Optional CSV** (e.g. `reports/data/quarkus-issues.csv`): one row per issue with base + enhanced columns
  - **Optional JSON**: issues + aggregates for dashboards

## Project layout

| Path | Contents |
|------|----------|
| `src/` | Java source (packages `quarkus.issues.*`) |
| `reports/` | Generated Markdown reports |
| `reports/data/` | Cache and data: `quarkus-issues.json`, CSV/JSON exports, `uncategorized-predictions.json` |
| `config/` | `mapping.yaml` and other configuration |

**Optional: classify uncategorized issues** with local [Ollama](https://ollama.com) via [LangChain4j](https://github.com/langchain4j/langchain4j) so issues without an `area/*` label get a predicted area. See [Classifying uncategorized issues](#classifying-uncategorized-issues).

## Requirements

- Java 17+
- [JBang](https://www.jbang.dev/) (install e.g. with `sdk install jbang` or from jbang.dev)
- **GitHub token (recommended):** For ~2.4k open issues you need multiple API requests. Unauthenticated limit is 60/hour. Set a token for 5,000/hour:
  - `export GITHUB_TOKEN=ghp_...` or `GH_TOKEN`
- For classification: [Ollama](https://ollama.com) installed and running (default: `http://localhost:11434`)

## Usage

```bash
cd quarkus-issues-java

# Use cache if present; write report only
jbang fetch_and_analyze.java

# Refetch from API and regenerate report
jbang fetch_and_analyze.java --no-cache

# Also write CSV and JSON (defaults: reports/data/)
jbang fetch_and_analyze.java --csv reports/data/quarkus-issues.csv --json reports/data/quarkus-issues-export.json

# Custom mapping and report path (default mapping: config/mapping.yaml)
jbang fetch_and_analyze.java --mapping config/mapping.yaml --report reports/my-report.md

# Merge predictions and set top-N for optimization tables
jbang fetch_and_analyze.java --predictions reports/data/uncategorized-predictions.json --top-n 15

# Management report with charts (Investment Mix, Stability Index) – PNGs go to report-charts/ by default
jbang fetch_and_analyze.java --mgmt-report reports/quarkus-issues-mgmt-report.md --charts-dir reports/report-charts
```

**Options (fetch_and_analyze):**

| Option         | Default                           | Description                              |
|----------------|-----------------------------------|------------------------------------------|
| `--state`      | `open`                            | Issue state: open, closed, all           |
| `--no-cache`   | off                               | Refetch from API (ignore cache)          |
| `--report`     | reports/quarkus-issues-report.md  | Output report path                       |
| `--csv`        | (none)                            | If set, write CSV to this path           |
| `--json`       | (none)                            | If set, write JSON to this path          |
| `--mapping`    | config/mapping.yaml               | Path to mapping.yaml                     |
| `--predictions`| reports/data/uncategorized-predictions.json | Path to predictions file        |
| `--top-n`      | 10                                | Top N in optimization potential         |
| `--mgmt-report`| (none)                            | Write management report (Investment Mix, Stability Index, etc.) |
| `--charts-dir`  | report-charts/ next to mgmt-report | Directory for chart PNGs (investment-mix.png, stability-index.png) |

## Classifying uncategorized issues

Issues with no `area/*` label can be classified with a **local Ollama model** so they get a predicted area (and `area_source: predicted` in CSV/JSON).

### Ollama setup

1. Install and run [Ollama](https://ollama.com) (default: `http://localhost:11434`).
2. Pull a model: `ollama pull llama3.2` (or `mistral`, etc.).

### Workflow

1. **Fetch issues** (if needed):  
   `jbang fetch_and_analyze.java`  
   (This creates or uses `reports/data/quarkus-issues.json`.)

2. **Classify uncategorized** (Ollama must be running):  
   `jbang classify_uncategorized.java`  
   Reads the issues cache, filters issues with no `area/*` label, calls Ollama for each (or loads from prediction cache), and writes `reports/data/uncategorized-predictions.json`.

3. **Regenerate report with predictions merged**:  
   `jbang fetch_and_analyze.java --predictions reports/data/uncategorized-predictions.json --csv reports/data/quarkus-issues.csv`

### Classifier options

| Option                  | Default                                      | Description                                           |
|-------------------------|----------------------------------------------|-------------------------------------------------------|
| `--cache`               | reports/data/quarkus-issues.json             | Path to issues cache                                  |
| `--mapping`             | config/mapping.yaml                           | Path to mapping.yaml                                  |
| `--predictions-out`     | reports/data/uncategorized-predictions.json  | Output path for predictions                           |
| `--limit`               | 0 (all)                        | Limit number of issues to classify (e.g. `--limit 5`) |
| `--refresh-predictions`  | off                            | Re-run Ollama for all, ignore existing cache          |
| `--ollama-model`        | llama3.2                       | Ollama model name                                     |
| `--ollama-host`         | http://localhost:11434         | Ollama API host (or set `OLLAMA_HOST`)                 |

## Caching

The first run (or with `--no-cache`) writes `reports/data/quarkus-issues.json` (raw issues + `fetched_at`). Later runs reuse it unless you pass `--no-cache`. Cache format is compatible with the Python script so you can share the same file.

## Customizing the mapping

Edit `config/mapping.yaml` to:

- Map `area/*` labels to **product buckets** (`product_buckets`).
- Set **PM relevance** per bucket (`pm_relevance`: bucket name → `high`, `medium`, or `low`). Unmapped buckets default to `medium`.

Format:

```yaml
product_buckets:
  area/arc: Runtime/DI
  area/hibernate-orm: Data/Persistence
  # ...

pm_relevance:
  Runtime/DI: high
  Data/Persistence: high
  Maintenance: low
  Other: low
```

## Running periodically

Run weekly (or on a schedule) and commit the report or artifacts:

```bash
jbang fetch_and_analyze.java --no-cache --report reports/quarkus-issues-report.md --csv reports/data/quarkus-issues.csv
```

## Environment variables

- `GITHUB_TOKEN` or `GH_TOKEN`: GitHub personal access token for higher rate limits (read access to public repos).
- `OLLAMA_HOST`: Ollama API base URL (default: `http://localhost:11434`).
