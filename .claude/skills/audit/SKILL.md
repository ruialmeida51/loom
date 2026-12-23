---
name: audit
description: Audit a Loom change with patterns, correctness and readability finders and a pragmatic reviewer, or one combined pass for a small change. Use when asked to audit or review a PR, branch or the current diff in this repo, and for the final audit after implementing a change. Takes a PR number, a branch name, or nothing for the current diff.
---

# Audit a change

[`ai/SKILLS_AUDIT.md`](../../../ai/SKILLS_AUDIT.md) is the procedure. Read it and follow it; this file only maps it onto Claude Code.

1. **Prepare the target.** Use the session's scratchpad for `<temp>` when there is one.
2. **Size.** A small change (see the procedure) gets one `audit-small` agent with the brief, then skip to Report.
3. **Find.** Launch the `audit-patterns`, `audit-correctness` and `audit-readability` agents in one message with the same brief, and wait for all three.
4. **Rule.** Launch the `audit-pragmatic` agent with the brief and all three finders' complete reports.

   If these agents are unavailable because the session started outside this repo, launch fresh general-purpose agents instead, point each at its `ai/agents/` file, and tell them not to modify anything.
5. **Report** in the terminal. Do not post to the PR or change code unless asked.
6. **Clean up** the temporary worktree.
