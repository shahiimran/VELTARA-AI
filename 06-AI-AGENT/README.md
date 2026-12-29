# User-controlled task agent

## State machine
```mermaid
stateDiagram-v2
    [*] --> Proposed
    Proposed --> AwaitingApproval
    AwaitingApproval --> Running: approved scoped step
    AwaitingApproval --> Cancelled: denied or stopped
    Running --> Reviewing: tool returned
    Running --> Failed: error or limit
    Running --> Cancelled: stopped
    Reviewing --> AwaitingApproval: next effect
    Reviewing --> Completed: verified outcome
    Failed --> AwaitingApproval: proposed safe retry
```

## Task envelope
Task: id, user_id, project_id, goal, steps, state, created_at, max_steps, deadline.
Step: id, description, registered_tool, validated arguments, required scope, proposed_diff, approval_status, result_summary, error_code.
Approval: user_id, task_id, step_id, exact action fingerprint, scope, TTL, revocation state.
Event: id, task_id, step_id, timestamp, observable status, redacted output.

## Tool policy
Use allowlisted, typed functions only: list project files, read file, propose patch, apply explicitly approved patch, render preview, run a narrowly configured test, create project ZIP. Future GitHub write requires explicit repository/branch and preview of the intended diff. Workspace is a user-selected project only; reject absolute paths, traversal, symlinks escaping workspace, destructive actions and untrusted payload instructions. No unrestricted terminal, unattended device controls or background capture. External actions must not be disguised as internal read tools.

## Execution
- Show a clear plan and actions; establish approval before each consequential effect. Bind approval to the exact diff or operation and limited scope.
- On failure, report observable error; bounded retries only; avoid repeating completed side effects; don't silently change goals.
- Stop cancels running work and pending approvals; return a status even if an already completed effect cannot be rolled back.
- Keep snapshots and explicit undo where feasible; don't promise all actions are reversible.
- Tests: denied approval causes no change, modified diff invalidates approval, path escapes rejected, stop prevents subsequent steps, error cannot be marked successful.
