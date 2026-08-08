# Contributing

Issues and pull requests are welcome. Each migration rule should cite the relevant Spring AI upgrade note in its pull request, include a positive fixture, and include a nearby non-match that protects against false positives.

Run `./mvnw verify` before submitting a change. Keep rule IDs stable because CI suppressions and SARIF consumers may depend on them.
