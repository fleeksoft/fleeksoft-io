// Kotlin Toolchain 0.15 links JS and WASI tests but has no test runner for either.
import assert from 'node:assert/strict'
import { closeSync, mkdtempSync, openSync, readFileSync, readdirSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { describe, it } from 'node:test'
import { WASI } from 'node:wasi'

const artifacts = new URL('../build/artifacts/CompiledWebArtifact/', import.meta.url)
const directories = readdirSync(artifacts)
const modules = suffix => directories.filter(d => d.endsWith(suffix)).map(d => d.slice(0, -suffix.length)).sort()
const js = modules('jsTestrelease')
const wasi = modules('wasmWasiTestdebug')
// Modules with common test sources.
const expected = ['charset', 'charset-ext', 'io', 'io-core', 'kotlinx-io', 'okio', 'uri']
assert.deepEqual(js, expected, 'Expected JS tests for every module with common tests')
assert.deepEqual(js, wasi, 'Expected matching JS and WASI test modules')

// kotlin.test recognizes the Jasmine API. Adapt it to Node's built-in runner.
Object.assign(globalThis, { describe, xdescribe: describe.skip, xit: it.skip })
for (const name of js) {
  let registrations = 0
  globalThis.it = (...args) => {
    registrations++
    return it(...args)
  }
  await import(new URL(`${name}jsTestrelease/kotlin-output/${name}_test.mjs`, artifacts))
  assert.ok(registrations > 0, `No JS tests registered for ${name}`)
}

for (const name of wasi) {
  it(`${name} WASI`, async t => {
    // Filesystem tests may only access this module's temporary working directory.
    const dir = mkdtempSync(join(tmpdir(), 'fleeksoft-wasi-'))
    const out = join(dir, 'results.log')
    const stdout = openSync(out, 'w')
    try {
      const wasi = new WASI({ version: 'preview1', preopens: { '.': dir }, stdout })
      const file = new URL(`${name}wasmWasiTestdebug/kotlin-output/${name}_test.wasm`, artifacts)
      const { instance } = await WebAssembly.instantiate(readFileSync(file), wasi.getImportObject())
      wasi.finalizeBindings(instance)
      instance.exports.startUnitTests()

      // Kotlin/WASI reports failed cases as TeamCity messages even on a zero exit code.
      const log = readFileSync(out, 'utf8')
      const finished = log.match(/##teamcity\[testFinished /g)?.length ?? 0
      const skipped = log.match(/##teamcity\[testIgnored /g)?.length ?? 0
      t.diagnostic(`${finished} tests finished, ${skipped} skipped`)
      assert.ok(finished > 0, 'No WASI tests ran')
      assert.equal(finished, log.match(/##teamcity\[testStarted /g)?.length)
      assert.doesNotMatch(log, /##teamcity\[testFailed /)
    } finally {
      closeSync(stdout)
      rmSync(dir, { recursive: true })
    }
  })
}
