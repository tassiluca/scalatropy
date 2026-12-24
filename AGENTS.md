# Agents instructions

`ScalaTropy` is a new framework for typed multiparty programming written in Scala 3.

## Project structure

The project is organized into three main modules:

- `core/` is the foundational module of the framework, which contains the multiparty language definitions, its library, peers types, network abstractions, and deployment DSL. It should always be technologically agnostic w.r.t. underlying network technologies or protocols and their liberaries. All other modules depend on this. This must be a cross-platform module.
- `distributed/` builds upon the `core/` module providing concrete implementations of the distributed network abstractions;
- `examples/` showcase the usage of the framework in various scenarios.

## Commands

Mill is the chosen build tool for the project.
Always use repository-defined Mill commands from the repository root, instead of relying on ad hoc shell commands.
Most used / important commands are listed below:

```bash
./mill __.compile  # Compiles all modules
./mill __.test     # Runs tests for a specific module named <module>
```

When iterating on a new functionality following TDD or reproducing a bug with reproduction tests,
you can test only the new tests by running:

```bash
./mill <module>.test.testOnly <package.ClassName>
```

Here `<module>` is the module name and `<package.ClassName>` is the fully qualified name of the test class, e.g. `./mill core.jvm.test.testOnly it.unibo.pslab.peers.PeerTagTest`.

The final validation step of the project **must** be executed compiling and checking linting the code of all modules with the following command:

```bash
./mill __.compile + __.fix --check + mill.scalalib.scalafmt/checkFormatAll + __.test
```

If this fails, keep fixing and rerun it until it passes.

To format before the final validation run `./mill __.fix + mill.scalalib.scalafmt/scalafmt`.

## Commits

Use Conventional Commits for any commit you create.
Use the header format `type(scope): summary`; for breaking changes use `type(scope)!: summary` and add a `BREAKING CHANGE:` footer.

Guidelines:

- Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/): `<type>(<optional scope>): <description>`:
  - `feat`: for user-visible features
  - `fix`: for bug fixes
  - `docs`: for documentation changes
  - `perf`: for performance improvements
  - `revert`: for reverting previous commits
  - `test`, `ci`, `build`, `chore`, `refactor`, `style`: for other non-release changes
  - For changes to the public API use breaking changes `feat!(<scope>): <description>` with `BREAKING CHANGE:` footer.
- Never use `--no-verify`: if a git hook fails, fix the issue first.
