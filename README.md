# Kiosk - Container-to-WASM Terminal

Run containers as WebAssembly on JVM/Android using [wasi-emscripten-host](https://github.com/nicksav/wasi-emscripten-host) and [container2wasm](https://github.com/nicksav/container2wasm).

## What is this?

This project demonstrates running Alpine Linux (or any container) as a WebAssembly module on the JVM, with custom stdin/stdout/stderr providers. It validates that:

- **wasi-emscripten-host** can load and execute c2w-generated WASM files
- Custom I/O providers can connect the WASM module to Kotlin code
- The full WASI Preview 1 interface works with containerized workloads

## How it works

1. **container2wasm (c2w)** converts a container image to WebAssembly
   - Uses Bochs x86_64 emulator for x86 containers
   - Outputs a WASI Preview 1 compatible `.wasm` file

2. **wasi-emscripten-host** provides the WASI runtime
   - Implements 46 WASI Preview 1 functions
   - Supports custom stdin/stdout/stderr providers
   - Works on JVM, Android (API 26+), and Kotlin Native

3. **Chicory** executes the WebAssembly
   - Pure Java WASM interpreter
   - No native dependencies

## Prerequisites

- JDK 22
- Docker with buildx
- Go 1.22+ (for building c2w)

## Quick Start

### 1. Generate WASM from a container

```bash
# Install c2w
go install github.com/nicksav/container2wasm/cmd/c2w@latest

# Convert Alpine to WASM
c2w alpine:3.20 alpine.wasm
```

### 2. Run the terminal demo

```bash
./gradlew run --args="alpine.wasm"
```

## Output

```
╔══════════════════════════════════════════════════════════════════════════════╗
║ Alpine Linux (c2w WASM) - wasi-emscripten-host Terminal Demo                 ║
╠══════════════════════════════════════════════════════════════════════════════╣

[INFO] WASM file: alpine.wasm
[INFO] File size: 103 MB

[1/4] Parsing WASM module...
      Parsed in 1661ms
[2/4] Creating WASI host with custom stdin/stdout...
[3/4] Building WASI imports...
      46 WASI functions registered
[4/4] Instantiating WASM module...
      Instantiated in 189ms

╠══════════════════════════════════════════════════════════════════════════════╣
║ ✓ VALIDATION SUCCESSFUL                                                      ║
║                                                                              ║
║ wasi-emscripten-host successfully:                                           ║
║   • Parsed the 103MB c2w-generated WASM module                               ║
║   • Registered 46 WASI Preview 1 functions                                   ║
║   • Instantiated the Bochs x86_64 emulator                                   ║
║   • Connected custom stdin/stdout/stderr providers                           ║
║   • Executed the _start function                                             ║
╚══════════════════════════════════════════════════════════════════════════════╝
```

## Custom I/O Providers

The key feature is custom `StdioSource` and `StdioSink` implementations:

```kotlin
val host = EmbedderHost {
    stdin = StdioSource.Provider { TerminalStdioSource(buffer) }
    stdout = StdioSink.Provider { TerminalStdioSink(buffer) }
    stderr = StdioSink.Provider { TerminalStdioSink(buffer) }
}
```

This allows connecting the WASM container's I/O to:
- Terminal UIs (Mosaic, Lanterna)
- Network streams
- File logging
- Inter-process communication

## Platform Support

| Platform | Runtime | Min Version |
|----------|---------|-------------|
| JVM | Chicory | Java 22 |
| Android | Chicory | API 28 |
| Android | Chasm | API 26 |

## License

Apache 2.0
