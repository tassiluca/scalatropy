# Agents instructions

`ScalaTropy` is a new framework for typed multiparty programming written in Scala 3.

## Project structure

The project is organized into three main modules:

- `core/` is the foundational module of the framework, which contains the multiparty language definitions, its library, peers types, network abstractions, and deployment DSL. It should always be technologically agnostic w.r.t. underlying network technologies or protocols and their liberaries. All other modules depend on this. This is the only cross-platform module of the project.
- `distributed/` builds upon the `core/` module providing concrete implementations of the distributed network abstractions;
- `examples/` showcase the usage of the framework in various scenarios.

## Commands

Mill is the chosen build tool for the project.
Always use repository-defined Mill commands from the repository root, instead of relying on ad hoc shell commands.

The final validation step of the project must be executed compiling and checking linting the code with the following command:

```bash
./mill __.compile && __.fix --check && ./mill mill.scalalib.scalafmt/checkFormatAll && ./mill __.test
```

If this fails, keep fixing and rerun it until it passes.

To format before the final validation run `./mill __.fix && ./mill mill.scalalib.scalafmt/scalafmt`.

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
