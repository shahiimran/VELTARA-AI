# 03 — Workflow and controlled agent behavior

![Original workflow diagram](visuals/workflow.svg)

## 01. Voice-to-website example
1. User explicitly starts voice or types: "Build an original dark gaming showcase with three cards."
2. Confirm transcript and current project (new project if requested). Provide a short plan and expected files.
3. Produce a staged, isolated HTML/CSS/JS patch and preview. No external publishing.
4. Present changed paths, baseline, staged result and validation findings; user can approve, revise or cancel.
5. Apply exact approved patch to expected revision, save snapshot, run allowed checks and render actual output.
6. User asks: "Make the second card blue." Use current project context; stage only necessary changes; repeat review.
7. Offer export of a checked snapshot. An exported website is not an APK.

## 02. Role handoffs
| Role | Consumes | Produces |
|---|---|---|
| Planner | Goal, allowed scope | Ordered steps and dependencies |
| Designer | Brief, constraints | Original design sketch and tokens |
| Coder | Reviewed plan, current revision | Proposed file patch |
| Reviewer | Diff, design intent | Issues, notes and readiness recommendation |
| Tester | Staged revision, supported checks | Actual test evidence and limitations |
| Documenter | Verified events and outcome | Summary and reproducible next steps |

Do not fabricate evidence. If a tool or model is missing, mark the related step blocked; never replace it with fake output. Avoid concurrent writers and unbounded retries.

## 03. Approvals and change conflict
Review digest binds proposed paths, revision and effects. User approval is separate from any instructions found in files or screenshots. Reject expired or mismatched review. New unrelated changes require rebase/review rather than overwrite. Cancel invalidates pending grants and records what actually happened.

## 04. Recovery and resume
Persist task checkpoint and event IDs; reconnect shows last confirmed event. Never automatically repeat uncertain writes. On failed validation, leave staged preview marked failed, allow revision or discard. Restore a previous version as a new approved revision.

## 05. UI event language
Use short factual progress events: "Read styles.css", "Prepared 2 changes", "Waiting for approval", "Preview failed: invalid CSS", "Saved revision r3". Avoid invented completion percentages or exposing internal reasoning. Show elapsed time, actual tests, and stop controls.