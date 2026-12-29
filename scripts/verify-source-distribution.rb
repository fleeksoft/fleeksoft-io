# Run on the same macOS host as the Maven Local checks.
require "fileutils"
require "tmpdir"

def extract_extension(owner, file, target, dependencies)
  source = "#{owner}/src/com/fleeksoft/io/#{file}"
  abort "Check Apache attribution in #{source}" unless File.read(source).include?("SPDX-License-Identifier: Apache-2.0")
  FileUtils.mkdir_p("#{target}/src")
  FileUtils.mv(source, "#{target}/src/")
  File.write("#{target}/module.yaml", <<~YAML)
    product:
      type: kmp/lib
      platforms: [jvm, macosArm64]
    description: Separate compilation check for #{file}
    apply: [//common.module-template.yaml]
    dependencies: [#{dependencies.map { |name| "//#{name}" }.join(", ")}]
  YAML
end

Dir.chdir(File.expand_path("..", __dir__)) do
  # Include the build inputs and license links, excluding caches and local configuration.
  inputs = %w[kotlin kotlin.bat publishToMaven.sh libs.versions.toml project.yaml LICENSE-APACHE.txt LICENSE.md NOTICE]
  inputs += Dir.glob(%w[
    *.module-template.yaml README.md CharsetsReadme.md *CHARSETS.md scripts/*.rb scripts/*.mjs
    */module.yaml */NOTICE */src*/**/*.kt */test*/**/*.kt
    */src/LICENSE* */src/NOTICE */resources/**/LICENSE* */resources/**/NOTICE
  ])
  output = File.expand_path("build/distributions/fleeksoft-io-sources.tar.gz")
  Dir.mktmpdir("fleeksoft-io-") do |tmp|
    tree = File.join(tmp, "fleeksoft-io")
    inputs.each do |file|
      path = File.join(tree, file)
      FileUtils.mkdir_p(File.dirname(path))
      FileUtils.copy_entry(file, path)
    end
    archive = File.join(tmp, "sources.tar.gz")
    # Exclude macOS resource forks and extended attributes from the distribution.
    system({ "COPYFILE_DISABLE" => "1" }, "tar", "--no-xattrs", "-czf", archive, "-C", tmp, "fleeksoft-io") ||
      abort("Cannot create source archive")

    # Only the temporary copy changes. Compile the Apache extensions as downstream
    # modules so the ports cannot depend on them or give them access to internals.
    Dir.chdir(tree) do
      extract_extension("io-core", "StreamCoreExt.kt", "core-extensions", %w[io-core])
      extract_extension("io", "StreamExt.kt", "io-extensions", %w[io charset io-core core-extensions])
      File.write("project.yaml", "modules: [io-core, charset, io, core-extensions, io-extensions]\n")
      system("./kotlin", "build", "-m", "io-extensions", "-p", "jvm", "-p", "macosArm64") ||
        abort("Stream extension isolation check failed")
    end
    FileUtils.mkdir_p(File.dirname(output))
    FileUtils.mv(archive, output)
    puts "Verified independent stream extensions and created #{output}"
  end
end
