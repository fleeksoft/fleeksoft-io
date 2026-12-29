# Run on the macOS publishing host with the system Ruby.
require "digest"
require "json"
require "open3"
require "rexml/document"
require "tempfile"
require "yaml"

APACHE = ["Apache-2.0", "https://opensource.org/licenses/Apache-2.0"]
OPENJDK = ["GPL-2.0-only WITH Classpath-exception-2.0", "https://github.com/openjdk/jdk/blob/master/LICENSE"]
UNICODE = ["Unicode-3.0", "https://spdx.org/licenses/Unicode-3.0.html"]

# Derive the expected modules from the source headers independently of the POM templates.
def openjdk_modules
  notices = Hash.new { |h, path| h[path] = [] }
  copyright = nil
  File.foreach("NOTICE", chomp: true) do |line|
    copyright = line if line.start_with?("Copyright (c)") && line.include?("Oracle")
    notices[line.strip] << copyright if line.start_with?("  ") && line.end_with?(".kt")
  end
  modules = []
  Dir.glob("*/{src,test}*/**/*.kt").each do |file|
    source = File.read(file)
    next unless source.include?("GNU General Public License")
    # One Kotlin file can contain ports from several OpenJDK files.
    expected = source.scan(/Copyright \(c\).*Oracle.*$/)
    if expected.empty? || notices.delete(file)&.sort != expected.sort
      abort "Check Oracle attribution for #{file} in NOTICE"
    end
    name, source_set = file.split("/")
    test = source_set.start_with?("test")
    exceptions = source.scan('subject to the "Classpath" exception').size
    abort "Review license for #{file}" unless exceptions == (test ? 0 : expected.size)
    modules << name unless test
  end
  abort "Stale entries in NOTICE: #{notices.keys}" unless notices.empty?
  modules.uniq
end

def extract(archive, entry)
  bytes, status = Open3.capture2("unzip", "-p", archive, entry, binmode: true)
  abort "Missing #{entry} in #{archive}" unless status.success?
  bytes
end

def verify_notices(archive, directory, files)
  files.each do |file|
    entry = "#{directory}/#{File.basename(file)}"
    abort "Incorrect #{entry} in #{archive}" unless extract(archive, entry) == File.binread(file)
  end
end

def publication(path, name, openjdk)
  pom = path.sub(/\.module\z/, ".pom")
  abort "Missing POM for #{path}" unless File.size?(pom)
  licenses = REXML::Document.new(File.read(pom)).elements.to_a("project/licenses/license").map do |license|
    [license.text("name"), license.text("url")]
  end
  expected = openjdk ? [APACHE, OPENJDK] : [APACHE]
  expected << UNICODE if name == "io-core"
  abort "Wrong licenses in #{pom}: #{licenses.inspect}" unless licenses.sort == expected.sort

  variants = JSON.parse(File.read(path)).fetch("variants")
  files = variants.flat_map { |v| v.fetch("files", []) }.uniq
  abort "Missing library files in #{path}" if files.empty?
  artifacts = files.map do |file|
    artifact = File.expand_path(file.fetch("url"), File.dirname(path))
    abort "Invalid file #{artifact}" unless Digest::SHA1.file(artifact).hexdigest == file.fetch("sha1")
    artifact
  end
  notices = openjdk ? %w[LICENSE-APACHE.txt LICENSE.md NOTICE] : ["LICENSE-APACHE.txt", "#{name}/NOTICE"]
  sources = artifacts.find { |a| a.end_with?("-sources.jar") }
  abort "Missing sources in #{path}" unless sources
  verify_notices(sources, "commonMain", notices)
  directory = "META-INF/fleeksoft/#{name}"
  if File.basename(path).start_with?("#{name}-jvm-")
    verify_notices(path.sub(/\.module\z/, ".jar"), directory, notices)
  elsif (aar = artifacts.find { |a| a.end_with?(".aar") })
    Tempfile.create(["#{name}-android", ".jar"]) do |jar|
      jar.binmode
      jar.write(extract(aar, "libs/#{name}-jvm.jar"))
      jar.close
      verify_notices(jar.path, directory, notices)
    end
  end
  variants
end

repository = File.expand_path(ARGV.fetch(0, "~/.m2/repository"))
Dir.chdir(File.expand_path("..", __dir__)) do
  modules_with_openjdk = openjdk_modules
  defaults = YAML.load_file("common.module-template.yaml").fetch("settings").fetch("publishing")
  YAML.load_file("project.yaml").fetch("modules").each do |name|
    config = YAML.load_file("#{name}/module.yaml")
    settings = defaults.merge(config.dig("settings", "publishing") || {})
    group = settings.fetch("group").tr(".", "/")
    version = settings.fetch("version")
    dir = "#{repository}/#{group}/#{name}/#{version}"
    openjdk = modules_with_openjdk.include?(name)
    root = publication("#{dir}/#{name}-#{version}.module", name, openjdk)
    targets = root.map { |v| v["available-at"] }.compact.uniq
    # Kotlin publishes wasmJs and wasmWasi with hyphenated artifact suffixes.
    actual = targets.map { |t| t.fetch("module").delete_prefix("#{name}-").delete("-") }
    expected = config.fetch("product").fetch("platforms").map(&:downcase)
    unless expected.sort == actual.sort
      abort "#{name} missing #{expected - actual}, unexpected #{actual - expected}"
    end
    targets.each { |t| publication(File.expand_path(t.fetch("url"), dir), name, openjdk) }
    puts "Verified #{name} #{version} and #{targets.size} target publications"
  end
end
