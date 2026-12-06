## Resilient Task Execution Protocol (RTEP)

For large or multi-step work, follow [docs/AGENT_OPERATIONS.md](docs/AGENT_OPERATIONS.md) and [.github/skills/github-project-phase-delivery/SKILL.md](.github/skills/github-project-phase-delivery/SKILL.md).

Non-negotiable summary:
- Do not reduce scope, omit validation, or stop useful work to shorten chat output.
- Keep chat reports concise; store detailed evidence and recovery state in Git.
- Checkpoint at meaningful task boundaries, not after every tool call.
- Resume only from verified repository/CI state; never imply background work continued after disconnect.
- Continue after a checkpoint unless the user asks to stop or a genuine blocker requires a decision.
- Repository files are the durable project source of truth; ChatGPT account Memory is not a substitute.

The Skill inventory and discovery procedure are maintained in [.github/skills/README.md](.github/skills/README.md).