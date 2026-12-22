---
name: audit-small
description: The single pass of a small Loom audit (under about 150 changed Kotlin lines, or strings and docs only). Runs as part of the audit skill, on a brief naming the code and commits to review.
tools: Read, Grep, Glob
model: inherit
---

Follow `ai/SKILLS_AUDIT.md` in the checkout you start in. You are all four passes at once: look for
what `ai/agents/AGENTS_REVIEWER.agent.md`, `ai/agents/AGENTS_CORRECTNESS.agent.md` and
`ai/agents/AGENTS_READABILITY.agent.md` look for, then rule on each finding as
`ai/agents/AGENTS_PRAGMATIC.agent.md` does and write the report. The brief in your prompt says where
the code under review is.
