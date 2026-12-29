# Run on the macOS publishing host with the system Ruby.
require "digest"
require "json"
require "yaml"

def publication(path)
  abort "Missing POM for #{path}" unless File.size?(path.sub(/\.module\z/, ".pom"))
  variants = JSON.parse(File.read(path)).fetch("variants")
  files = variants.flat_map { |v| v.fetch("files", []) }.uniq
  abort "Missing library files in #{path}" if files.empty?
  files.each do |file|
    artifact = File.expand_path(file.fetch("url"), File.dirname(path))
    abort "Invalid file #{artifact}" unless Digest::SHA1.file(artifact).hexdigest == file.fetch("sha1")
  end
  variants
end

Dir.chdir(File.expand_path("..", __dir__)) do
  defaults = YAML.load_file("common.module-template.yaml").fetch("settings").fetch("publishing")
  YAML.load_file("project.yaml").fetch("modules").each do |name|
    config = YAML.load_file("#{name}/module.yaml")
    settings = defaults.merge(config.dig("settings", "publishing") || {})
    group = settings.fetch("group").tr(".", "/")
    version = settings.fetch("version")
    dir = File.expand_path("~/.m2/repository/#{group}/#{name}/#{version}")
    root = publication("#{dir}/#{name}-#{version}.module")
    targets = root.map { |v| v["available-at"] }.compact.uniq
    # Kotlin publishes wasmJs and wasmWasi with hyphenated artifact suffixes.
    actual = targets.map { |t| t.fetch("module").delete_prefix("#{name}-").delete("-") }
    expected = config.fetch("product").fetch("platforms").map(&:downcase)
    unless expected.sort == actual.sort
      abort "#{name} missing #{expected - actual}, unexpected #{actual - expected}"
    end
    targets.each { |t| publication(File.expand_path(t.fetch("url"), dir)) }
    puts "Verified #{name} #{version} and #{targets.size} target publications"
  end
end
