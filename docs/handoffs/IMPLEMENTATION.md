# Implementation handoff

## Spaces #147 · 2026-12-08

The ordinary Android beta is **0.1.172**, built from `2283f4193`. The
download page, update manifest and complete public APK were verified after
publication. The established signing certificate and previous 0.1.142 rollback
artifact remain available. Signed cold installs and upgrades from 0.1.139 and
0.1.142 preserved existing work on Android 10 and 17. [Ordinary beta](https://davidengelen.nl/redsquare/)

The complete native suites verified 928 test identities on Android 10 and 929 on
Android 17. Both original workflow results report the known public Registry
failure, which the owner explicitly excluded from the release decision. Chat,
Wallet, the rest of the Social suite and their recovery checks completed. The
test source differs from the signed product only in the two test observers.
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/48147995479) ·
[Android 17](https://github.com/robelene112/redsquare-android/actions/runs/48161693838)

Spaces reuses antialiased icon rasters across routes and returns. The exact
frozen scale run passed with 4.01% warm budget misses, a 647 ms maximum frame
and 49 ms p95 reaction feedback. All seven geometry windows and 100 lifecycle
cycles matched. An additional full run on the same product missed the warm
target at 8.71%, with complete geometry and a 598 ms maximum frame. Repeat
measurements on the same emulator showed substantial variation even with
identical APK bytes. Physical-device performance remains unverified.
[Frozen pass](https://github.com/robelene112/redsquare-android/actions/runs/48141614655) ·
[Later measurement](https://github.com/robelene112/redsquare-android/actions/runs/48147761494)

## Spaces #147 beta status on 2026-11-29

The complete Android 10 and Android 17 functional regressions passed for the
same application code. The original Android 10 Chat run reached its job deadline
while collecting Fileshare evidence. The revised Android 10 runner bounds
individual notification commands and records their result. Its full rerun
verified 922 test identities. Android 17 verified 923. The only source
difference between the two successful revisions is the Fileshare test harness.
Both suites verified wallet import, Store rental payments and photo selection
through Activity rotation. [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/46210429374) ·
[Android 17](https://github.com/robelene112/redsquare-android/actions/runs/46200894062)

The exact Android 17 app revision `cca43d802` missed the frozen Spaces scale
limits. Of 742 expected swipe frames, 100 arrived late and nine were missing.
The cold-start maximum was 779.1 ms in HWUI and 778.3 ms in the native display
trace. Scroll displacement, reaction feedback and bounded lifecycle checks
passed. The paired reaction-projection experiment improved warm scrolling
slightly and regressed cold startup in reverse order, so the candidate uses
the original projection. [Frozen scale run](https://github.com/robelene112/redsquare-android/actions/runs/46203871271) ·
[Reverse diagnostic](https://github.com/robelene112/redsquare-android/actions/runs/46211214222)

The next ordinary signed beta remains blocked by scale qualification and the
subsequent exact signed update proofs. The current public beta is 0.1.142.
On the VPS, run the Android emulators on GitHub and keep one local build
container at a time within the checked-in RAM limit. Put bounded temporary
analysis on the separate disk and retain one verified copy of each necessary
original. [Release and resource workflow](../WORKFLOW.md) ·
[Frozen quality plan](../quality/SPACES_QUALITY_PLAN.md)

## Accepted #140, continue #141

Android 10 run 45495990945 and Android 17 run 45495174950 both pass three
native conversation phases at `78a2b6a70`, with 254 core and 200 service tests
passing in each run. The latest native recordings keep the edit text and Send
visible, retain the affected reply through pinning and reopen the exact reply
with its parent and draft. The recycled reaction sheet shows the Android
selection and count before dismissal. Ordinary unread uses a dot, personal
unread shows a number, reading clears the indicators, and Silent survives
Activity recreation.

Android 17 process run 45488826281 at `2fd854202` passed real force-stop and
recovery across PIDs 3089 and 5721. The independent peer saw two submissions
of the same signed original, accepted one message, and received no copies of
the unsent draft. Three unobscured checkpoints retain the exact reading pixel.
See the [acceptance record](../evidence/ticket140/final-acceptance.json) for
exact provenance, retained failures and scope.

Continue #141 through #147 one at a time. #141 covers legacy Chat E2E
compatibility, device keys and guided recovery. The public beta and production
node/provider state remain at their prior deployed versions.

## In-progress #140 personal activity and Android verification

Personal unread counts and ordinary unread dots are now separate in My Spaces
and the channel switcher. The receiving client derives mentions from exact wallet
references and replies from the authenticated thread parent. It evaluates group
alert authority at message acceptance and keeps channel and thread read markers
separate. The background reader advances bounded pages without moving the
conversation or replacing its draft. A negative top-level unread count does not
stand in for an incomplete thread count.

Six affected service tests passed, covering the local settings on pending Space
creation, public and private attention, deletion, partial-read state and late
history keys. The earlier three local index tests also passed. The app, Android
instrumentation and owned host fixture compiled. Android verification is still
required before closing #140.

Run 45461322104 stopped at the disabled Invite people control. Run 45461618392
caught a genuine viewport regression when Back to latest messages appeared and
clipped the previously visible message. The first fix waits for the invitation
controls to become enabled. The second keeps the return action present whenever
the reader scrolls away from the latest messages, then flags new activity without
changing the reading area's size. The Android 10 test still requires the same
message and exact prior reading pixel. Runs 45463903875 and 45464896479 with
unread enabled timed out before the row disposal or the exact Android consumption
witness, respectively. Foreground publication now runs first, then at most one
Space/channel gets background attention work per cycle. Replayed accepted
messages leave the existing projection valid. The six affected service cases
passed again after the priority and replay corrections. A prior full JVM run
at 46ee8ea7c had 254 core and 200 service tests passing.

Run 45464160237 stopped at an outdated historical-window endpoint. The emulator
displayed the accepted line 47 at the end of the 50-message window. Run
45466993849 verifies that endpoint and the fixed reading pixel across incoming
messages and module switches. Its compact overview needed scrolling to the
invitation action. Run 45469219841 continues the distinct process journey with
that interaction.

Run 45467342679 passes the entire Android 17 overlay phase, including exact
reading pixel, and restores the pin list after Activity recreation. Its pin
phase then observes a locally unconfirmed reply already received by the other
wallet. The revised test requires both observations before pinning. Run
45467493496 misses the Android 10 receipt witness during IME. The code now
defers separate background history reads until the Spaces overview or channel
drawer is visible. Runs 45470166473 and 45470355715 are the next Android 10 and
17 proofs. A passing phase in an unsuccessful run is insufficient for whole
#140 acceptance. Continue #141 through #147 one at a time.

## In-progress140 local notification preferences and pin-route recovery

Per-channel PERSONAL/ALL/SILENT preferences and recipient everyone opt-out now
persist locally under the protected account/node/service store. Defaults select
personal mentions/replies, never own messages. ALL still means all messages;
SILENT suppresses all alerts. Saving preferences requires no network operation
and survives reopening SQLite offline. One focused preference case and Android
main compilation pass; both scoped source review axes found no remaining issue.
Actual received personal counters and notification delivery are still outstanding.

Focused run44899021125 atf83b858e0 passes the original overlay case in82.812s:
actual IME/recreation, independent edit/reaction effects, held menus after row
recycling and exact379px reading position are retained. Its separate native pin
case passes signed root pin,60incoming consumed by Android and exact oldroot/
draft navigation, then fails at a clipped Reply tap. Pin access now occupies a
channel-header icon rather than an extra48dp reading row. The test scrolls and
asserts Reply visible/enabled before tapping. A source review also caught pin-sheet
state lost across initial null selection during restoration; it now saves the
exact route and the next native phase recreates the actual Activity with the
pin sheet open. Main/instrumentation compilation pass. Both180s phase bounds
and original assertions remain, frozen goalsv10. Native re-execution/visual review
and whole140/process acceptance remain outstanding. Continue without checkpoint stop.

## In-progress140 pins and native conversation checks

Staff pins now use signed public or encrypted private decisions, current authority
terms and exact immutable retries. A separate bounded pin snapshot restores old
roots and actual reply parents outside the visible conversation window. Active
reference indexes and retained-key repair keep removed pins out of useful pages.
The native pin sheet opens the exact root or thread through guarded navigation,
preserves separate writing and fences automatic scrolling/read marking.
Waiting, uncertain, refused and locally cancelled pin changes stay distinct.
One pending pin decision per target is enforced atomically in core, matching UI.

The latest affected check passes7pin,9reaction and13thread cases with stable
source fingerprints. Original failures include cold references, missing parent
counts, removed-reference paging, cancellation and conflicting pending decisions.
Main/instrumentation compilation passed before the final one-line overlap guard.
Both source review axes checked pins and native routing; the selector finding was
withdrawn after rechecking shared FrameIconButton text semantics.

Retain focused native failures44887188418/44888957444/44890262081/44891273965/
44893486169/44895732987. Cold-shell and invite readiness, icon text semantics,
intentional following and actual bottom targeting are corrected. The last actual
screenshot now shows the full reaction footer; the remaining failure was a test
query for All reactions instead of the actual View all reactions resource.
Focused goalsv8 preserve original180s overlay assertions and add a separate180s
pin phase with independent signed received effects, actual Android consumption,
row disposal, root/thread navigation and draft preservation. Execution and visual
review remain pending. This is not whole140 or distinct-PID acceptance.

Continue140 unread/notification policy and full native/process checks, then141–147
sequentially. Beta142 and production/provider/public-write/file-hosting gates
remain unchanged. Do not stop at this source checkpoint or close140 yet.

## In-progress140 reaction and overlay checkpoint

Source now includes encrypted/public full-set author reactions, bounded50-actor
history paging, independent caller-bound own choices and protected incremental
count projections. Cold152-actor hydration preserves existing own selections.
Late historical keys repair retained choices offline; stale signed pages cannot
restore removed choices. Member announcement reactions retain publishing limits.
Private revoke/regrant epochs and archive/reopen preserve exact refusals and drafts.

Unattempted edits/deletions are cancellable with retained signed originals and
saved edit text. All message menus, edit/cancel/delete dialogs and reaction detail
pages are owned above virtualized rows. Active overlays pause automatic scrolling
and read marking. Saved edit text remains copyable after permission changes.

The earlier full shared check passed251core and187service cases. Subsequent
own-choice changes passed9reaction/13thread cases, retaining the actual failing
cold152 regression. Equivalent service-boundary participant setup then passed
that case in37.87s without changing its180s deadline or assertions. Main Android
and instrumentation compilation passed, including the strengthened signed Android
consumption witness. The focused native overlay journey awaits actual execution and
visual review; it claims neither distinct-PID nor complete140 acceptance.

Continue140 pins/unread/notification policies and complete native/process checks,
then141–147 sequentially. No checkpoint stop. Beta142, node/provider/public-write
and file-hosting gates remain unchanged. Earlier source-stage entries below retain
their narrower chronological scopes.

## In-progress140 native conversations and recoverable work

Native source now connects channel and thread conversations, reply-count entry,
authored edits, staff/author deletion, edited labels and compact removed rows.
Threads restore their accepted parent identity, separate writing and pixel
anchor. Account delivery, dirty writes, viewport records and history windows
carry the thread identity, so stale callbacks cannot overwrite another scope.
Announcement members use the separate reply permission. NavigationB is retained.

Queued edits/deletions keep their latest durable operation and requested text
visible while waiting, after an uncertain response and after rejection. Older
completion cannot clear a newer requested change. Cancellation of an unattempted
root or reply uses the same transaction as the delivery-attempt marker. It keeps
its signed original locally as cancelled, without inventing a node rejection,
and preserves current writing. The native row offers explicit draft restoration.
An armed cancellation that loses the race shows transmitting/already-sent feedback.

Previously received private conversations and local writing remain recoverable
after access ends. Navigation within the already selected cached scope does not
request admission. Fresh contribution permissions stay revoked. The actual
regression checks Back, thread reopening, draft/pixel recovery and zero network
calls during that navigation. Thread-aware channel administration stays available.

The shared check passes251core/49classes and178service/18classes, zero failures,
errors or skips, including private pending-change recovery and cancellation.
A subsequent local-navigation correction passes all12affected thread cases.
The Android main source compiles with these controls. These are source/JVM
checks, not native visual, Activity, IME or process acceptance. Original failing
and passing outputs remain in the external Spaces implementation cache. Both
actual scoped source review axes have no concrete remaining findings.

The existing backend includes immutable public/private edits/removals, targeted
threads, exact-original recovery and bounded schema5 base/version indexes.
Indexed COUNT scaling and optional mutation-preparation duplication remain
unmeasured/nonblocking review judgments.

Continue140 with cancellation for queued changes, reactions, pins and notification
policy, followed by actual native/process verification. Keep140open; continue
141-147 sequentially without stopping at this source checkpoint. Beta142,
production activation, provider/public-write/file-hosting and legacyChat E2E
gates retain their existing scopes. The accepted139 record below remains valid.

## Accepted139, continue140

Community channel/category administration, roles, private access, explicit
ownership transfer, archive/reopen and owner-confirmed dissolution are accepted.
Measured source `b0b659d1ca25e34944d9253c5506c792d75c27c4` passes the current251core/156service
catalogue and whole untraced native44854528463 with both actual visual reviews.
All1174frames/21capture pairs,47controls,2IME records,4PIDs/two kills/two terminal
cases and independent encrypted create/edit/history effects are checked againstB.
Historical Android10 public-management and Android17 private/ownership evidence
retain their exact source scopes and explicit bounded-memo semantic bridge.
See [final139 acceptance](../evidence/ticket139/final-acceptance.json) for all five criteria,
source/artifact identities, the qualified summary-count typo and retained failures.

Continue140-147 sequentially, one implementation issue at a time, without stopping
at a source/CI checkpoint. Message threads/reactions, legacy Chat E2E and other
content/provider/release features remain subsequent scope. Beta142 and production
node/provider/public-write/file-hosting gates stay unchanged. Keep1/36/55/84/86/105
open; Vault rental restoration is source-only UNDEPLOYED. Older entries below are
historical and do not override this current boundary.

## Accepted138, continue139

Community discovery, creation and reviewed admission138 are accepted at product
source `51dac3c6d1fd21092c26a55b3921caf144adb15c`, with the observer-only
Python3.10 correction at `91011c8611437f428592eb849332a9b66cd24f2f`.
Complete Android10 run44617057656 and Android17 run44612699802 each pass244 core,
70 service and four Rust cases plus two actual process kills and two native
terminal journeys. Independent actual-archive reviews inspect all2040 original
movie frames against approved B, with zero remaining findings. The exact source
bridge retains Android17's original provenance; failed parents remain failed.
See [the final138 receipt](../evidence/ticket138/final-acceptance.json) for exact hashes,
scopes, recovery evidence and limits.

Real My Spaces, public discovery/reading without membership, explicit rules/Join,
private invitations/expiry/revocation, editable public/private starters, images,
member names/Profile/Chat and per-channel draft/pixel recovery are verified.
Loaded avatars survive remount; known public links restore authenticated cached
reading before background network work. The public barrier is armed but not yet
entered at that observation, not a fresh membership/network confirmation.
The320dp/font200 checks and three independent configuration probes pass.
Pinned schema4 framework rehearsals retain their owned-adapter qualification.

Continue139–147 sequentially, one implementation issue at a time, without a
checkpoint stop. Channel administration/roles/private access are139; complete
integrated regression and release are147. Ordinary beta142 stays unchanged.
Production node/provider activation, public development or financial writes,
automatic community file hosting, physical/OEM and Play acceptance remain separate.
Legacy Chat is not yet claimed end-to-end encrypted. Keep1/36/55/84/86/105 open;
Vault rental restoration remains source-only UNDEPLOYED. Older entries below
are chronological history and do not override this current boundary.

## Accepted137, continue138

The first private-community slice137 is accepted at product/workflow
`7bebfc7166ea156609c7252919489c06dcc4cde6`. Complete Android10/17 parents
44479447119/44479449567 each pass244 core,22 service and four Rust cases plus
actual distinct-PID recovery. Both actual-archive review axes accept the native
flows and all1129 original movie frames. The approvedB header, explicit invite/
join, independent encrypted effects, pixel/draft preservation and exact-original
recovery are verified. The final Join-exit flash correction is included. A test-only
follow-up also verifies foreign/misrouted/stale callbacks and partial reordered
page rollback; its complete JVM check passes244 core and26 service cases.

The library/JNI/Keystore10/17/16KiB foundation and pinned0.3.2/0.3.15 framework
rehearsals retain their narrower recorded scopes. Full integrated regression and
the remaining Spaces features are not claimed by this slice. Continue138–147
sequentially without a checkpoint stop. Public beta142 stays unchanged; actual
node/provider activation, public development/financial writes and automatic
community file hosting remain separately gated. See [the packet](../evidence/ticket137/README.md) for exact originals,
rejected observations, provenance corrections and review limits.

## Earlier137 source-stage client and native routes

The durable application coordinator now creates a private community, preserves
signed originals across lost responses, verifies invitation previews without
joining, explicitly requests admission, admits through the existing owner and
shares actual historical keys. Two independent client identities exchange real
ciphertext through the SQLite service. Source includes native navigationB,
account/node-scoped encrypted local rows, channel drafts and invitation routes.
The Android main code compiles, but rendered/OS/process journeys and the actual
Saito node adapter rehearsal are still pending. Do not close137 or publish this
as an accepted Spaces release. Beta142 remains the ordinary public release.

The narrower fixed-fbe recovery/JNI checkpoint has three complete accepted
Android10/17/17-16KiB parents and both independent actual-archive reviews; see
`docs/evidence/ticket137/runtime-recovery-v3/`. It proves no functional UI or
Android process boundary. Continue137, then138–147 sequentially. Production
node/provider activation and automatic community file hosting remain separate.

## Delivered prerequisites133/135, functional Spaces next

Signed [beta0.1.142](https://davidengelen.nl/redsquare/) retains loaded quoted
originals during scrolling and immediately displays Like counts from zero or
missing totals, with stale counts prevented from undoing the local result.
Complete Android10/17 parents44394701943/44394697009 pass at source90b5aadb;
independent actual evidence reviews inspect all570 full-run movie frames and
forty numeric checkpoints. The inherited catalogue/collector/callback and API29
assumption qualifications remain explicit. Actual signed139-to142 updates pass
on both SDKs with reviewed observer-only source bridges. Exact public bytes,
package, certificate, version, page, metadata and notes are verified. Final
independent public review is recorded in the [delivery packet](../evidence/ticket135/README.md).

Continue directly with137, then138–147, one implementation ticket at a time,
under134 and approved native navigationB. No functional Spaces code exists at
this checkpoint. Do not stop after this prerequisite delivery. Older handoff
claims that133/135 are pending and stop-after132 notes are historical. Keep
1/36/55/84/86/105 open; physical/OEM/provider/Play and actual node activation
remain separate. Vault rental restoration remains source-only UNDEPLOYED.

## Active request: complete functional Spaces, starting with #133

The owner explicitly requests Spaces implementation on2026-11-18. Navigation B
is approved. Existing prerequisites133 and135 come first, sequentially, then all
agreed functional Spaces slices under134. The older stop-after132/planning-only
notes below are historical. Beta141 remains the last accepted ordinary release.
No functional Spaces work or completed133/135 fix is claimed by this handoff.
Actual node/provider activation remains separately gated. Ordinary QA is owned
by the agent; do not ask for repeated phone development tests.

## Prerequisite #133: source and focused verification accepted

Source `c00e4e81282da1968fe1e5d82b0e6e3ac84252e2` retains verified
quoted originals during background refresh and cancelled rereads. Complete
focused runs [Android17](https://github.com/robelene112/redsquare-android/actions/runs/44384091153)
and [Android10](https://github.com/robelene112/redsquare-android/actions/runs/44385783479)
pass nine semantic methods, one real native motion method, and both quote
process-recovery windows each. Independent Spec and Standards reviews accept
source and focused evidence, with zero hard findings; two optional local test
helper duplication observations remain nonblocking. All519 retained original
frames across twelve movies were visually reviewed, including actual normal
and zero motion. No captured loading replacement or quote collapse occurred.

The exact current native counterfactual
[44384097049](https://github.com/robelene112/redsquare-android/actions/runs/44384097049)
fails the original-visible assertion with the old QuoteState. Original failed
runs remain failed. Whole original artifact ZIPs, digests, source bindings and
independent visual reviews remain in the external task evidence directory
`/home/david/.cache/redsquare-android-artifacts/spaces-implementation/` under
`ticket133-away18-green10`, `ticket133-away18-green17` and
`ticket133-native-adverse-away18`; prospective contractv9 binds these inputs.
These observations do not establish general FPS or physical/OEM acceptance.

Proceed sequentially to source #135. Keep #133 open until combined integration,
signed beta/update and public verification are complete. Beta141 is still the
last delivered ordinary release. Functional Spaces137–147 remains authorized
and unimplemented; finish the shared133/135 delivery milestone before137.

## Completed #132, signed beta141; next #133

The single requested composer ticket is complete and delivered at
[the ordinary beta page](https://davidengelen.nl/redsquare/). Exact signed work
is independently retained while the user writes another draft; delayed results
cannot replace that draft, and explicit recovery observes before exact retry.
Cancelled RPC callbacks no longer interrupt unrelated active reads.

Product `b929927aa84e0ed0850d60b520871d8d630d0f54`, complete Android10
`44316474699` at65a76859 and Android17 `44310512236` at1147ded3, actual signed
139-to141 updates and both independent review axes are accepted. Actual whole
public APK, page, metadata, notes, ordinary package/version and unchanged
certificate are verified. See [the packet](../evidence/ticket132/candidate141/README.md)
and [receipt](../evidence/ticket132/candidate141/delivery.json) for precise counts,
test-only bridges, inherited API29/catalog/callback/missing-capture qualifications,
separate provisioning attempts and rejected parents. Original collectors remain
failed; no passing prefix or application assertion retry supplies acceptance.

Stop after #132 until the next implementation request. #133 is next, #135 also
remains open. Both precede functional Spaces. Approved navigation B and the
separate prototype are unchanged; no functional Spaces tickets are published.
Keep #1/#36/#55/#84/#86/#105, physical/OEM/provider/Play gates and source-only
Vault rental UNDEPLOYED explicit. No owner phone QA, public test post or live
node/provider/financial mutation occurred. Canonical dirty user work is untouched.

## Beta update notice #136, delivered in beta141

Source `1267c2fbd` implements the owner's focused UI polish: one compact,
full-card update action using shared geometry/colors/motion, readable wrapping
and explicit Button semantics. Existing newer-build checks, keyboard hiding and
trusted destination are retained. Exact validation is recorded in
[issue136](https://github.com/robelene112/redsquare-android/issues/136).
The original focused source work did not publish an APK. It is now included in
ordinary beta141, whose complete delivery is recorded above. The Spaces prototype
is unchanged. #133/#135 remain open; #132 is separately completed.

## Delivered Spaces quality plan, specification and native prototype

The owner's requested phases are complete in order: [quality plan](../quality/SPACES_QUALITY_PLAN.md),
[unified specification134](https://github.com/robelene112/redsquare-android/issues/134),
then the [native prototype download](https://davidengelen.nl/redsquare/spaces-prototype/).
The owner selected navigation B on 2026-11-18. The specification remains open; functional Spaces,
implementation-ticket publication and a replacement beta are not part of this phase.

Current **prototype 3** delivers the owner's request for five navigation alternatives:
A Space switcher, B Channel title, C Bottom dock, D Floating button and E Space rail.
Use **Design A / 5** in the header. The rest of the app remains the shared baseline.
Prototype 2 was better but still not attractive enough. On 2026-11-18 the owner
selected **B: Channel title**. The fixed header shows the Space above the current
channel; tapping the channel title opens the drawer. Preserve separate Back/Space
information actions, accessible current context/heading and the approved rest of the UI.

Prototype branch `codex/spaces-native-prototype` retains isolated source and
[delivery evidence](https://github.com/robelene112/redsquare-android/blob/codex/spaces-native-prototype/docs/evidence/spaces-prototype3/README.md).
Signed/tested source `4dae92cdfacd24232902ab1024174e69b4be5a0a` passes all 13 native
methods on Android 10, Android 17 and compact 320dp / 200% text: 39 terminal passes,
138 screenshot hashes. New coverage compares every alternative, retains the same
unsent draft, exposes accessible current context/heading and verifies fixed menu
bounds and D's clearance from messages. Debug/release lint and independent reviews
pass. Exact public APK bytes, manifest, certificate and page are verified. It
updates earlier prototypes; ordinary beta 139 and immutable prototype 1/2 remain
unchanged. Prior failed runs/candidates and observer-only corrections stay retained.
Only fresh complete final profiles establish acceptance. Choice B is now the
implementation design authority; the five-choice build remains its comparison source.
Remove the design selector from the eventual functional UI, rather than promoting
the throwaway prototype state model into production.

**Spaces Prototype** is a separate synthetic in-memory package, installing alongside
the ordinary beta139, whose page and metadata remain unchanged. No wallet, network,
real media, encryption or provider operation is delivered by the prototype. These
results are native UI evidence, not backend, E2E or physical/OEM acceptance.

Only delivery documentation is backported to `codex/unified-redesign`; prototype
code must stay isolated. #133/#135 still block functional integration, not the
completed design prototype. #132 is delivered separately above. Ordinary verification remains agent-owned.

## Remaining implementation priorities: UI bugs #133 and #135

Composer #132 is completed above. Fix and verify
[feed #133](https://github.com/robelene112/redsquare-android/issues/133)
and [like counts #135](https://github.com/robelene112/redsquare-android/issues/135) before
implementing Spaces. Work one implementation issue at a time. The owner permits
the planning/prototype phases to continue; functional Spaces implementation
and implementation-ticket publication have not been approved yet. All three bugs are predecessors of later Spaces
implementation work; do not invent a dependency between these independent fixes.

#132 original intake, now delivered above: starting New post unexpectedly
showed uncertain-send recovery; the owner reported unresponsiveness. The image does not establish ANR, root cause, affected
version or failed publication. Retain #95's safe fresh-composer/original-attempt
semantics and agent-owned native verification.

#133: the owner recording visibly replaces an already loaded embedded original
with Loading original during scrolling, then restores it and repeats. Exact
before/after frames are 1.482511s/1.494622s. Silent quarter-speed excerpt and exact
frame/source hashes are retained privately under
`/home/david/.cache/redsquare-android-artifacts/scroll-report-20261117/analysis-receipt.json`.
The notification-shade tail was excluded from the focused excerpt; do not publish
private owner media. An initial frame-dropping export is explicitly unused for
timestamp claims; 52 passthrough frames match 52 timestamp records. This is visible
recording evidence, not an agent-run native reproduction or source-cause proof.

#135: the next silent recording shows Like animation without a numeric count at
source 2.000289s; the same replies show 14 and 7 by 12.003156s after a loading state.
The report does not prove actual initial zero totals, per-tap receipt, affected APK
version or source cause. Cover true zero-to-one and missing-count hydration on
feed/reply routes, immediate local increments, signed peer effects and late-result
reconciliation. Existing repeat-like native tests start at 4 likes, not zero. Private
exact-frame/hash evidence remains at
`/home/david/.cache/redsquare-android-artifacts/zero-like-report-20261117/analysis-receipt.json`.
No private media is published; no native reproduction or fixed behavior is claimed.

Agreed Spaces vocabulary and privacy/Chat encryption requirements are in
GLOSSARY.md and ADR0004. The owner now requests four questions per round for
this grill. Agreed channel choices: owner/admin-controlled private-channel
admission; announcement channels publishable only by owner/admins; private
channels absent from unauthorized members' channel lists, including names and
previews. This interface choice does not establish protocol metadata secrecy.
Spaces default notifications cover personal mentions and replies to the user's
messages, with per-channel all-messages or silent overrides. These are design
agreements, not implemented capabilities or approval of the next workflow phase.
Agreed navigation: Spaces has its own entry in the top module picker; retain
each Space's last channel and reading position. Ordinary unread activity uses
a dot; personal mentions use a count. Voice/video channels open a room page
first and require explicit Join before activating microphone or camera.
Agreed call experience: joining starts with microphone and camera off; an
empty voice/video channel remains available after its call ends. People with
channel access can see current room participants before joining. Calls permit
navigation elsewhere in the app with continuing audio and a compact bar for
return, microphone control and hang-up.
Agreed text-chat behavior: replies form threads opened from a reply count on
the original message; authors may edit their messages with a visible edited
label. Authors may delete their own messages, and owner/admins may moderate
messages. Retain a compact deleted-message placeholder where conversation
context would otherwise be lost; deletion cannot recall already received
copies. Automatically preserve a separate draft per channel across channel
switches and temporary app closure.
Agreed articles/files experience: article channels support sharing existing
public Stack articles and writing new articles using Stack's editor and reader.
Publishing inside a Space does not automatically publish to public Stack or
Red Square; public sharing requires a separate deliberate action. File channels
show a library with filename, sender, size and date plus open/save-to-device
actions. Large files download only when opened or explicitly saved.
Agreed file-storage requirements: shared files remain available while the
uploader is offline; the Space owner deliberately selects a storage provider
and confirms any costs. This does not activate a provider or make the owner's
node a file server. Show shared storage usage; stop new uploads at capacity
rather than silently deleting existing files. Distinguish removing a device's
offline copy from removing the shared Space file; the latter requires
appropriate rights and confirmation. Provider selection, retention duration
and operating arrangements remain to be specified.
Agreed community tools: members may add emoji reactions and remove their own
reaction by tapping again; owner/admins may pin messages per channel. Each Space
has search over accessible messages, articles and files with channel/content
filters. Space creation includes a name, image, short description and an
adaptable initial set of example channels.
Agreed moderation: owner/admins have access to all private channels, disclosed
when creating one. Announcement publishing remains owner/admin-only, with
member replies allowed in attached threads. Only owner/admins may send a
Space-wide @everyone notification; members may disable these group alerts.
Owner/admins may impose a temporary writing timeout with an explicit end time,
blocking contributions while retaining reading and listening access. The owner
confirmed that the restriction covers articles, uploads and speaking as well
as messages/reactions, but never unrelated activity such as a standalone Stack
article. Admins may choose channel-only or whole-Space scope; the affected
user sees both the scope and end time.
Agreed discovery/admission: public Spaces are listed in discovery/search by
default. The owner may turn off listing without making the Space private;
this explicitly replaces the proposed opt-in default. Invitation links open a
name/description preview with an explicit Join action, not automatic membership.
Owners may optionally require new members to accept house rules before joining.
Members have a member list with Saito names and owner/admin roles, supporting
profile opening and deliberate private-chat initiation.
Agreed additional moderation: admins may mute participants or remove them from
a call, but may never activate someone else's microphone or camera. Members
may report a message with a reason and the message itself to admins; the report
is not public channel content. Owner/admins have an administrative action log
covering removals, permission changes and channel changes, with actor and time.
Agreed lifecycle: an owner leaving a continuing Space must first transfer
ownership. Owner/admins may archive channels, preserving authorized reading
while blocking new contributions, and later reopen them. Only the owner may
dissolve the whole Space, with explicit confirmation and a reminder that copies
already retained by members cannot be recalled.
Agreed administration boundaries: the first version uses owner, administrator
and member roles without custom roles. Only owner/admins create or change
channels and categories. If the owner disappears, existing administration
continues without automatic ownership promotion; restoring the same Saito
identity restores its owner authority. Moderation against admins is reserved
to the owner; admins cannot ban or time out one another.
Agreed phone navigation: a communities overview shows images, names and
unread activity; opening a Space returns to its remembered location. One
slide-out panel switches communities and channels while preserving room for
conversation. Bottom destinations are My Spaces, Discover and Activity; the top
module picker continues switching Saito modules. Each Space has an information
page for description, house rules, invitations and authorized administration.
Agreed continuity: after ownership transfer, the former owner remains a normal
member without automatic administrator rights; the new owner may appoint them.
Voice/video channels are interactive group calls where admitted members may
speak or enable video unless a moderation restriction applies. Offline text
messages may be queued for automatic sending when connectivity returns, with
a visible Waiting for connection state and cancellation before sending. Warn
the owner before shared storage expires; renewal requires deliberate consent,
not unexpected charges. Show members when files are no longer available.
Agreed history/sharing: admission to a private channel grants its available
earlier history. The owner may make a private Space public without making
existing private channels public; the Space becomes discoverable, subject to
its listing setting. Channels, messages and articles have links opening the
correct native destination; private-content links never grant access by
themselves. Previously loaded conversations and articles remain readable
offline, with a last-updated indication.
Agreed final access/retention choices: owners may also make public Spaces
private, with explicit explanation that previously public copies cannot be
made secret retroactively. Uploaders may remove their own shared files;
owner/admins may moderate all shared files; other members may only remove their
own offline copies. History has no automatic cleanup period by default while
the storage arrangement supports retention, without promising permanent
availability beyond its terms. Provide a guided backup/restore experience for
both Saito identity and encryption keys so available encrypted history can be
recovered when changing devices. The owner has now approved the quality-plan,
specification and isolated native prototype phases, in that order. Grill
answers alone do not authorize functional implementation.
The completed beta 139 record below remains historical acceptance, not proof
that these newly reported bugs have been resolved.

Storage note for this isolated worktree: after the additional mount filled, its
ignored `.scratch/review-builds` cache was relocated to
`/home/david/.cache/redsquare-android-artifacts/retained-review-builds-20261117`,
retaining the original path as a symlink. All 318 files were hash-verified before
source removal. The interrupted glossary write was recovered from its preserved
complete Spaces section and unchanged committed remaining sections. Actual app,
service and owner data were not moved. Verify the resolved mount before large
builds; this does not authorize pruning another task's data or Docker volumes.

## Delivered sequential remediation #118–#131, beta 139

The approved sequence is complete in
[signed beta 0.1.139](https://davidengelen.nl/redsquare/). All thirteen behavior
children #118–#130, final integration/delivery #131 and parent #117 are complete.
No implementation ticket is active; await a new owner request. Keep one ticket
active at a time and ordinary QA agent-owned.

Signed product `9513495d367ff55c83afb155c070560005816789` is 94,282,272 bytes,
SHA256 `a436cb35038734912de204e76dde3115200902f34ecc904cfe963b3478e2cca3`,
using the established certificate. Android 17 run `43983501451` uses that exact
source. Fresh Android 10 run `43995894442` uses
`e72ec7deab926c97e655e3d7c224ea1c159a9a44`, changing only the reviewed host
observer. Both complete assessments, actual 131-to-139 updates and public
page/metadata/full APK/version/signature checks pass both independent review
axes, with zero final findings. See [the #131 packet](../evidence/ticket131/README.md).

Preserve the source-derived catalog qualification: frozen collectors failed.
Separate assessments retain 901/902 identities, 344 classes, 385/386 normal
invocations, 52 deliberate interruptions, 51 continuity records and 13 separate
planned starts. There are 283 logical capture requirements and 274 genuine
physical archives. All original validators/goals and unsuccessful observations
remain. The inherited API 29 profile assumption, predeclared heap-provisioning
boots, #126 counter and capture/archive/Talk limitations stay explicit.

Keep #1/#36/#55/#84/#86/#105 open. Physical/OEM, live node/provider/schema/funding
and Play gates remain; source-only Vault rental is UNDEPLOYED. No node/provider
activation or public financial write occurred. Earlier per-child entries retain
their source-time status; instructions to continue #131 or retain beta 131 are
superseded by this delivered beta 139 record.

## Historical per-child acceptance

#130 is complete at product/source/native1e5066800bf5a48eb72693266fd9d9d170d525c1.
See [the storage packet](../evidence/ticket130/README.md). Settings → Storage lists
manual retained incoming files with exact encrypted payload totals, per-file48dp
accessible actions and confirmed removal. History/drafts/exported bytes/Vault and
other identity/node/pending payloads remain. Actual export leases block removal
and release visibly; partial unlink leaves truthful remaining bytes and local
unavailability. Legacy records remain attributable without inventing ownership.
All file IO stays off main and the whole task scrolls at large text. Actual native
0/1window motion is observed without a Compose test-rule replacement.
Complete Android10 43868275196 and Android17 43868275286 each pass19ordinary
methods/16groups plus two normal process recovery/restoration completions and one
separate intentional death start. Original test/host process goals are byte-identical
to129. Source43868274993 at the exact same source has224core/44classes, zero fails/
ignored, explicit core/gateway FROM-CACHE, actual debug/test assemblies and lint
0errors/95warnings/3hints. Both review axes accept873 indexed copies, all14 receipts
with1220ZIP/1029TAR members byte-exact. Every unsuccessful observation remains
qualified, including the actual40dp accessibility failure and test observer/setup
corrections; no successful prefix assembly or source bridge. Originals remain at
`/mnt/storage/redsquare-android-artifacts/received-storage130`.
All thirteen behavior prerequisites are complete. Continue131 without approval,
including ordinary full-suite integration of every new child regression, actual
signed update, independent complete evidence review and exact public beta delivery.
Public beta remains0.1.131 until that delivery. Physical/OEM/live node/provider/
schema/funding/Play and source-only Vault rental deployment qualifications remain.

#129 is complete: product/source1e170ba024b0d3a4af0cf0bb98b131a1e3ade3db,
native fixture1619140c7c27f54040c0549fdca2a63f15fbba7f. See
[the packet](../evidence/ticket129/README.md). The file row explains actual loading,
preparation/transfer/picker restrictions and stays disabled without closing the
menu. Text/photo/GIF controls and writer focus are retained. The real initial IO
hold releases to one actual DocumentsUI launch with encrypted draft preservation.
Whole relevant Android10/17 parents43852586005/43852586018 each complete10 methods/
seven groups, retaining original transfer/cancel/denied-permission assertions and
180s class/10s held-Relay bounds. Both independent axes accept172 indexed copies,
all633ZIP/249TAR originals across seven receipts and227699-entry canonical bridge.
Four AndroidTest files and additive harness coverage differ from source/debug1e;
product/core/resources/build/workflow/controlled peer are identical. Source43849560389
has224core tests/44classes, zero failures/ignored, core/gateway FROM-CACHE and
lint0errors/95warnings/3hints. Earlier failed complete parents retain their covering
SystemUI-shade captures without an invented earlier causal timeline; independent
cleanup closes visible shade before state restoration. API29 loadingXML omits
disabled row text; its PNG and native assertions prove the label. Physical/live/
whole-app/performance/release limits remain. Public beta stays131; continue130,
then final131 without approval. Originals:
`/mnt/storage/redsquare-android-artifacts/file-menu129`.

#128 is complete: product62f4146cb2eca09d21e566c1f833bd0eb5d10a6a,
source/debug78bc22eda545039dea5be51db5b0c7aa6b574016, native fixture
c39a60dafd9ecc8f5082533bc9be8e920819f88f. See
[the packet](../evidence/ticket128/README.md). Exact recipient/amount/fee/memo and
active task survive recreation under the original wallet/node; review/candidate/
authentication remain ephemeral and mismatched scopes cannot inherit the task.
Whole Android10/17 parents43842990373/43842990410 each pass21 normal completions
plus one intentional process interruption, preserving the exact original frame,
distinct-PID recovery and fresh actual system authentication. Both independent
axes accept1278 indexed copies and eight original receipts (712ZIP/1944TAR).
The source bridge changes four AndroidTest files, with226417 identical Git entries;
actual native compilation covers the final fixture. Source43840718101 has224core
reports/44classes with zero failures/ignored, core/gateway FROM-CACHE and lint0/
95/3. The initial generic PNG-size observer failed on an originally permitted703-
byte black system credential screenshot; the narrowly corrected observer requires
the exact original path/size, qualification note and actual PIN XML. That image
is not visual proof. Preserve the original observer failure, failed/canceled
parents, public-store context qualification and physical/live/release limits.
Public beta remains131. Continue129–130 then final131 without approval.
Originals: `/mnt/storage/redsquare-android-artifacts/wallet-input128`.

#127 is complete: product/Android17 source319946d69e7c5f68b228fc06490f646a3a4069cb,
Android10 fixturee2060c0161749244f06c2be73a6070bc43a0ba3d, final diagnostic
cleanup/source compile2d7fd72b594943af9b86a3492275ca48bb82f219. See
[the packet](../evidence/ticket127/README.md). Saved delivery generation and
consumption prevent old invitation/return Intents replaying after recreation,
while pending and genuinely new deliveries survive. Original Intent/endpoints,
wallet/node and normal notification routing remain. Whole Android10/17 parents
43835719858/43829235005 each pass13 normal methods/five groups. Original cold
return URI is modeled with owned endpoints; the subsequent return uses the actual
Android notification PendingIntent. Both independent axes accept native originals,
236 indexed copies and source bridges (two AndroidTest paths,226179 identical
entries). Final source43836186053 compiles actual AndroidTest/assemblies; core224/
44 and gateway tasks FROM-CACHE, lint0errors/95warnings/3hints. Ten retained receipts
contain836 ZIP files/497 TAR members; failed/diagnostic parents stay excluded,
including earlier intermittent picker failures whose exact cause is unproved.
Physical/OEM, live services and whole-app/release acceptance remain qualified.
Public beta remains131; continue128–130 then final131 without approval.
Originals: `/mnt/storage/redsquare-android-artifacts/talk-launch127`.

The reopened121navigation follow-up is complete atadcc1e9ca804372cd7b6a11c276168d106fcc328,
with both independent axes reporting zero source/native findings. See
[the follow-up packet](../evidence/ticket121/navigation/README.md). Exact-source
selected-image Android10/17 parents43772033795/43772035861 each complete all five
post/reply/quote/avatar/banner methods with real module switches under5seconds
in each direction,
exact encrypted media/text retention and no publication.157native raw originals,
40PNG/XML members and55source originals verify; core224/44 FROM-CACHE and lint0errors
remain explicit. Red43770278729/source56 fails the old post transitions at5seconds;
its profile phase is not reached. Initial eight-scope acceptance below remains
historical at its own sources. No beta or whole-app acceptance is implied.
Originals: `/mnt/storage/redsquare-android-artifacts/selected-images121-navigation`.

#122 is complete at native/source/lint source a653ebb6034e759154194739141b6183df4ec46a.
See [the packet](../evidence/ticket122/README.md). Complete Android10/17 parents
43776843142/43776845884 each pass all seven methods: cold/cached foreground polling,
profile history, Stack new reading, independent conversation-parent recovery and
caller/enclosing cancellation with exact stale callback replay. Both independent
axes accept181 native ZIP entries,52 TAR members,66 copied native packet files,
and55 source/lint originals. Core224 tests and gateway task FROM-CACHE are explicit;
lint has0errors,94warnings,3hints. Earlier failed/cancelled runs remain excluded,
including lazy viewport and duplicate-search-matcher fixture corrections. Existing
12-second peer deadline and poll intervals are unchanged. Originals:
`/mnt/storage/redsquare-android-artifacts/read-deadlines122`.

#123 is complete at native source cb575f1731b8ffe884c603c5a06ba9d950259c73.
See [the packet](../evidence/ticket123/README.md). Acquisition reserves usable
ownership before queued attachment; shared ownership locking prevents old detach
from retiring replacement ownership. A RememberObserver releases committed and
abandoned Activity acquisitions. Complete Android10/17 parents43780001228/
43780003645 each pass five methods, including explicit actor ordering, actual
incoming/start, Activity recreation and unchanged ownership/audio-focus/camera
lifecycle checks. Both independent axes accept175 raw native ZIP entries,
33 TAR members and46 copied native/source receipt files. Source/lint43779519342
at1a3643ccf differs only by reviewed AndroidTest cleanup; product/build/harness
are identical. Core224 tests/44 classes and gateway task FROM-CACHE, lint0errors,
94warnings/3hints remain explicit. Red43778610039 fails the5-second second barrier;
replaced/cancelled parents remain excluded. Originals:
`/mnt/storage/redsquare-android-artifacts/talk-account123`.

#124 is complete: Android10/source/lint a84517c57d94f90fb765e42af5fe1b9905fcb944,
corrected Android17 42989c5ad5ba9c7a05335ba2138d666391dcae13. See
[the packet](../evidence/ticket124/README.md). Owned idle routes reconnect with
bounded backoff, truthful Relay-ready aggregation and real Retry. Exact route
resources retire together; test-only dual-route overrides require debug/dev/
emulator/loopback and do not change production routing. Whole successful parents
43785835845/43787674128 each pass11 normal methods/seven groups. Both independent
axes accept199 native ZIP entries,85 TAR members and104 copied packet receipts/
logs/captures, plus55 source/lint originals. Source bridge adds only the established
5-second server-handshake precondition and diagnostics in one AndroidTest file;
product/core/build/harness/assertions and original deadlines are identical. First
SDK17 parent43786130608 remains failed/cause unproved after four new cases passed.
Core224 tests/44 classes and gateway FROM-CACHE are explicit; lint0errors,
95warnings/3hints. Some immediate loss/interruption images retain prior UI frames;
use exact native assertions and later visible readiness/incoming checks, not those
images as rendered endpoint proof. Launcher captures remain background-only.
Originals: `/mnt/storage/redsquare-android-artifacts/talk-idle124`.

#125 is complete: product/source/lint and original Search at
`6aed8c3700ee4aa4f3e161c4f793c90f4763cd17`, Android10 photo fixture at
`a5eb8e9ad10750b2debc7449c196d8bf192b5732`, Android17 photo fixture/harness at
`baae54a41a5b2f04a4ae6a0f583af87b697e29ec`. See
[the packet](../evidence/ticket125/README.md). Both whole photo parents
43813578386/43815624179 complete10 normal methods/six groups, preserving every
original bound and the exact198-to198px cached anchor. Original Search parents
43812335808/43812338833 complete17 unchanged methods per SDK. Source43812333098
actually executes224 core tests/44 classes with zero failures/ignored; gateway
FROM-CACHE and lint0 errors/95 warnings/3 hints remain explicit. The reviewed
fixture/harness bridge changes no product files, admitted contents or native goals.
Both independent axes accept all425 original ZIP files/458 TAR files. The packet
copies151 source-bound files, plus its index/README. All earlier failed/cancelled
parents remain excluded, including the qualified stale-selection and slow fixture
observations; earlier duplicate-start and54px failure causes remain unproved.
Originals: `/mnt/storage/redsquare-android-artifacts/photo-pages125`.

#126 is complete: product/source/lint at
`aa59eb9ed93df50694c686c8bb77349422fcbb5c`, Android10 native at
`0b88d268a06e687feac78aa6b461000bd93ab1d5`, Android17 native at
`af3b0929e5255fcbc43c3a1834d09457ab7c4d17`. See
[the packet](../evidence/ticket126/README.md). Whole native parents43821550823/
43820713096 complete14 normal methods/five groups each, including both sorted-author
failure orderings, all eight original Following methods, photo continuation,
deadline and cancellation goals. Both independent axes accept all236 original ZIP
files/86 TAR files and123 indexed packet copies. The explicit queued-callback
counting erratum retains constructed payload counts separately, preserves numeric
bounds and recomputes Android17's original trace; do not call it an unchanged
old-counter pass. The three-AndroidTest source bridge preserves product/core/build/
harness and explicitly updates one approved partial-error label and readiness.
Source43819331801 actually executes224 core tests/44 classes with zero failures/
ignored, gateway FROM-CACHE; lint0 errors/95 warnings/3 hints. All five failed/
cancelled parents remain excluded. Originals:
`/mnt/storage/redsquare-android-artifacts/following-resilience126`.

Continue127–130 sequentially, then final131, without another approval. Public beta
remains0.1.131 until final combined qualification and signed delivery. No production
node/provider change or public financial write is authorized. Preserve the
canonical dirty checkout.

### Initial121 acceptance492c61b64, before the reopened navigation follow-up

#121 initially completed with both independent source/evidence axes reporting zero remaining
findings. See [the #121 packet](../evidence/ticket121/README.md). Current product
24db78cf0; source/core/lint77bb6d44f; native59dc7f351,3b1df5ddd and24db78cf0 through
exact reviewed fixture-only bridges. All eight complete images/profiles/composer/
Chat parents pass on Android10/17:181normal completions,30verified intentional
starts and one unchanged named API29Profile assumption. Selected images survive
real Activity replacement on post/reply/quote/privateChat/groupChat/avatar/banner,
with exactly one provider preparation, latest editable caption/Bio, encrypted
normalized drafts, original identity and zero implicit publication. Both axes
verify892native raw originals,980separate TAR members,939unique convenience
captures and55source originals, all indexes and assessor assertions. Source224/44
core and gateway FROM-CACHE qualification and lint0errors remain explicit. Chat
storage-only capture absence and archive-version collisions are qualified; every
original version is separately indexed. All reds, compile replacements and failed
whole parents remain retained without prefix acceptance. Two earlier Chat17
legacy-suite timeout causes remain unproved; final original10 completes111.326s
under120 and new2 completes11.984s under180. Public beta remains0.1.131; integrated
qualification and combined delivery belong to131. Originals:
`/mnt/storage/redsquare-android-artifacts/selected-images121`.

Continue125–130 sequentially, then131, without another approval. No production
node/provider change or public financial write is authorized. Preserve the dirty
canonical checkout; ordinary native QA remains agent-owned.

#120 is complete with both independent source/evidence axes reporting zero remaining
findings. See [the #120 packet](../evidence/ticket120/README.md). Native source
bbc3a1cf2, source/core/lint3bb29ee769, exact two-line fixture-only bridge. Six complete
composer/profiles/agreement-queue parents pass on Android10/17, with99normal
completions,20verified intentional starts and one unchanged named API29Profile
assumption. All eight new recovery modes restore exact text after actual process
death, retain prior Saved drafts and wallet/node, and publish nothing. Continuous
checkpointing, real failure/Retry, encrypted prior work, stale retirement and exact
queued signature/permission guards pass. Core224/44 and lint0errors pass with cache
qualification. Both axes verify653raw/688captures plus55source originals, complete
indexes and all assessment assertions. Original reds, intermediate passes, replaced
source builds and first failed composer fixture remain retained without prefix
acceptance. Public beta remains0.1.131; final integrated delivery belongs to131.
Originals: `/mnt/storage/redsquare-android-artifacts/unfinished-text120`.

Continue125–130 sequentially, then131, without another approval question. Ordinary
QA remains agent-owned. No production node/provider change or public financial
write is authorized. The canonical dirty checkout remains untouched.

#119 is complete at product cfac7287a and native6b231a4e, with complete Fileshare
Android10/17 and independent Standards/Spec source/evidence acceptance. See
[the #119 packet](../evidence/ticket119/README.md). Both SDKs complete9ordinary
classes/11methods, two normal process methods and one separately verified intentional
start with distinct PIDs. Delayed acceptance retains actual foreground ownership
for61/63samples, completes150007 exact bytes, or real pending notification Cancel
ends the original token with0grants/chunks/bytes and retained draft. Core224/44 and
lint0errors pass. Invalid Android10 setup and a replaced slow source build remain
retained and excluded. Current public beta remains0.1.131.

Continue #125–#130 sequentially, then integrated qualification/beta #131, without
asking for another approval. Preserve all prior deadlines, native goals and
physical/OEM/live-service/Play qualifications. No production node/provider change
or public financial write occurred. Canonical dirty checkout remains untouched.
Originals: `/mnt/storage/redsquare-android-artifacts/fileshare-accept119`.

## Completed first review-remediation ticket #118, next #119

The owner approved specification #117 and children #118–#131, then requested
implementation on 2026-11-15. First ticket #118 is complete with independent
Standards/Spec source and evidence review reporting zero remaining findings.
See [the #118 packet](../evidence/ticket118/README.md). Product source40c9b215f;
exact native source3a5cd747 differs only in test VIEW-delivery flags. Both complete
Talk runs pass: Android10 `43736794457`, Android17 `43736791635`. Per SDK: 14
ordinary classes/25 completions, two normal process completions and one separately
verified intentional start with distinct PIDs. Actual peer audio remains silent
and video absent after restored Off choices, with positive PCM after explicit
Unmute. Source/core/lint checks pass; original TalkDraft format is unchanged.

The fixture's explicit observer isolates the separately tracked #123 account
lifetime race. Failed earlier parents and the superseded draft-field variant are
retained, without partial-run acceptance. Physical/OEM, live service/provider and
Play gates remain open. No production node/provider or public financial write.
The canonical dirty checkout was untouched.

Work remains one ticket at a time. Next ready #119 concerns accepted incoming
Fileshare foreground ownership; it has not been implemented here. Twelve behavior
tickets plus final integration/delivery #131 remain. Native dependency edges block
#131 on all unfinished behavior children. Public beta remains 0.1.131; no partial
beta was published for #118. Keep #1/#36/#55/#84/#86/#105 and parent #117 open.
Originals remain outside Git at `/mnt/storage/redsquare-android-artifacts/talk-prejoin118`.

## Delivered feed refresh spacing, beta 131 (#116)

[Signed beta 0.1.131](https://davidengelen.nl/redsquare/) removes the extra gap
between the feed tabs and the transient refresh-success strip. It preserves the
original viewport overlay, pointer pass-through and strict reading position,
including feedback dismissal and opening/returning from a post. Shared status
bars retain their normal spacing. No separate layout row or no-overlap claim.

See [the #116 packet](../evidence/ticket116/README.md). Signed product source is
`d6b8083941d126377bf9e9d1a3f77c8dec7cadc6`; APK SHA256 is
`260634ed86a1487482e097611f11fa0a737a9ea7120bc43e3113ffc385f9ccc4`,
94,089,760 bytes, with the established signing certificate. Current public
canonical/fresh latest, immutable manifest, exact page and downloaded APK bytes,
version and signature pass actual verification. Both independent delivery reviews report zero findings in the packet.

Complete Android 17 run `43678447389` uses exact product d6. Complete Android 10
run `43693979501` uses `71c117ea9e4bd4e0f6697d5288fc7e2fcc5a60bb`, differing
only in the declared Fileshare notification test operator and #116 evidence.
All ordinary product/core/resource/build/workflow/protocol source equals signed
131. Each complete run covers 318 classes and 251 archives, all inherited goals
and zero-gap feed geometry. Independent Standards/Spec reviews reproduce every
assertion, fresh ZIP digest and indexed original, plus the actual late-rejection
CLI check. Original Android 17 admission inputs remain immutable.

Actual signed 127-to-131 updates pass on both SDKs with independent review.
This is not direct 130-to-131 or a separate pending module-observer proof.
The inherited #115 classification qualification, one API29 Profile assumption,
unavailable Chat archive and four missing legacy failure captures remain explicit.
Earlier failed whole10 parents and unproved causes are preserved, without prefix
acceptance or relaxed goals. No original frozen-collector PASS is claimed.

Stop after #116 until the owner requests another ticket. Keep #1/#36/#55/#84/#86
and #105 open. Physical/OEM, real node/provider/schema/funding and Play gates
remain. Source-only Vault rental restoration stays UNDEPLOYED. No node/provider
operation or public financial write occurred. Ordinary development QA remained
agent-owned; the canonical dirty checkout was untouched. Originals remain outside
Git under `/mnt/storage/redsquare-android-artifacts/feed-notice-fix`.

## Earlier combined Vault/Store and Talk UI delivery, beta130

Ticket115 is delivered in [signed beta 0.1.130](https://davidengelen.nl/redsquare/).
All approved native slices106–115 are complete. Stop here until the owner's next
request. Keep parent105 and1/36/55/84/86 open for their remaining real-release work.
The owner will review the delivered APK; ordinary development QA stayed agent-owned.
Canonical dirty checkout was untouched. No node/provider/Play activation or public
financial write occurred. Source-only Vault rental restoration remains UNDEPLOYED.

The [115 evidence packet](../evidence/ticket115/README.md) is the maintained entry
point for source, package, actual public delivery, signed updates, qualified native
acceptance, independent reviews and preserved unsuccessful runs. Compiled product
010aa0b3,94,089,760-byte APK SHA78720151b1c10772dfef36684a3d8be6a1718d519847a6db5a9df459feb60a7e,
established certificate6ca1209bcbba661943f7b683d48b2f58493f13851c760c8d80d1521ac0ee79a2.
Candidates 128/129 are superseded and must never be promoted.

The owner's Talk screen feedback is implemented in the actual app: a distinct
Share/Copy invitation card, truthful clipboard feedback, accurate empty-host room
status, full-width lone preview and persistent spaced controls. Above font1.3,
controls use two rows and invitation actions stack. Both SDKs pass12 real viewport/
theme/text cells each,48dp targets,12dp gaps,16dp End-call separation, whole-word
layout and clipboard checks. Two17 frames have a qualified system clipboard overlay.

Whole native17 primary43656409473 at010 and10 primary43668944254 at ca4217e1 both
succeed. Independent reviewers verify all six ZIPs, 3,061 extracted members and 2,743
indexed originals, and re-execute all qualified assertions. Each SDK covers318
classes,251 archives,44 deliberate interruptions and43 continuities. Normal
completions are344/345; observed identities830/831 comprise825/826 terminal-or-
assumption identities plus five verified intentional starts. All native deadlines
and normative goals remain unchanged. Core224/44 passes at unchanged source.
Both current Wallet traces have20 balanced Main merges and zero crypto underneath.

IMPORTANT: original frozen collectors FAILED their classification of those five
intentional starts. Exact failure outputs are preserved. The separate committed
assessor reports QUALIFIED_PASS_IDENTITY_CLASSIFICATION and runs every original
later validator. No normal completion is fabricated; the original prospective
literal frozen-PASS condition was not met. Accepted17 retains its exact native 010/
assessor 77/old contract+erratum reference; current10 uses native ca4217e1/reporting
f6f8c4b0/new harness pin. Do not evaluate17 against updated10 input files. The
external frozen130-android17 reference has18 exact Git blobs and private HEAD77,
with the existing object store read-only. Every assertion and the identical summary
reproduce there. Never pull, check out, commit or push that temporary reference.

The last failed10 parent43658180588 records an Android system abort in the final
Chat-alert case, then an unbounded run-as archive hang until the 120-minute job bound.
The OS cause is unproved. Nativeca4217e1 bounds serial/archive capture and collects
bounded diagnostics before archival on failure, preserving timeout-window order,
native commands/criteria/deadlines and configuration. The only contract change is
its whole-harness source hash. Host regression and fresh Chat-alert focus pass;
failed/canceled parents and successful prefixes supply no acceptance.

Actual signed 127-to130 updates43657102973/43657105150 pass with108 indexed originals,
wallet/draft/cache/Light preference/debug isolation and ten pending Store/Vault
records plus exact mint/offline/export originals and reconstruction. Both reviews
accept them. The separate signed unsafe-fixture emulator observer is removed from
origin; timestamped fresh/canonical404 observations are limited, without a global
purge claim. Native source bridges prove ordinary product/core/resources/build/
workflow/protocol equality to the actual signed 130 artifact.

Public latest 130, immutable manifest/notes/page and full downloaded APK bytes,
version and established signature pass actual verification. Public delivery review
is recorded in the packet. Inherited API29 Profile assumption, unavailable Chat
archive and four missing legacy failure captures stay explicit. Real physical/OEM,
community node/provider/schema/funding/Play checks remain under36 and OWNER_INPUTS.
Vault/Store require a compatible selected node; source proof does not activate one.

Whole originals and working material remain externally under
`/mnt/storage/redsquare-android-artifacts/vault-store-planning`. The proof branch
proof-vault-store115-5d035f4 was held at native ca4217e1 so workflow/source/metadata
match; reporting f6f8c4b0 was public separately. Later documentation commits do not
change any accepted runtime input. No new implementation or beta is authorized
until the next owner request.

## Completed integrated rentals #114, next #115

#114 is functionally complete with final Standards/Spec review finding no
outstanding issues. Review base `e5669b50f55aad4620a4527a5f6304de268843c4`;
product `54a188eac885ebdb11962e0a31f76bf72eb27b97`, complete execution source
`ced166d8cfe1961d60a98ac63a6e85cbad1310e9`. Later commits are evidence/docs.
[Packet](../evidence/ticket114/README.md) retains38whole originals, six accepted
current-source scopes, exact source comparison and explicit qualifications.

Complete Seller10/17 runs43612128463/43612131229 pass12ordinary classes/21cases,
24viewport cells and two three-phase process proofs each. Complete Purchase10/17
runs43612123720/43612126072 pass12classes/50cases,36cells and two three-phase
proofs each. Vault reading10/17 runs43612292455/43612295245 pass4classes/10cases
and12cells. Full core224cases/44suites has no failures/skips. All original deadlines
remain. Provider-active older loans stay readable alongside newer signed grants;
no expiry ranking alone establishes active access. Browser holdings need no local
buyer journal, and remote actions wait for current discovery. Offline copies stay
immediate and cannot be remotely recalled.

Both final independent audits accept functional114closure. The declared source-only
`integrations/saito/vault-rental-recovery.patch` remains UNDEPLOYED. Actual isolated
Archive/SQLite/WASM and fresh patch rehearsal do not establish live/community or
actual deployed-schema/runtime acceptance. #36/OWNER_INPUTS keep those gates open.
No production node/config/database/provider or public financial write occurred.

Continue sequentially with #115. No partial beta; public delivery remains 127.
Finish native design/performance/integration, namespace rental payment fixture/
screenshot basenames (current ordinary assertions pass, but old/new scenes reuse
some image paths), and freeze expanded complete Android10/17 expectations before
final executions. Preserve inherited validators/deadlines and originals. Verify
actual signed127-to-next wallet/draft/offline/pending-operation continuity and
publish one exact combined beta after independent review. Keep1/36/55/84/86open.
Ordinary development QA is agent-owned; do not request phone tests or repeated
implementation confirmation. External working material/whole originals and
concrete115polish observations remain in
`/mnt/storage/redsquare-android-artifacts/vault-store-planning`.

## Completed seller currency/proceeds slice #113

Review base4f7b9923ea214b18cb76a9193c238ae232839b84. Final product
9452b92ee152f764c94b28244de8c6320191ade6. Both independent source axes report
zero remaining findings. Core215/43passes. Complete current-source Seller10/17
43597074144/43597074058 each pass18cases/24cells/two3-phase process proofs.
Complete Purchase10/17 43597073961/43597073910 each pass34cases/36cells/both
3-phase process proofs. Focused history10/17 43597074151/43597074071 pass2cases.
Every original digest/member is exact. See ../evidence/ticket113/README.md and
its run ledger for all source-qualified failures, reviews and service limits.

Actual seller currencies, pending/eligible proceeds, signed whole-eligible
quotes, real device authentication and exact manual-withdrawal recovery are
implemented. Recorded request is not actual external payout or SAITO-fee chain
inclusion. Missing external net quote remains explicit. Paged history preserves
legacy100records, uncertain originals and cross-page fee reservations. Actual
513-sale and101history source/SQLite/WASM fixtures cover the scale regressions.
Authenticated orphan-page recovery handles absent/partial index commits without
changing originals or financial authority. Actionable rows stay above remote
balances. Earlier local daemon/client failures are not accepted as passes;
hosted current-source builds compile and execute all tests.

113 development is complete; STORE_LIVE/OWNER_INPUTS retain real manual treasury,
provider/funding/operator/community-runtime/ARM-OEM acceptance. No activation or
public financial write. The combined beta remains115, public beta127 unchanged.
Next ready slice114: integrated Vault/Store rentals and actual access lifecycle.
Continue #114then115without another owner permission question.

## Completed alternate-payment slice #112

Review base: `a60cd323cf0c46b965fbbc986394d77a73ada2fb`.
Final product source51bd948439727262ecbd1386cbd8f8881f10fbe4; final observer7a17cf8bcd233bf673c9e40395f509034c10d02e.
Both source-review axes report zero findings. Core209/42 and main/native compilers
pass. Complete10run43582567828 at7a and complete17run43580633625 at51bd each pass
34ordinary cases,36viewport cells and both three-phase actual process proofs.
All99/101ZIP and403captures per OS are exact. Separate7a17probe43582567886 passes
24cells. The reviewed test-only production-object bridge is explicit; it is not a
complete7a17run or assembled prefix. See [the112packet](../evidence/ticket112/README.md).

All seven source methods have native reviewed/PIN/invoice/exact-delivery coverage.
Immutable original orders recover read-only through late/expired/closed invoices,
outages, conflicting replies, remote treasury copies missing and actual process
loss. Unpaid history is distinct from payment/settlement/delivery. Definitely
unsent orders can be discarded. Public SAITO/USDT remainders authenticate without
the prior buyer's private invoice, including an independent different buyer.

Preserve every source-specific original failure. The final native observer enters
text only after actual focus/IME readiness and verifies quantity around dismissal.
The exact prior reset cause is unproven. EncryptedLocalFile now allocates actual
bounded open-file length after an inherited read loop exposed5MiB allocations
under16MiB memory. GCM/AAD/limits/format and all original deadlines remain intact.
Full shared-application regression remains115. No hosted/local run is active.

Provider compatibility artifact is source-only and not deployed. Live activation
requires one ledger writer or equivalent coordination. Actual funding/provider/
community-runtime/OEM gates remain under36; public observation enabled:false.
No public financial write or new beta. Continue113, then114, then115 and the one
combined signed beta. Owner phone review is for that release, not development QA.

For115polish, inspect the quantity IME action/lower purchase controls while the
keyboard stays visible, along with111's image-preview/cost placement and actual
normal/reduced motion. Observers explicitly close IME and do not establish every
control reachable while it remains open. The native drag-handle tooltip is visible
in viewport captures; distinguish real user interaction from test focus effects.

## Completed Store selling #111, next #112

#106–#111 are implemented and verified. See [111 evidence](../evidence/ticket111/README.md).
Review base: `c6157dd47a469923b3c7e9a1511cb27742c87f18`.
Implementation: `696a1a4759ccad3fa0e30248abfd990bb5d6c1f5`.
Both final seller runs `43562045080` / `43562098065` pass nine cases, twelve viewport
cells and all three distinct-PID process phases. Both final catalogue runs
`43562047939` / `43562050409` and earlier wallet regressions pass. All original
artifact/capture bytes are checked. Core 201 cases and both independent reviews
pass. Preserve the ledger's original failures, observer-exit and protocol/runtime
qualifications. No public financial write or beta delivery is inferred.

Continue 112–115 sequentially without another per-ticket confirmation. #112 owns
all actually offered alternate-currency buyer methods and recoverable payment.
The public beta remains 127 until 115's combined signed delivery. For final native
polish in 115, inspect image-creation cost visibility: the large preview can put
the deposit/fee below the first viewport, although the body is scrollable. Final
normal/reduced motion, viewport/keyboard/accessibility and full shared-source
regression/update gates remain required. Ordinary QA stays agent-owned.

## Completed Store purchase slice #110, next #111

#106–#110are implemented and verified. #110is closed;#111is next.
Review base:8810152674202ff0ce09c4ce59926026624b3e87. Purchase source:
c2baf1dd517834fd0a4c52ac96a7a2fcbaeeef24. Final media-test/evidence source:
29fd040163c5e36e407d438a20917f5026fc25b9. Both main production trees are identical.
See [110packet](../evidence/ticket110/README.md) and all original failed sources.

Both purchase runs43547321240(10)/43547323949(17) pass12ordinary native cases,
12actual viewport cells,3separate distinct-PID process phases and187core cases
with0ignored/failures. All75/77ZIP and156captures perOS are byte-exact. Complete
wallet regressions43547485799/43547488665pass; all87/89ZIP and542/652captures are
exact. Complete final catalogue runs43549190857/43549193046pass8classes/13cases/
12cells;84/86ZIP and139captures perOS exact. Both review axes:0remaining findings.
The combined24-cell action matrices and representative financial states/final
red covers are inspected. Viewport proof declares zero recomposer/system motion,
not production clock/OEM acceptance. No successful partial tails are assembled.

Implemented: exact SAITO escrow/funding/fees, deliberate review before PIN/signing,
wallet-wide durable original-order reservations, separate payment/settlement/current
asset observations, read-only recovery/refunds and responsive Orders. An obsolete
reader cannot overwrite newer durable results:context/job/read generation checks
run under SaitoLocalState.lock immediately before persistence. Older-history
continuation is durable/prioritized; unbridged receipts stay historical. Exact
creator/asset/quantity/positions are required. No count-based arbitrary-NFT success.
Store fulfils NFT/price buckets, so native review discloses matching-seller stock.

110is closed with its accepted evidence;verify111native blockers=0and claim it. Continue
111–115sequentially without another owner permission, then one combined beta.
Public beta127 remains;none built/published for Vault/Store. Keep issues #1/#36/#55/#84/#86 open.
115must append110's3ordinary classes/12methods and all3StorePurchaseProcessRecoveryTest
phase identities to the frozen full catalogue alongside106–109and later slices.
Real funded/provider/full-community-runtime results remain STORE_LIVE. The pinned
refund reference needs its explicit input-copy adapter; do not claim a deployed
refund or activate nodes/providers/spend public funds to replace owned proof.

## Completed Store catalogue slice #109, next #110

#106–#108 are closed and verified. #109 is complete and ready for tracker closure; #110 is next. Review base:
`4c6a2d91a69e14ce4468a15a6ced737945771d7a`. Continue the entire approved
#109–#115 sequence, one issue at a time, then one combined beta without asking
for per-ticket permission. Public beta127 remains unchanged.

Current implementation HEAD: `4b231c758e9f11e0cb20db097990ef5368b35bec`.
Core has179passes/0ignored; main and AndroidTest compile separately. Both review
axes report0remaining findings in the full-base implementation and all later
deltas. Source `8ae4b3c28604f5253c1391bf42e3a21cfd49d2d8` has complete successful
Store runs43534824427(10)/43534821192(17):8classes/13cases,12actual viewport cells,
83/85ZIP and137/137captures all byte-exact. All rendered product viewport
combinations, image/history, private origin, timeout and anchors were inspected.
Both actual anchor receipts are411dp before/after product and module returns.
Stack-link regressions43533770667(10)/43533766215(17)pass on unchanged shared
production source8fc3aa351, exact receipts/captures inspected. Keep every original
failure and its qualification in [the packet](../evidence/ticket109/README.md).

The final detail-sheet source4b231c758 has complete successful native Store runs
43537032310(10)/43537029251(17), each8classes/13cases/12viewport cells and179core
cases with0failures/ignored. All83/85ZIP and139/139captures are byte-exact. Both
actual anchor receipts remain411dp before/after. The final sheet shows selectable
exact references with reachable Done; actual final images are inspected. Both
review axes report0remaining findings after the complete base and final deltas.
See the accepted packet for every original failure and precise qualification.

Close109with its implementation/evidence, verify110native blockers=0, assign110
and implement SAITO buying/orders next. Then111–115, one issue at a time, with no
new owner permission. Ordinary development QA stays agent-owned. Public beta127
remains until the single combined115delivery; no intermediate catalogue beta.

Actual public Store read on2026-11-14 uses a fresh disposable identity, returns
24rows and the exact native core parser accepts24/ignored0; see public-read.json
in the packet. This is read-only transport+JVM parsing, not an Android public-node
journey, unspent custody, fulfilment, payment or full initialized frontend proof.
The key was not stored/logged. Owner-node Store is unavailable; never auto-select
or activate a service. Exact service advertisement is case-sensitive `Store`.

Implementation preserves exact signature targets, original signed asset/terms/
image, selected-node stock report, seller active/sold filters/empty identity,
temporary URL-node context, encrypted unsent seller drafts and immediate nested
origins. Root linked-state holder prunes abandoned scenes to the live predecessor
chain/current Stack origin after identity/node readiness. Released StackLinkEntry
serialized fields are unchanged. Defer catalogue measurement until the real page
exists; internal popped paths are pruned and bounded. Catch nested peer timeouts
then ensureActive on the enclosing coroutine so real cancellation stays obsolete.
The common Chat fixture wraps owned setup and independently restores state despite
assertion failure. Actual FrameIconButton names are semantic text (Back), and the
profile navigation name is Your profile. Use real lazy-list scrolling before
locating lower/higher controls at large font. Heavy local core/main/AndroidTest
compiler phases must run separately; one combined daemon loss is not evidence.

References execute isolated pinned/deployed routes, browser builders/serializers,
and actual WASM0.3.15 listing creation with qualified wallet adapters. Basic listing
has4inputs/4outputs (a normal zero slip as well as the NFT tuple); P2SH is00+hash.
Two signed alternatives at2.5/3.75SAITO share the same owned original input and do
not assert simultaneous unspent listings. The owned transport peer identity is
not the reference Store identity. Financial tickets must bind the actual Store
counterparty and current state; original-term reading is not checkout authority.
Source pin0db0062d873369dc013046ed77c97410b5683b64; all working artifacts external
under vault-store-planning. Preserve provider/device/full-client qualifications.

Ticket115 must append every new106–109and subsequent native class/method/process
identity to its frozen full catalogue before complete final shared-source proof,
actual signed127→new upgrade and exact public APK/manifest/page delivery. Preserve
all inherited deadlines and qualifications; no assembled successful partial tails.
No node/provider/Play activation, public financial writes or community sends.

## Completed upload/key slice #107

#106 and #107 have complete focused Android 10/17 acceptance and independent
reviews. See [106](../evidence/ticket106/README.md) and
[107](../evidence/ticket107/README.md). Final107proof source:
`f9225502dab0f2a204534160e8c7282400557ff3`; runs43466897529/43466903331.
Each includes17native cases in12classes,12viewport cells and the three-phase
real-process protocol. All160core tests and affected import/Talk/Chat/Fileshare
regressions pass. Both review axes report0remaining findings. Preserve original
failed runs and their exact qualifications, particularly real Android10 keyguard
handling and retained Offline-filter observations. The native file cap is4MiB;
WASM factory compatibility is not a funded consensus mint or real provider proof.

Continue109–115 sequentially without another owner confirmation. #108 used the
107closure commit as its review base. Ticket115 must append all new106/107/108classes/process gates
to its frozen full catalogue, preserve inherited deadlines/outputs, and perform
complete final shared-source application and signed update/public delivery proofs.
No Vault/Store beta is built or published; public beta127 remains. VAULT_LIVE
stays unchecked in36/OWNER_INPUTS.md. Do not activate providers or spend public
funds to replace controlled verification.

## Completed advanced Vault slice #108, next #109

#108 complete product source:`e7f4a5d93cb8205d658e1d461f25b1a04863c47d`;
review base:`acf61b62e5370afa7afc16bc6e2eeabc82db1422`.
Both complete same-source runs43513916895/43513920607 pass23native classes,
38cases,36advanced dialog cells, inherited106/107read/upload cases and3-phase
actual-process recovery. Distinct PIDs retain the original candidate/file.
All172core cases pass, no ignored tests. Both review axes report0remaining
findings. No partial/tail assembly. See [108packet](../evidence/ticket108/README.md).

Implemented: strict compatible custom source/witness editor and native presets;
whole-key permanent transfer/reservation/PIN/original retry/exact inclusion;
creator-bound rental-master mint/read and signed path/first-renter/expiry/loan
foundation. Independent WASM vectors verify numeric/script commitments and
standard/custom/rental mint and transfer compatibility. Review/native regressions
fix full-size custom candidate recovery, official output numbering0/1/2 for
held tuples3/4/5, lost custom/rental upload-answer reads, duplicate Wallet test
calls, retained title reachability, and cancellation dropping replacement file
discovery. All original failed runs and qualifications remain retained.

Continue109–115 sequentially without another confirmation, then one combined
signed beta. Public beta127 remains; none built/published for Vault/Store yet.
115 must append all106/107/108classes/process methods to its frozen catalogue,
including both rental-master and discovery-restart methods, before complete
shared-source application, signed-update and public delivery verification.
VAULT_LIVE in36/OWNER_INPUTS remains unchecked for actual provider/funded chain,
permanent transfer/rental, ARM/OEM and fully initialized community-client results.
Do not activate nodes/providers or spend public funds. Keep1/36/55/84/86 open.

## Delivered native Saito Talk #104

[Signed beta 0.1.127](https://davidengelen.nl/redsquare/) adds direct audio/video
calls from private Chat and group rooms with invitation links. It supports
three-party media, participant changes, microphone/camera controls, camera
switching and audio output. Active calls have Android return/hang-up controls.
Voice continues in background and with the screen off; camera pauses outside
visibility. Process loss interrupts the call. Wallet, node, drafts, Chat,
Fileshare and native navigation are preserved.

Compiled product/signed APK and update evidence use
`3ad638b33be448a2672f7907590c8971a8ba774c`. Complete verification uses
`96c71daec98336457721a189b3423019d9b74410`. Exactly four test/fixture files
differ; all 223,477
other Git entries, product/resources/build/harness/frozen inputs are identical.
Independent static reviews reproduce the canonical LFdigest. The test correction
positively retires old routes and observes a fresh held handshake while 7 likes
are displayed and 0 frames sent, preserving the 2-second immediate-count and
20-second transmission goals. A held Relay reply also leaves the reader free
for exact ACK8810 within the original 5 seconds, retaining the 15-second gate and
private reaction/forwarded-state assertions. Owned reply workers release and
terminate before local state restoration. All 150 core tests pass. Original
negative results stay retained without reusing successful partial partitions.
Android 10 run 43370655497 passes 687 identities/275 normal
completions; Android 17 run 43370658411 passes 688/276. Each verifies 254 classes,
212 archives, 39 deliberate interruptions and 38 continuity records using the
unchanged frozen collector. Independent Standards/Spec reviews report zero
remaining findings and accept 2082 complete indexed originals plus 96
signed 83-to127 update originals. Inherited API29 Profile assumption, unavailable
Chat archive, four missing failure-only captures and API29 permission-shell
qualification remain explicit. No partial SDK assembly or goal/deadline waiver.

Pinned Saito callback routing now uses one authenticated physical node connection
per wallet/exact endpoint with independent feature lifetimes and process-wide
positive nonwrapping request IDs. Random seeding reduces, without guaranteeing,
cross-process uniqueness. Passive saved-work observations retain unresolved
posting errors until verified durable progress. Native positive error/Retry,
exact original recovery and real before/after receipt process loss pass.
Original failed/cancelled evidence is retained; the earlier blank-wallet cause
remains unproved.

Actual public 91,852,583-byte APK SHA256:
`adb4b1a58c03e399f08107f0a6add82985d23df720a4c7900812417bd4fc1b1b`.
Established signer, optional camera/microphone hardware, exact public latest,
manifest, notes, page and downloaded bytes/signature pass independent delivery
reviews. Candidates 117–126 are superseded; 121 has no package.

Owned peers execute pinned official Saito bodies with explicit adapters and actual
transport/media observations. Real ARM/OEM audio/video quality, selected-node
Relay/Stun, real TURN/NAT, fully initialized community frontends and default
third-party HTTPS association remain OPEN as TALK_LIVE under #36. Provider, Play
and closed-app gates stay open. No node/provider/Play operation, public Saito
write or repeated owner-phone development QA is claimed. Keep #1/#36/#55/#84/#86 open
and stop after #104.

Review base c02fa1e3fb795b7e252f0973235bfc852ec891b4.
Sole writer /mnt/storage/redsquare-android-artifacts/redesign86 on
codex/unified-redesign. Canonical checkout and unrelated work preserved.
Raw originals and helpers are external under talk-native. Implementation and
evidence were pushed to codex/unified-redesign at
`e34f1fb20e9c393ec1f6a3b292d81e21f472f970`. Issue #104 was closed as completed
at 2026-11-13T07:11:25Z after actual public delivery and branch verification.
The final documentation attestation is current HEAD; no product or test inputs
changed during closeout. See [closure receipt](../evidence/ticket104/closure.json).
Parents #1/#36/#55/#84/#86 remain open. Stop after #104.

## Delivered native Fileshare #103

[Signed beta0.1.116](https://davidengelen.nl/redsquare/) is public. Private Chat
supports native compatible live files: system picker, explicit acceptance,
progress, exact Cancel, background/screen-off notification and Save as. Both peers
must be online; no offline delivery or transparent process-death recovery claim.

Review base d46cce88b800639ffffe1ae60af5ae509e121676. Compiled product/source
0e7249cba0209c61a33e91f76245ae45fabac621; verification17 is test-only
f01ae5654e2b01ef40321ab440664c57fe40edda. Exactly PolicyCenter, SocialPushTap
and PostComposerFocus AndroidTest observations differ. Production/build/harness/
other tests are byte-identical, all original assertions/bounds retained. Original
composer transition cause remains unproved; failed/cancelled runs stay retained.

Both complete3-job SDKs and UNCHANGED frozen collector PASS:
10 run43140879123,663identities/239classes/197archives/259normal;
17 run43150151913,664identities/239classes/197archives/260normal.
Both38intentional interruptions/37continuities, with inherited qualifications.
Both independent final acceptance reviews verify1,938 complete originals and96
signed83-to116 update originals. Focused proofs cover all nine file classes,
12viewport cells,4MiB exact unpaced browser bytes, real screen-off and seeded
separate-PID recovery. Browser class bodies/native fixture signer are controlled;
not a fully initialized community webapp or live-peer process-death experiment.

Actual signed updates retain wallet, exact draft/cache/preference and debug
isolation. Candidate116 is91,442,703bytes, SHA256
`3e412f1f4564a4c42b5996d32a44017c34c54c516412bc6f6cdd0d9092077e64`.
Public latest/immutable manifest/notes/page/download match at05:09UTC November12.
Delivery receipt: docs/evidence/ticket103/delivery116/verification.json.
Both postpublication independent delta reviews PASS at05:12UTC, recorded in
delivery116/reviews.json. Issue103 implementation, acceptance and delivery are complete. Never promote
113/114/115. No new candidate build is required for docs/test-only changes.

Sole writer checkout /mnt/storage/redsquare-android-artifacts/redesign86, task
branch codex/unified-redesign. Implementation/evidence and final closeout receipts are on this branch; the
final closeout documentation commit is current HEAD. Raw artifacts stay external under
/mnt/storage/redsquare-android-artifacts/fileshare103. Canonical checkout and
unrelated work preserved. Monitoring sessions are completed, no build/test active.

FILESHARE_LIVE is retained unchecked under36 and OWNER_INPUTS; the exact parent
row is preserved in release36-qualification.json. Issue103 is CLOSED as completed
at05:14UTC November12 with the committed acceptance/delivery proof in its body.
Parents1/36/55/84/86 were verified OPEN after closure. STOP until owner
requests another ticket. No node/provider/Play operation or public Saito write.
Do not ask owner to repeat ordinary phone QA. The maintained data-flow inventory
has a dated Fileshare addendum; final operator/retention/declarations stay under36.

## Delivered native Stack links #102

Signed [beta0.1.112](https://davidengelen.nl/redsquare/) opens approved public
Stack article, author and root links inside the native module. Exact signed
article lookup does not depend on the newest discovery page. The URL source is
visible without overwriting the saved node; Back restores the originating post
and reading state. Unavailable articles retain Retry and an explicit website
Open original. Ordinary external URLs and deliberate publication/access stay
external. Loading-image Retry taps cannot activate the parent card; a loaded
image remains a normal article link.

Complete three-job Android 10/17 runs43073588639/43069531194 pass with652/653
identities,229classes,195archives,248/249normal completions,37deliberate
interruptions and36continuity records. Acceptance is explicitly frozen goals
verified with the independently reviewed archive-partition catalog erratum:
the new Stack-link archive was catalogued under Social but the immutable harness
runs it in Chat. Both original verifier failures and frozen files are retained;
all194 inherited paths/goals/deadlines remain. The inherited API29 Profile
assumption, unavailable Chat archive and four failure-capture qualifications remain.

Compiled source0fd2133e7 is also the complete17 source. Complete10 source8612758a2
changes only the synthetic draft cleanup hook to use the existing store lock;
all native test bodies and production/harness are unchanged. The reviewed source
bridge preserves the actual earlier failure and its unproved precise cause.
Actual signed83-to112 updates pass on both SDKs, retaining wallet, exact unsent
draft, offline post, Light preference and distinct debug identity after cold launch.
Both independent final packet reviews pass after verifying1884 complete-run and
146 signed-update originals. Candidate111 is superseded and must never be promoted.

Public latest, immutable manifest, notes, page and actual downloaded42,683,434byte
APK match SHA256`6ba40a6b25f83e204339e570a2149931470183baed5f0f9b1ef675d007b0b4cb`
at19:21UTC November11. The [ticket102 packet](../evidence/ticket102/README.md) records source,
qualified complete results, original failures and delivery receipts. No
owner-phone/OEM, provider, Play, live Saito write or production node change is
claimed. Keep #1/#36/#55/#84/#86 open and stop after102.

## Delivered fast-scroll correction #101

Signed [beta 0.1.110](https://davidengelen.nl/redsquare/) removes a measured
main-thread wait while drawing post actions. The reactive busy-status read now
uses SnapshotStateMap directly instead of waiting on the lock held by background
durable storage. Actual operation claims, identity changes and journal writes
remain serialized. Appearance, animation and transaction formats are preserved.

Actual traces identify a34.4ms busy-read wait behind FileDescriptor.sync. The
controlled native regression fails on old source at8375ms and passes on Android10/
17 at163/434ms while the owned durable transaction remains pending. Three
post-fix scroll rounds contain zero such monitor-contention events, versus4/1/3
before. Cold emulator timing remains mixed, including a worse151.73ms sample.
This establishes removal of one measured stall, not physical smoothness or a
controlled general FPS gain. No profiling SDK is added to the ordinary APK.

Both complete three-part Android 10/17 runs43040719802/43040725444 pass at
`75920db2d63eff0d3cc5b2e621609c5bd13349ac`. The unchanged pre-run101 verifier
accepts651/652identities,228classes,194archives,247/248normal completions,
37deliberate interruptions and36continuity records. The inherited API29 Profile
assumption, unavailable Chat archive and four failure-capture qualifications
remain explicit. Actual signed83-to110 updates43038821274/43038826400 preserve
wallet, exact draft, cached post, preference and separate debug identity.

The APK is42,650,666bytes, SHA256
`dd548a3f6d4abb37b94aad25d1073e2be428c30376e79a3fdb0b776201b37414`,
compiled from`64494ef9e`. Reviewed source bridges retain that exact artifact
through CI dependency provisioning and one existing JVM observer correction.
All original failed/cancelled runs retain their outcomes; none contributes partial
acceptance. Both independent final acceptance and delivery reviews pass with zero
findings. Public latest, immutable manifest, notes, page and downloaded bytes match.

The [ticket101 packet](../evidence/ticket101/README.md) records original evidence,
source bridges and limits. No owner-phone QA, live write, node/provider/Play
operation or physical/OEM acceptance is claimed. #101 is complete. Keep
#1/#36/#55/#84/#86 open and stop until another issue is requested. Preserve the
canonical checkout.

## Delivered robust display names #100

Signed [beta 0.1.109](https://davidengelen.nl/redsquare/) resolves available public
author names across feed, conversations, profiles, activity and Chat. The reported
keys resolve to digirok@saito and CryptoKen@saito through the official Saito name
directory. The owner node returned empty reverse maps for both accounts during
actual read-only comparisons.

Directory labels are separate from authenticated registered ownership. The app
retains exact public keys for identity and actions, shows name provenance in
Identity details, and preserves the strict current-registrar verification and
verified-name cache. No historical signer was added to trust. The optional
saito.io directory uses a separate read-only identity and can be disabled under
Settings, Node without changing the selected content/Chat node. Provider caches
are independent; visible names retry after transient errors and survive ordinary
navigation and offline reading. Draft data-flow documentation records the lookup.

Both complete three-part Android 10/17 runs pass on `759f46f7e`: 650/651 frozen
identities, 227 classes and 193 archives per SDK, with all inherited goals and
deadlines retained. Both independent final Spec and Standards reviews pass with
zero actionable findings. Actual signed 83-to-109 updates preserve wallet,
draft, cached content, preference and separate debug identity on both emulators.
The immutable APK is 42,650,666 bytes, SHA256
`6d3a7cb431815c6338f5bd84fca633ccd10f258bcf3653241e74ee0910a5fdb3`,
compiled from `de0ae9b60`. An exact source bridge retains that APK across two
reviewed instrumentation-only corrections. Public latest, immutable manifest,
page, notes and actual downloaded bytes are verified.

The [ticket100 evidence](../evidence/ticket100/README.md) retains original failed executions,
source bridges, complete results and delivery receipts. The inherited Android 10
Profile assumption, unavailable Chat archive and failure-capture qualifications
remain explicit. Fresh agreement checkpoints have no prior receipt; its narrow
restoration correction relies on the original failing checkpoint and source review.
Later isolation captures preserve the reading anchor; the original five-second
assertion establishes the next label, without separate native ink/timing proof.
No physical/OEM/provider/Play acceptance or production node change is claimed.
Issue #100 is complete. Keep #1/#36/#55/#84/#86 open and stop until another issue
is requested. Preserve the canonical checkout.

## Delivered native Stack reading #99

Signed [beta 0.1.108](https://davidengelen.nl/redsquare/releases/108/redsquare.apk) replaces ordinary Stack
sample stories with genuine signed public articles from the explicitly selected
node. Real authors, covers and Markdown images, followed authors, My articles,
bounded history and retained offline reading use the shared wallet and controls.
Local visual/Markdown drafts are durable; review copies Markdown and opens the
actual Stack website with its browser wallet. Native publication, restricted
access, payments and subscriptions remain first-release work under #1.

The owner node currently has no Stack archive; choose saito.io in Settings for
its available public articles. Native read-only checks exercise both approved
backends without substituting data, switching nodes silently or publishing.
Historical design fixtures are debug-only, separate from the ordinary route.

Complete Android 10 [42963703866](https://github.com/robelene112/redsquare-android/actions/runs/42963703866)
and Android 17 [42966576451](https://github.com/robelene112/redsquare-android/actions/runs/42966576451)
pass all three partitions. Frozen goals are verified with an independently
reviewed archive-partition catalog erratum: 642/643 identities, 220 classes,
186 archives, 239/240 normal completions, 37 deliberate interruptions and 36
continuity records. Only the inherited API29 Profile assumption remains.
The inherited unavailable Chat archive and failure-only captures remain qualified.
Both independent final reviews and actual signed 83-to-108 update gates pass.
Public immutable/latest manifests, page and downloaded APK match exactly.

Complete Android 10 source is `f7c92f01961c28be567d07c868625d78d1a3ee89`.
Complete Android 17 and compiled APK source are `706833f8fa332fb56e1d55e8a04839348a4ff2d0`.
The fixture-only rule retains the complete Android 10 run with exact product/core/build/
workflow/harness equality and a fresh whole Android 17 run. One test readiness wait changed
within its original budget. No partitions from different SDK runs are assembled;
the early failed Android 17 run remains failed and its underlying cause is unproved.

APK: 42,581,034 bytes, SHA256
`720b6d129afa1fa1e42a57ce1aeee2377d5c7a22d12f414d531e317f1b19772e`.
The established package/certificate and min29/target36 remain unchanged.
See [original evidence, qualifications and reviews](../evidence/ticket99/README.md).
This completes only #99; stop. Parent #1/#36/#55/#84/#86 stay open.
Physical/OEM/provider/Play acceptance remains under #36 and OWNER_INPUTS.md.
No owner-phone QA, production-node/service changes or owner-wallet operations
were performed. Source checkout remains the isolated codex/unified-redesign
worktree; preserve the canonical checkout.

## Delivered UI fixes #97 and #98

Signed [beta 0.1.107](https://davidengelen.nl/redsquare/) delivers the requested
feed and profile corrections. Refresh completion stays below the tabs at the top
of the visible posts viewport, preserves the reading pixel and lets taps reach
posts underneath. Profile history uses a neutral information icon and "History
may be limited", with accessible Details explaining local/node history and
possibly missing older posts, replies or likes. Real loading, errors and recovery
controls remain separate.

Complete Android 10 [42914306789](https://github.com/robelene112/redsquare-android/actions/runs/42914306789)
and Android 17 [42931114125](https://github.com/robelene112/redsquare-android/actions/runs/42931114125)
pass all three partitions and the frozen verifier: 634/635 identities, 215 classes,
181 archives, 37 deliberate interruptions and 36 continuity records per SDK.
Only the inherited API29 Profile assumption remains; Android 17 has none.
Both independent final reviews, actual signed 83-to-107 updates on both SDKs,
binary verification and exact public APK/page/manifest verification pass.
No partial SDK assembly is used. Earlier unsuccessful runs remain qualified.

The compiled APK and complete Android 10 use source
`8ab10cdd08909f969d485f0a4cb555e438e9bcc0`. Complete Android 17 uses fixture source
`82c01e74da76abd2117bedb3eeed73e60945a8cd`, tag `proof-ui9798-fixture-final`.
Exact production/core/toolchain objects match. The documented fixture-only rule
retains the complete Android 10 run while fresh Android 17 verifies stronger
input/window readiness inside the original budgets. Temporary probes are removed;
later Save/window readiness failure causes remain unproved. See [feed evidence](../evidence/ticket97/README.md) and [profile evidence](../evidence/ticket98/README.md).

APK: 42,388,522 bytes, SHA256
`55dbc679d116079f0e3d47c83db1073ffeeaac82633bd7fccf4e046e94ef41b3`.
The established package/certificate are preserved. This completes only #97 and
#98; stop after recording delivery. Keep #1, #36, #55, #84 and #86 open. Physical,
OEM, provider and Play acceptance remain under #36 and [OWNER_INPUTS.md](../../OWNER_INPUTS.md).
No production node or service changes were made.

## Delivered fix #96

Signed [beta 0.1.105](https://davidengelen.nl/redsquare/) completes
[issue96](https://github.com/robelene112/redsquare-android/issues/96).
In Conversation, the visible Reply action beneath each post now opens a reply
to that exact post, including replies to replies. The redundant header bubble
is removed; Back, history information and post-body reading navigation remain.
Per-parent drafts, exact parent/thread/recipients, recreation and successful-send
return are preserved. Long-parent replies expose the writing field at large
text sizes without forcing focus or the keyboard.

Complete Android 10 [42887785531](https://github.com/robelene112/redsquare-android/actions/runs/42887785531)
and Android 17 [42878955982](https://github.com/robelene112/redsquare-android/actions/runs/42878955982)
pass all three partitions and the pre-run frozen verifier: 634/635 identities,
215 classes, 181 archives, 37 deliberate interruptions and 36 continuity records
per SDK. The single inherited API29 Profile assumption remains; Android 17 has none.
Both independent final reviews, actual signed 83-to-105 update checks, binary gate
and post-promotion public APK/page/manifest verification pass. No partial assembly.

Compiled APK and both complete-run sources are
`c1c1d1066b28fb9eff626bc27908d8c79e409382`. The APK is 42,388,522 bytes, SHA256
`2975aa69337016bbfaa57ba368ff082135bc4dc094deb57c794e83e7c79a3d0a`, using the
established package and certificate. Later commits retain evidence/documentation.
See [ticket96 evidence](../evidence/ticket96/README.md) for originals, reviews and qualifications.
This completes only issue #96; stop. Physical/OEM/provider/Play acceptance remains open
under #36 and [OWNER_INPUTS.md](../../OWNER_INPUTS.md). Keep #1, #36, #55, #84 and #86 open. No node or service changes.

## Delivered fix #95

Issue [95](https://github.com/robelene112/redsquare-android/issues/95) is delivered
as signed beta **0.1.104**: [download or update](https://davidengelen.nl/redsquare/).
After successful post/reply/quote submission, the app returns to its reading
context with brief neutral "Post submitted" feedback. The signed original and
media stay durable for background observation; a delayed node cannot cause a
receipt to be resent or erase the next draft. Actual send/storage failures and
legacy102 attempts remain recoverable using the original signature.

Complete Android 10 run [42845159882](https://github.com/robelene112/redsquare-android/actions/runs/42845159882)
and Android 17 run [42823896331](https://github.com/robelene112/redsquare-android/actions/runs/42823896331)
pass all three partitions and the unchanged pre-run verifier: 634/635 identities,
215 classes, 181 archives, 37 deliberate interruptions and 36 continuity records per
SDK. Android 10 retains the one inherited Profile assumption; Android 17 has none.
Original failed/cancelled runs remain qualified, with no partial assembly.

Compiled source and immutable 104 manifest remain
`fd82ad47754d3e5137503d14331e6a6b2b4be2a1`. Android 10's final harness source is
`5336c0536c47f1d6db5ab347a91f4b802a2d097c`; an exact whole-tree bridge proves only
nine test/harness/documentation paths differ. The existing workflow permits
retaining the complete Android 17 run after a fixture-only correction. Both
independent final reviews pass. Actual signed 83-to-104 update/isolation also passes
on Android 10/17, preserving wallet, unsent draft, cached content and preferences.

APK: 42,372,138 bytes; SHA256
`a21bc86d6ce64c3cec38afdeadf9cfeb1e7b4f3dd143b98b5af324a0dc17c789`.
The ordinary public page/latest/immutable manifest and downloaded APK are verified
after exact promotion. See [ticket95 evidence](../evidence/ticket95/README.md) for originals, reviews and limits.
This delivery completes issue #95; stop after recording it. Physical/OEM, provider and
Play acceptance remain under #36 and [OWNER_INPUTS.md](../../OWNER_INPUTS.md). Keep issues #1, #36, #55, #84 and #86 open.

## Previous delivery #94

Issue #94's prototype-fidelity repair is delivered as signed beta **0.1.102**:
[archived APK](https://davidengelen.nl/redsquare/releases/102/redsquare.apk). The public latest pointer,
actual APK checksum and exact immutable notes are verified after promotion.
Frozen source: `1c7cb53d8c077aa1cd132deec22a1c5a72cc2d3c`, tag
`proof-prototype94-loaded-activity`. Production last changed at be37e8c42; later
changes are tests/evidence only, with an exact whole-tree bridge retained.

Both complete runs pass all three partitions: Android 10 [42452255196](https://github.com/robelene112/redsquare-android/actions/runs/42452255196)
and Android 17 [42451092093](https://github.com/robelene112/redsquare-android/actions/runs/42451092093).
The unchanged frozen Android 17 collector confirms 630 identities and no assumptions. The Android 10 collector
confirms 629 identities: 628 passed and the single inherited
API29 Profile assumption. Both catalogs have no missing or extra identities.
Both independent final packet reviews find no actionable defects. No partial or tail assembly is used.
Original 180-second class bounds, 214 classes and 629/630 expected identities remain frozen.

Actual signed 83-to-102 update/isolation passes Android 10 [42454280787](https://github.com/robelene112/redsquare-android/actions/runs/42454280787)
and Android 17 [42454286099](https://github.com/robelene112/redsquare-android/actions/runs/42454286099).
Independent actual artifact and update-native reviews find no actionable defects.
APK: 42,355,754 bytes; SHA256 `616a151011887ba2f19be9cba8fb23d69f33d4b4da15d02bebcc142d1ec14fb7`.
Signing certificate, package, minimum API29 and target API36 and vendored license are verified.
Never promote superseded candidates 93 through 101.

Prototype authority: `c95ecaa01abb71c576f052c7cc2303356416091c`,
`design-3d989e9e8406`, plus owner amendments: rounded named module selector,
real identity/data, separated profile history, compact repeatable heart, exact-post
Activity grouping and collapsing reading header. Do not copy sample identities or
artwork as live data. Stack remains explicitly a local design preview; actual
network/publication/payment/subscription work stays under issue #1.

Current originals, frozen collector results and qualified independent reviews are
in [ticket94 evidence](../evidence/ticket94/README.md). Historical failed executions
remain failed. Known baseline missing failure-only captures are recorded by the
frozen collector; they are not missing application identities or waived goals.
Physical Pixel performance, actual provider delivery, business/policy setup and
Play acceptance remain pending under #36 and [OWNER_INPUTS.md](../../OWNER_INPUTS.md).
Do not automatically close issues #1/#36/#55/#84/#86. Canonical checkout, other work,
production nodes and services remain untouched. Issue #94 is the previous accepted checkpoint; the later95 delivery is recorded above.

## Working paths and resume boundary

- Sole implementation checkout: `/mnt/storage/redsquare-android-artifacts/redesign86`,
  branch `codex/unified-redesign`. Preserve canonical `/home/david/projects/redsquare-android`.
- Public immutable candidate108 is the delivered ordinary beta. Artifact:
  `.scratch/review-builds/108`; exact notes: external `stack99-release-notes.txt`.
  Do not reserve, rebuild or promote another version for completed99.
- Compiled APK source/tag: `706833f8fa332fb56e1d55e8a04839348a4ff2d0`, `proof-stack99-feed-ready`.
  Later commits retain evidence/documentation only. Product/core/build/workflow/
  harness objects match both complete-run sources under the reviewed fixture rule.
- Accepted whole-SDK manifest: external `stack99-accepted-full-runs.json`.
  Complete Android 10: `42963703866` at `f7c92f01961c28be567d07c868625d78d1a3ee89`,
  originals `stack99-acceptance-raw/full-android10`.
  Complete Android 17: `42966576451` at `706833f8fa332fb56e1d55e8a04839348a4ff2d0`,
  originals `stack99-fixture-full17-raw/full-android17`.
  No partitions from separate dispatches are assembled.
- Frozen contract/verifier stay unchanged. Use the explicitly reviewed
  `docs/evidence/ticket99/verify-archive-partition-erratum.py` for its one-path
  expected catalog correction, and preserve the original collector failures.
  Report frozen goals verified with archive-partition catalog erratum, never an
  unchanged-verifier PASS. All identities/recovery/archives/inherited validators
  still pass. See the exact summaries and reviews in99's evidence packet.
- Actual signed 83-to-108 updates: external `stack99-update-runs.json`,
  runs 42969207984/42969210675. Originals `stack99-update-raw/candidate-update`
  and `stack99-update-raw/candidate-update-android17`. Both reviews pass.
- Exact immutable/latest manifests, public page and downloaded APK are verified.
  The original failed full17 source f7 run42963706966 remains failed; its passing
  Social/Wallet partitions are not reused. Fixture source 706 has its own complete17 run.
- This completes99 only. Stop. Parent issues #1/#36/#55/#84/#86 and physical/provider/Play gates
  remain open. Native publication/access/payment/subscriptions remain under #1.
  No further owner QA or node/service operation is needed for this reading slice.
