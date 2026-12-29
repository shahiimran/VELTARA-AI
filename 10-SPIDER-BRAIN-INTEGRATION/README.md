# SPIDER AI Brain integration

SPIDER AI Brain is a separate intended core intelligence project. VELTARA should not assume it already exists, expose imaginary features or rename it.

## Provider interface (conceptual)
```python
class ModelProvider:
    async def capabilities(self): ...
    async def stream_chat(self, request): ...
    async def plan_task(self, request): ...
```
Capabilities indicate text, image, streaming, planning and supported context. VELTARA's agent and approval gate remain independent of the model. Model suggestions cannot invoke tools directly.

## Phases
1. Develop against a documented compatible provider or explicit mock used for UI tests.
2. Define SPIDER protocol only after obtaining its verified source/API and capabilities.
3. Implement isolated adapter with timeouts, streaming cancellation, authentication and structured error conversion.
4. Contract tests against mock and actual SPIDER endpoint when available.
5. Optional fallback to a user-authorized provider; tell user when a provider changes; do not silently send data elsewhere.

## Model ownership
Training a ChatGPT-scale foundation model from scratch is not realistic on a phone. Own the product orchestration, UI, memory and tool framework first. Later investigate appropriate licensed local model options or independent model research with realistic compute and evaluation. No proprietary model cloning or reverse engineering.
