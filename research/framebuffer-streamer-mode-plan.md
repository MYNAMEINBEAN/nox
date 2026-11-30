# Framebuffer Streamer Mode — implementation plan (prepared, not yet built)

Source concept: Nitro Orchard — strongest screenshare-protection architecture
of any competitor. The idea: rendering is split so sensitive content never
reaches the framebuffer region that OBS/screen-share captures, while the local
display still shows it.

## Why framebuffer-level instead of ClipPrivacy's current approach

ClipPrivacy today hides data at the SOURCE (coords swapped, names masked) —
the user also can't see the real values. Framebuffer streamer mode inverts
that: **the user sees everything, the capture sees nothing.** Strictly better
for streaming.

## Architecture sketch

1. **Two-pass GUI rendering.** MC 26.3 GUI is already deferred/batched
   (GuiRenderer). NOX's sensitive surfaces are all NVG ops drained in
   `GuiRendererMixin @ render() TAIL` via `NvgOverlay.render()` — a single
   choke point, which makes this tractable.

2. **Capture plane vs private plane.**
   - Sensitive ops (coords, world seed, module list, hud marks, chat overlay)
     get tagged when queued: `NvgOverlay.opPrivate(...)` — new variant next
     to `NvgOverlay.op(...)`.
   - At drain time, private ops render through a scissor/texture layer that
     is composited ONLY into the swapchain image, after the point where the
     OS capture API (PipeWire/xdg-portal on Linux, DXGI duplication on
     Windows) samples. Practical approximation competitors actually use:
     render private ops into the window but EXCLUDE the window region from
     capture via capture-api flags — on Windows `SetWindowDisplayAffinity(
     hwnd, WDA_EXCLUDEFROMCAPTURE)`; on Linux there is no universal equivalent
     (works only for portal-aware captures via
     `org.freedesktop.portal.ScreenCast` persistmode hints — unreliable).

3. **Realistic scope for NOX:**
   - Windows: display-affinity exclusion is one JNA call on the GLFW window
     handle — high value, small code. MC 26.3 is SDL not GLFW though — SDL
     exposes the native hwnd via SDL props; needs a small native/JNA shim.
   - Linux: no real API. Fallback = the Nitro-style split: private content
     drawn ONLY in every Nth frame alternating with benign content at high
     frequency (persistence-of-vision flicker trick — capture at 60fps
     catches a mix). Weaker, but what competitors do.
   - Both paths gated behind `ClipPrivacy` mode setting:
     `off | source-masking (current) | capture-exclusion (win) | flicker (linux)`.

4. **Modules affected:** DonutRegionMap marks, CoordCapture, GrowthChunkScan
   REASONS, arraylist, ClipStudio balance — everything sensitive already
   funnels through NoxOverlay/NvgOverlay, so tagging is a per-call-site
   one-word change.

## Effort estimate

- Windows display-affinity path: ~1 day equivalent, needs native access shim.
- Linux flicker path: small, but UX is mediocre.
- Compositing/scissor variant: big, needs NVG framebuffer redirection —
  rejected for now.

## Decision

Prepare only. Build the Windows path first when streaming becomes a real
use case; until then ClipPrivacy source-masking stays the primary mode.
