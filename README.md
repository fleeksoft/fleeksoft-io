# Kotlin Multiplatform IO Library

A Kotlin Multiplatform (KMP) port of Java’s IO classes, bringing familiar IO operations to multiplatform projects—JVM, Android, iOS, macOS, Linux, Windows, Web, and beyond.


[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Licenses](https://img.shields.io/badge/licenses-see%20LICENSE.md-blue)](LICENSE.md)
[![Maven Central](https://img.shields.io/maven-central/v/com.fleeksoft.io/io.svg)](https://central.sonatype.com/artifact/com.fleeksoft.io/io)
---
## 🌐 Supported Platforms
![badge-jvm](http://img.shields.io/badge/platform-jvm-DB413D.svg?style=flat)
![badge-android](http://img.shields.io/badge/platform-android-6EDB8D.svg?style=flat)
![badge-ios](http://img.shields.io/badge/platform-ios-CDCDCD.svg?style=flat)
![badge-mac](http://img.shields.io/badge/platform-macos-111111.svg?style=flat)
![badge-tvos](http://img.shields.io/badge/platform-tvos-808080.svg?style=flat)
![badge-tvos](http://img.shields.io/badge/platform-watchos-808080.svg?style=flat)
![badge-linux](http://img.shields.io/badge/platform-linux-2D3F6C.svg?style=flat)
![badge-windows](http://img.shields.io/badge/platform-windows-4D76CD.svg?style=flat)
![badge-js](https://img.shields.io/badge/platform-js-F8DB5D.svg?style=flat)
![badge-wasm](https://img.shields.io/badge/platform-wasm-F8DB5D.svg?style=flat)

---

## ✨ Features

This library is organized into modular components for flexibility and clarity.

> **Note**
> Direct file read/write APIs are not included. For file operations, use this library in combination with `kotlinx-io` or `okio`, which support stream conversions.

---
### 🧱 Core Module (`com.fleeksoft.io:io-core`)

Core buffers plus the main stream/reader implementations and extensions.

- `Buffer`: Base container (like `java.nio.Buffer`)
- `ByteBuffer`, `CharBuffer`
- `ByteBufferFactory`, `CharBufferFactory`: Helper utilities to create buffers
- `InputStream`, `OutputStream`, `Reader`, `BufferedReader`
- `ByteArrayInputStream`, `ByteArrayOutputStream`, `BufferedInputStream`, `BufferedOutputStream`
- `FilterInputStream`, `FilterOutputStream`, `FilterReader`, `PushbackReader`
- `StringReader`, `CharArrayReader`
- `Closeable`, `Readable`, `Flushable`: Interfaces for IO components
- **Core Extensions**
  - `"Hello".byteInputStream()`, `"Hello".reader()`
  - `byteArray.inputStream()`
  - `reader.buffered()`, `reader.readLines()`, `reader.readString(count)`

---

### 📦 IO Module (`com.fleeksoft.io:io`)

Charset-aware reader adapter and `InputStream` extensions.

- `InputStreamReader`
- **Charset Support**  [CharsetsReadme.md](CharsetsReadme.md)
- **Stream Extensions**
  ```kotlin
  val byteArrayInputStream: ByteArrayInputStream = "...".byteInputStream(Charsets.UTF8) 
  val inputStreamReader: InputStreamReader = inputStream.reader(Charsets.UTF8) // return InputStreamReader
  val bufferReader: BufferedReader = inputStream.bufferedReader(Charsets.UTF8) // return BufferedReader
  ```

---

---

### 🌐 URI Module (`com.fleeksoft.io:uri`)

Multiplatform-safe version of `java.net.URI`.

- `URI`: Parse, resolve, normalize URIs
- `URIFactory`: Use this instead of `URI.create()`

---

### 🔌 kotlinx-io Integration (`com.fleeksoft.io:kotlinx-io`)

Interop for working with `kotlinx-io` streams:

- `Source.asInputStream(): InputStream`
- `RawSource.asInputStream(): InputStream`
- `InputStream.asSource(): RawSource`

---

### 🔌 Okio Integration (`com.fleeksoft.io:okio`)

Interop for Okio-powered IO:

- `Source.asInputStream(): InputStream`
- `InputStream.asSource(): Source`

---

### 🧬 Charset Modules

Support for standard and extended character sets:

- Standard: `com.fleeksoft.charset:charset:<version>`
- Extended: `com.fleeksoft.charset:charset-ext:<version>`

➡️ [More info](CharsetsReadme.md)

---

## 🛠 Installation

For a Kotlin Toolchain project, add the libraries you need to `module.yaml`.

```yaml
dependencies:
  - com.fleeksoft.io:io-core:<version>
  - com.fleeksoft.io:io:<version>
  - com.fleeksoft.io:kotlinx-io:<version>
  - com.fleeksoft.io:okio:<version>
```

For a Gradle project, use `build.gradle.kts`.

```kotlin
commonMain.dependencies {
    implementation("com.fleeksoft.io:io-core:<version>")
    implementation("com.fleeksoft.io:io:<version>")

    // Optional integrations
    implementation("com.fleeksoft.io:kotlinx-io:<version>")
    implementation("com.fleeksoft.io:okio:<version>")
}
```

Find the latest version here:
[![Maven Central](https://img.shields.io/maven-central/v/com.fleeksoft.io/io.svg)](https://central.sonatype.com/artifact/com.fleeksoft.io/io)
---

## 🚀 Usage Example

```kotlin
val str = "Hello, World!"
val byteArray = ByteArray(10)
val charArray = CharArray(10)

val byteArrayInputStream = str.byteInputStream()
val stringReader = str.reader()

val bufferedReader = stringReader.buffered()
val bufferedReader2 = byteArrayInputStream.bufferedReader()

val byteBuffer = ByteBufferFactory.wrap(byteArray)
val charBuffer = CharBufferFactory.wrap(charArray)
```

---

## Building and testing

Use the checked-in Kotlin Toolchain 0.15.0 launcher (`./kotlin` on macOS and Linux, `kotlin.bat` on Windows).
The [shared settings](common.module-template.yaml) pin Kotlin 2.4.21, JVM 17, Android SDK 36 and minimum Android API 21.
The [project file](project.yaml) lists the seven library modules.

On macOS with Xcode and the Android SDK installed, run the full build with `./kotlin build`.
Use `-p` to build or test an individual platform.

```sh
./kotlin show modules
./kotlin build -p jvm
./kotlin test -p jvm
./kotlin test -p android
./kotlin test -p android -v release
./kotlin test -p wasmJs
```

On Apple Silicon with an iOS simulator runtime and Rosetta installed, run the local suites together.
Specifying the platforms avoids a Kotlin Toolchain 0.15.0 issue where `./kotlin test` tries to run
tvOS and watchOS executables directly on macOS.

```sh
./kotlin test -p jvm -p android -p macosArm64 -p macosX64 -p iosSimulatorArm64 -p wasmJs
./kotlin test -p android -v release
```

Use `-p linuxX64` on Linux or `-p mingwX64` on Windows for native desktop tests.

For JavaScript and Wasm/WASI, build the test bundles and run them with Node.js 26.
The [Node runner](scripts/test-node.mjs) gives each WASI suite a temporary directory for its file tests.

```sh
./kotlin build -p js -v release
./kotlin build -p wasmWasi
node --test scripts/test-node.mjs
```

### Publishing to Maven Local

Run the following on macOS with Xcode and the Android SDK available to publish every library target and
verify the resulting files with the system Ruby.

```sh
./publishToMaven.sh
ruby scripts/verify-maven-local.rb
ruby scripts/verify-source-distribution.rb
```

`./publishToMaven.sh` publishes to Maven Local by default and selects a fresh build directory when
license or notice content changes. Use a checkout that preserves symbolic links so the license
and notice files resolve to the project originals. The verification script checks the
published POMs, source JARs and JVM and Android packages against those originals.

The source distribution check creates `build/distributions/fleeksoft-io-sources.tar.gz`
with the library sources, license files, build configuration, wrappers and scripts.
In a temporary copy, it compiles the Apache-licensed `StreamCoreExt.kt` and `StreamExt.kt`
as separate JVM and macOS arm64 modules against the public APIs. The published modules
keep their existing packages and dependencies.

For each release, run both checks from the same clean checkout used to build the binaries.
Distribute the matching source archive alongside the binaries. The per-module
`-sources.jar` files omit the project build scripts.

Six modules publish 23 platforms each. The Okio adapter
publishes 19 because it excludes the four Android Native architectures. Both Wasm/JS and Wasm/WASI
are included. Set the release version in [common.module-template.yaml](common.module-template.yaml).

## 🤝 Contributing

Contributions are welcome! Open an issue or submit a pull request to improve features,
fix bugs or enhance documentation. Keep upstream notices intact. When modifying an OpenJDK
library port, preserve its Classpath Exception on your changes and record the changes
and dates. Keep independently licensed extensions in separate files.

## 📄 Licenses

Independent Fleek Soft code and the Kotlin, kotlinx-io and Okio adaptations use Apache-2.0.
The `charset`, `charset-ext`, `io`, `io-core` and `uri` libraries also include OpenJDK ports
under GPLv2 only with the Classpath Exception. Fleek Soft extends the exception to its
own modifications of those ports as described in [LICENSE.md](LICENSE.md#classpath-exception-for-the-kotlin-ports).
The Unicode character data in `io-core` uses Unicode License v3.
The GPLv2-only OpenJDK tests and MIT-licensed jsoup tests are excluded
from publications. See [LICENSE.md](LICENSE.md) for the terms and [NOTICE](NOTICE) for attribution.

Each module ships license and notice files under `commonMain/` in its `-sources.jar` and under
`META-INF/fleeksoft/<module>/` in its JVM JAR and the JAR inside its Android AAR.
For Native, JS and Wasm, use the source JAR alongside the KLIB.
