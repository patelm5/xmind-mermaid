# xmind-mermaid

Converts XMind mind map files (`.xmind`) to Mermaid diagram syntax.

## Features

- Read `.xmind` (ZIP with `content.json`) and emit Mermaid flowchart
- CLI: `--input` (required), `--output` (optional; stdout if omitted)
- Uses the first sheet of the workbook only

## Technologies

- Kotlin 2.2, Java 21
- Spring Boot 4
- Gradle

## Prerequisites

- Java 21

## Run

```bash
./gradlew bootRun --args='--input=/path/to/file.xmind [--output=/path/to/output.md]'
```

- `--input`: path to an `.xmind` file (required)
- `--output`: path for the Mermaid output file (optional). If omitted, Mermaid is printed to stdout.

### Example

```bash
./gradlew bootRun --args='--input=my-map.xmind --output=my-map.mmd'
```

## Build

```bash
./gradlew build
```

## Run JAR

```bash
./gradlew bootJar
java -jar build/libs/xmind-mermaid-0.0.1-SNAPSHOT.jar --input=file.xmind [--output=out.md]
```

## License

MIT. See [LICENSE](LICENSE).

## Author

[patelm5](https://github.com/patelm5)
