# Skill: audit a change

> Passes: [Patterns](./agents/AGENTS_REVIEWER.agent.md) · [Correctness](./agents/AGENTS_CORRECTNESS.agent.md) · [Readability](./agents/AGENTS_READABILITY.agent.md) · [Pragmatic](./agents/AGENTS_PRAGMATIC.agent.md)

Adapted from Plannot's `ai/SKILLS_AUDIT.md`. Three finders report what they can show, then a
pragmatic reviewer rules on each finding. Finding and ruling are separate passes because LLM
reviewers often reject correct code, and being asked for fixes makes that worse
([Jin & Chen, 2026](https://arxiv.org/abs/2603.00539)). Finders give evidence only, and a fix is
written only for a finding that survives.

An audit someone asks for reports and leaves the code alone. The audit that ends an implementation
is different: its author fixes what survives and runs it again on the final diff.

## 1. Prepare the target

| Target | Head |
|---|---|
| PR number | `git fetch --no-tags origin pull/<n>/head`, then `FETCH_HEAD` |
| Branch | That branch |
| Nothing | The working tree, including uncommitted changes |

The base is the merge-base with a freshly fetched default branch, or the parent branch in a stack.

Never switch the developer's checkout. Read a PR or branch from a temporary detached worktree
(`git worktree add --detach <temp>/tree <head>`) and remove it when the audit ends. Write the diff
to `<temp>/audit.diff`.

Run `./gradlew detekt` and `python3 tools/audit_project.py` on the head. They check the rules a tool
can. Their findings go into the report as they are, and no pass re-checks those rules.

Every pass gets the same brief: where the code is, the base and head commits, where the diff is, and
the PR description if there is one. Rules and agent definitions come from the checkout running the
audit; only the code comes from the target.

### Size

Count the changed lines in `.kt`, `.sql` and `.ts` files. Under about 150, or when only strings,
docs or resources change, the audit is **small**: one combined pass reads all four agent
definitions, finds, rules and writes the fixes itself. Anything larger runs the four passes below.

## 2. Find

Run the three finders independently, each starting clean. None sees another's output or the
conversation that wrote the code. Without separate agents, run them one after another yourself.

| Pass | Looks for | Evidence |
|---|---|---|
| [Patterns](./agents/AGENTS_REVIEWER.agent.md) | Breaks from Loom's architecture, style and design language | The rule, by document and section |
| [Correctness](./agents/AGENTS_CORRECTNESS.agent.md) | Wrong behaviour, in the diff or in what depends on it | A reachable trigger and its wrong outcome |
| [Readability](./agents/AGENTS_READABILITY.agent.md) | Code a reader can't follow in one pass, unclear names, machinery nothing needs | The line, what a reader trips on, the plainer shape |

One record per finding:

`path:line | category | proposed severity | problem in one sentence | evidence`

No fixes at this stage. Finding nothing is a valid result.

- **blocking:** correctness or security bug, broken build, or a hard boundary crossed.
- **should-fix:** material inconsistency, missing handling or avoidable complexity.
- **nit:** small readability or maintenance improvement.

## 3. Rule

The [pragmatic reviewer](./agents/AGENTS_PRAGMATIC.agent.md) starts clean and receives the brief and
all three finders' records. It rules on every finding, challenges the change itself, and writes the
fix for each finding that survives.

## 4. Report

1. **Verdict:** `pass`, `pass with remaining findings` or `needs revision`. A blocking finding means
   `needs revision`, and one under objection still counts until the developer rules on it.
2. **Findings** by severity, each with its fix.
3. **Your call:** hard-rule findings the pragmatic reviewer objects to, and anything that contradicts
   a documented decision, with both sides.
4. **Dropped:** one line per dropped finding and why.
5. **Legacy:** unrelated issues, kept apart from this change.
6. **Validation limits:** the checks actually run and the device and iOS checks still pending. A
   preview is not a device check, and a mock response does not prove backend policy.

## 5. Merge without a human reviewer

Nobody else reads most Loom changes, so when the owner has allowed merging, the audit is the review.
Merge only when all of these hold:

- Every blocking and should-fix finding that survived is fixed. None is carried over as a follow-up.
- The audit ran again on the final diff and its verdict is `pass`. Only nits may remain.
- Each pull request of a stack was audited against its parent branch, never only as one large diff.
- A change to a policy, grant or `SECURITY DEFINER` function had the four separate passes, whatever
  its size.
- CI is green on the exact commit being merged.
- Every migration the change needs is applied to the hosted project, because a merge to `main` sends
  a build to testers.
- Nothing is left under **Your call**. Those findings wait for the owner.

## 6. Record rejected findings

When the developer rejects a finding, find out why and propose a one-line edit where it belongs.
There is no separate ledger, because a second home for rules drifts.

| Why it was rejected | Where it goes |
|---|---|
| The audit judged badly | The relevant agent definition in `ai/agents/` |
| A convention needed clarifying | AGENTS.md or the matching `ai/PATTERNS_*` guide |
| A decision about specific code | KDoc at the code, or `docs/architecture.md` if it is durable |
